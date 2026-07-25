package googol.rmi;

import googol.model.PageInfo;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.ObjectMessage;
import org.jgroups.Receiver;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.ExportException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Implementação do barrel de armazenamento de índices, usando RMI e JGroups.
 */
public class IndexStorageBarrel extends UnicastRemoteObject implements IndexStorageInterface {
    private static final long serialVersionUID = 1L;

    // Estruturas de dados principais
    private final ConcurrentHashMap<String, PageInfo> pages;
    private final ConcurrentHashMap<String, List<String>> pageLinks;
    private final ConcurrentHashMap<String, Integer> backlinkCount;
    private final Map<String, Integer> topSearches;

    // Índice invertido e frequência de termos
    private final ConcurrentHashMap<String, Set<String>> invertedIndex;
    private final ConcurrentHashMap<String, Integer> wordFrequencies;
    private static final double STOP_WORD_THRESHOLD = 0.8;

    // JGroups para replicação
    private final JChannel channel;

    public IndexStorageBarrel() throws Exception {
        super();
        pages = new ConcurrentHashMap<>();
        pageLinks = new ConcurrentHashMap<>();
        backlinkCount = new ConcurrentHashMap<>();
        topSearches = new ConcurrentHashMap<>();
        invertedIndex = new ConcurrentHashMap<>();
        wordFrequencies = new ConcurrentHashMap<>();

        channel = new JChannel();
        channel.setReceiver(new BarrelReceiver());
        channel.connect("BarrelCluster");
        System.out.println("Barrel inicializado e conectado ao cluster");
        synchronizeWithOtherBarrels();
    }

    private void synchronizeWithOtherBarrels() {
        System.out.println("Sincronizando com outros barrels...");
        // Placeholder: implementar sincronização real via JGroups se necessário
    }

    @Override
    public void indexUrl(String url) throws RemoteException {
        try {
            System.out.println("[IndexStorageBarrel] Indexando: " + url);
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (compatible; GoogolBot/1.0)")
                    .timeout(10_000)
                    .get();
            String title = doc.title();
            String text = doc.body().text();
            String snippet = text.substring(0, Math.min(200, text.length()));

            PageInfo pi = new PageInfo(url, title, snippet);
            pages.put(url, pi);
            pageLinks.putIfAbsent(url, new ArrayList<>());
            updateIndexes(url, title + " " + text);
            System.out.println("Página indexada com sucesso: " + url);
        } catch (IOException e) {
            System.err.println("Falha ao indexar: " + e.getMessage());
            throw new RemoteException("Erro ao indexar " + url, e);
        }
    }

    @Override
    public void storePage(String url, String title, String content) throws RemoteException {
        PageInfo pi = new PageInfo(url, title, content);
        pages.put(url, pi);
        pageLinks.putIfAbsent(url, new ArrayList<>());
        updateIndexes(url, title + " " + content);
        replicateToOtherBarrels(url, title, content, pageLinks.get(url));
    }

    private void updateIndexes(String url, String text) {
        String[] words = text.toLowerCase().split("\\W+");
        for (String word : words) {
            if (!word.isEmpty()) {
                wordFrequencies.merge(word, 1, Integer::sum);
                invertedIndex.computeIfAbsent(word, k -> Collections.synchronizedSet(new HashSet<>())).add(url);
            }
        }
        removeStopWords();
    }

    private void removeStopWords() {
        int total = pages.size();
        wordFrequencies.entrySet().removeIf(e -> e.getValue() > total * STOP_WORD_THRESHOLD);
        invertedIndex.values().forEach(urls -> urls.removeIf(u -> !pages.containsKey(u)));
    }

    private void replicateToOtherBarrels(String url, String title, String content, List<String> links) {
        Map<String, Object> data = new HashMap<>();
        data.put("url", url);
        data.put("title", title);
        data.put("content", content);
        data.put("links", new ArrayList<>(links));
        try {
            channel.send(new ObjectMessage(null, data));
        } catch (Exception e) {
            System.err.println("Erro ao replicar via multicast: " + e.getMessage());
        }
    }

    @Override
    public ArrayList<PageInfo> search(String query, int page) throws RemoteException {
        String[] terms = query.toLowerCase().split("\\s+");
        Set<String> resultUrls = null;
        for (String term : terms) {
            if (!term.isEmpty()) {
                Set<String> urls = invertedIndex.getOrDefault(term, Collections.emptySet());
                if (resultUrls == null) resultUrls = new HashSet<>(urls);
                else resultUrls.retainAll(urls);
                System.out.println("Termo " + term + " encontrado em: " + urls.size() + " URLs");
            }
        }
        ArrayList<PageInfo> results = new ArrayList<>();
        if (resultUrls != null) {
            for (String u : resultUrls) results.add(pages.get(u));
        }
        return results.stream()
                .skip((long) page * 10)
                .limit(10)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public ArrayList<String> getBacklinks(String url) throws RemoteException {
        ArrayList<String> list = new ArrayList<>();
        pageLinks.forEach((src, links) -> {
            if (links.contains(url)) list.add(src);
        });
        return list;
    }

    @Override
    public Map getPages() throws RemoteException {
        HashMap<String, Map<String, String>> map = new HashMap<>();
        pages.forEach((u, pi) -> map.put(u, Map.of(
            "title", pi.getTitle(),
            "snippet", pi.getSnippet()
        )));
        return map;
    }

    @Override
    public ArrayList<String> getLinks(String url) throws RemoteException {
        return new ArrayList<>(pageLinks.getOrDefault(url, Collections.emptyList()));
    }

    private class BarrelReceiver implements Receiver {
        @Override public void receive(Message msg) {
            Object obj = ((ObjectMessage) msg).getObject();
            if (obj instanceof Map<?, ?>) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) obj;
                String url = (String) data.get("url");
                String title = (String) data.get("title");
                String content = (String) data.get("content");
                @SuppressWarnings("unchecked")
                List<String> links = (List<String>) data.get("links");
                try {
                    storePage(url, title, content);
                    pageLinks.put(url, new ArrayList<>(links));
                } catch (RemoteException e) {
                    System.err.println("Erro ao replicar dados: " + e.getMessage());
                }
            }
        }
    }

    public static void main(String[] args) {
        try {
            if (args.length < 1) {
                System.err.println("Use: java IndexStorageBarrel <porta>");
                return;
            }
            int port = Integer.parseInt(args[0]);
            IndexStorageBarrel barrel = new IndexStorageBarrel();
            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(1099);
                System.out.println("Registry criado na porta 1099");
            } catch (ExportException e) {
                registry = LocateRegistry.getRegistry(1099);
                System.out.println("Registry existente em 1099");
            }
            registry.rebind("barrel-" + port, barrel);
            System.out.println("Barrel registado: barrel-" + port);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
