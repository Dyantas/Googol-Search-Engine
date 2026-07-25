package googol.rmi;

import googol.model.PageInfo;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Map;

// Implementação da interface remota
public class RMIGatewayRemoteImpl extends UnicastRemoteObject implements RMIGatewayInterface{

    private final RMIClient rmiClient;

    public RMIGatewayRemoteImpl(RMIClient rmiClient) throws RemoteException {
        super();
        this.rmiClient = rmiClient;
    }

    @Override
    public void indexUrl(String url) throws RemoteException {
        rmiClient.indexUrl(url); // Delega para o RMIClient
    }

    @Override
    public ArrayList<PageInfo> search(String query, int page) throws RemoteException {
        return rmiClient.search(query, page); // Delega para o RMIClient
    }

    @Override
    public ArrayList<String> getBacklinks(String url) throws RemoteException {
        return rmiClient.getBacklinks(url); // Delega para o RMIClient
    }

    @Override
    public Map<String, PageInfo> getPages() throws RemoteException {
        return rmiClient.getPages();
}

}

