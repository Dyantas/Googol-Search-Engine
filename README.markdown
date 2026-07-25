# Googol: Motor de Pesquisa de Páginas Web

## Introdução
Este projeto implementa o "Googol", um motor de pesquisa distribuído desenvolvido para a disciplina de Sistemas Distribuídos 2024/25. O sistema suporta indexação automática (web crawler), busca de páginas com ordenação por relevância (número de backlinks), e integração com APIs externas (Hacker News e OpenAI). Este documento descreve a arquitetura, detalhes de implementação, integração, distribuição de tarefas e testes realizados.

## Arquitetura

```
                 ┌───────────────────┐
                 │  Aplicação Web     │  Spring Boot (porta 8080)
                 │  (Controllers +    │
                 │   Templates)       │
                 └─────────┬──────────┘
                            │ RMI (direto)
                 ┌─────────▼──────────┐
                 │     RMIClient      │
                 └──────┬──────┬──────┘
                         │      │
                 ┌───────▼┐  ┌──▼───────┐
                 │Barrel  │  │Barrel    │   replicados via JGroups
                 │ :1099  │◄─┤  :1100   │   (multicast reliável)
                 └────────┘  └──────────┘
```
Para mais detalhes sobre a arquitetura e decisões de implementação, consulta o [relatório completo](docs/Relatório_Meta_2.docx).

## Funcionalidades

- Indexação automática de páginas via web crawler (Jsoup), com extração recursiva de links
- Índice invertido distribuído e replicado entre múltiplos Barrels (JGroups)
- Pesquisa por termo, com resultados ordenados por número de backlinks
- Consulta de backlinks de uma página (exposta via RMI, `getBacklinks`)
- Integração com a API pública do Hacker News (`/api/hackernews/topstories`), com filtro opcional por termo
- Análise dos resultados de pesquisa via IA (compatível com OpenAI e OpenRouter), apresentada diretamente na página de resultados

## Detalhes do Funcionamento

### Downloaders e Barrels
- **Downloaders**: O `Downloader` usa Jsoup para baixar páginas, com timeout de 10 segundos e user-agent personalizado. O `Crawler` processa URLs em paralelo (4 threads), extrai links e adiciona-os à `URLQueue` para indexação recursiva.
- **Barrels**: Cada `IndexStorageBarrel` armazena um índice invertido e usa JGroups para replicar dados novos entre réplicas (`replicateToOtherBarrels`), garantindo que uma página indexada num Barrel fica disponível para pesquisa em todos os outros. A pesquisa (`search`) ordena resultados por número de backlinks.
- **RMI Interface**: Métodos como `indexUrl`, `search` e `getBacklinks` são expostos via `IndexStorageInterface`.

### Integração Spring Boot com RMI e REST
- **Spring Boot e RMI**: o `RMIClient` é registado como bean (`AppConfig.java`) e liga-se **diretamente** aos Barrels via RMI registry — não passa pelo processo `RMIGateway`. O `RMIGateway` é um processo RMI standalone, com o seu próprio ponto de entrada (`main`), que se regista no registry e pode ser consultado independentemente da aplicação web; não faz parte do caminho crítico de indexação/pesquisa feito através da interface web.
- **Spring Boot e REST**: o `HackerNewsService` e o `OpenAIService` usam `RestTemplate` para integrar com APIs externas, configurados via `@Value` para chaves e URLs (`application.properties`).

## Limitações conhecidas

- `synchronizeWithOtherBarrels()` (chamado no arranque de um Barrel) está por implementar — um Barrel que arranque depois dos outros só recebe páginas indexadas a partir desse momento, não faz "catch-up" do histórico já existente noutros Barrels.
- O índice não é persistido em disco — vive apenas em memória em cada Barrel, pelo que reiniciar os Barrels apaga todas as páginas indexadas.
- O `RMIGateway` standalone não está integrado no fluxo usado pela interface web (ver nota de arquitetura acima).

## Testes de Software
| Teste                          | Descrição                                           | Resultado |
|-------------------------------|-----------------------------------------------------|-----------|
| `testIndexUrl`                | Verifica se uma URL é indexada corretamente        | Passou    |
| `testIndexTopStories`         | Testa indexação de top stories com query "java"    | Passou    |
| `testIndexTopStoriesNoMatch`  | Testa indexação com query não correspondente       | Passou    |
| `contextLoads`                | Verifica se o contexto Spring Boot carrega         | Passou    |
| Teste Manual: Busca           | Realiza busca e verifica ordenação por backlinks  | Passou    |
| Teste Manual: Backlinks       | Consulta backlinks para uma URL específica         | Passou    |
| Teste Manual: Hacker News     | Consulta `/api/hackernews/topstories` com e sem filtro `search` | Passou |

## Endpoints principais

| Método | Rota | Descrição |
|---|---|---|
| GET | `/` | Página inicial (pesquisa + indexação) |
| GET | `/search` | Formulário de pesquisa |
| POST | `/search/index-url` | Indexa um novo URL |
| GET | `/search/results?query=...` | Resultados de pesquisa |
| GET | `/api/pages` | Lista todas as páginas indexadas |
| POST | `/api/index?url=...` | Indexa um URL via API REST |
| GET | `/api/hackernews/topstories?search=...` | Top stories do Hacker News, com filtro opcional por título |

## Instruções de Instalação e Execução
1. **Pré-requisitos**: Java 21, Maven (ou usar o wrapper `mvnw`/`mvnw.cmd` incluído).
2. **Configuração**:
   - Copia `src/main/resources/application.properties.example` para `src/main/resources/application.properties`.
   - Preenche `openai.api.key` com a tua chave. Podes usar a OpenAI diretamente, ou o [OpenRouter](https://openrouter.ai) (compatível com o mesmo formato de pedido, e com modelos gratuitos disponíveis) — nesse caso, muda também `openai.api.url` para `https://openrouter.ai/api/v1/chat/completions` e o nome do modelo em `OpenAIService.java` para um modelo válido no OpenRouter (ex: `algum-fornecedor/algum-modelo:free`).
   - A API do Hacker News é pública e não requer chave (`hackernews.api.url`).
   - `application.properties` está no `.gitignore` — nunca deve ser commitado com uma chave real.

3. **Compilar**:
   ```
   .\mvnw.cmd clean package -DskipTests
   .\mvnw.cmd dependency:copy-dependencies
   ```

4. **Execução** (linha de comandos, um processo por terminal, por esta ordem):
   - Inicie o RMI registry (só uma vez): `"%JAVA_HOME%\bin\rmiregistry" -J-classpath -J".;target\classes;target\projeto-sd-0.0.1-SNAPSHOT.jar;target\dependency\*" 1099`
   - Inicie os Barrels: `java -cp "target\classes;target\projeto-sd-0.0.1-SNAPSHOT.jar;target\dependency\*" googol.rmi.IndexStorageBarrel 1099` e o mesmo com `1100`
   - Inicie o Gateway: `java -cp "target\classes;target\projeto-sd-0.0.1-SNAPSHOT.jar;target\dependency\*" googol.rmi.RMIGateway`
   - Inicie a aplicação Spring Boot: `.\mvnw.cmd spring-boot:run`

5. **Acesso**: `http://localhost:8080/`

6. **Acesso no telemóvel**: troca `localhost` pelo IP local do computador a correr o servidor (ex: `http://10.101.218.185:8080`), desde que estejam na mesma rede.
