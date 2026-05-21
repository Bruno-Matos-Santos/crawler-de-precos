# Price Crawler - Estrutura Inicial, Coleta de HTML, Parsers Jsoup, Histórico, Crawler e JSON (Java)

Este é um projeto inicial em Java para um **Crawler de Preços**. 
O projeto conta com a estrutura de classes de domínio, dados de exemplo, suporte a requisições HTTP, extração unificada de preços com **Jsoup**, rastreamento automático do menor preço e histórico de rastreamento persistido em formato **JSON** formatado.

## Estrutura do Projeto

O projeto está estruturado da seguinte forma:

```text
Nova pasta/
│
├── lib/
│   ├── jsoup-1.17.2.jar               # Biblioteca Jsoup (para execução offline/terminal)
│   └── gson-2.11.0.jar                # Biblioteca Gson (para exportação em JSON)
│
├── src/
│   └── com/
│       └── crawler/
│           ├── model/
│           │   ├── Produto.java       # Representa o produto a ser monitorado
│           │   ├── LinkProduto.java   # Representa a loja e URL do produto
│           │   └── HistoricoPreco.java# Registro de histórico de preço rastreado (usa LocalDate)
│           │
│           ├── parser/
│           │   ├── AmazonParser.java  # Extrator de preços da Amazon
│           │   ├── KabumParser.java   # Extrator de preços da Kabum
│           │   └── ParserManager.java # Despachante unificado de parsers por loja
│           │
│           ├── service/
│           │   └── PriceCrawlerService.java # Lógica central do crawler de preços
│           │
│           ├── util/
│           │   ├── HtmlFetcher.java   # Utilitário para buscar HTML via HTTP
│           │   ├── LocalDateTypeAdapter.java # Adaptador do Gson para formatar LocalDate no JSON
│           │   └── JsonExporter.java  # Exportador de dados para formato JSON usando Gson
│           │
│           └── Main.java              # Classe principal (inicialização e testes de execução)
│
├── pom.xml                            # Configuração Maven para gerenciamento de dependências
├── run.bat                            # Script em lote para compilação e execução no Windows
├── historico.json                     # Arquivo JSON com o histórico gerado pela última execução
└── README.md                          # Instruções do projeto
```

## Classes e Componentes Implementados

1. **`LinkProduto`**:
   - `loja` (String): Nome da loja.
   - `url` (String): URL do produto.

2. **`Produto`**:
   - `nome` (String): Nome do produto.
   - `links` (List<LinkProduto>): Links de monitoramento.

3. **`HistoricoPreco`**:
   - `produto` (String): Nome do produto.
   - `preco` (double): Preço obtido.
   - `loja` (String): Nome da loja onde o menor preço foi encontrado.
   - `data` (LocalDate): Data da coleta (`java.time.LocalDate`).

4. **`HtmlFetcher`**:
   - `fetchHtml(String urlString)`: Busca o HTML de páginas Web via requisição HTTP GET usando `HttpURLConnection`.

5. **`AmazonParser`** e **`KabumParser`**:
   - Analisam o HTML das respectivas lojas com a biblioteca **Jsoup** para encontrar o preço, tratando diferentes formatos numéricos de moedas e retornando `-1.0` se não encontrado.

6. **`ParserManager`**:
   - Centraliza e despacha a requisição para o parser correspondente ao nome da loja.

7. **`PriceCrawlerService`**:
   - `executarCrawler(List<Produto> produtos, List<HistoricoPreco> historico)`: Executa o fluxo de rastreamento completo de preços nas lojas, comparando e salvando apenas o registro de menor preço do produto no dia na lista de históricos.

8. **`JsonExporter`**:
   - `salvarHistoricoEmJson(List<HistoricoPreco> historico, String caminhoArquivo)`: Serializa a lista de histórico em formato JSON formatado ("pretty print").
   - Utiliza o `LocalDateTypeAdapter` personalizado para garantir que a data seja salva no formato legível `"yyyy-MM-dd"` no JSON.

9. **`Main`**:
   - Classe de orquestração que define os produtos de monitoramento de exemplo, executa os testes de parsers, roda o crawler e salva o histórico final no arquivo local `historico.json`.

## Como Executar

### Usando uma IDE (IntelliJ IDEA, Eclipse ou VS Code)
1. Abra a pasta do projeto na sua IDE.
2. Com o arquivo `pom.xml`, a IDE reconhecerá o projeto como um projeto **Maven** e baixará as bibliotecas **Jsoup** e **Gson** automaticamente.
3. Execute a classe `com.crawler.Main`.

### Usando o Script no Windows
Você pode simplesmente executar o arquivo `run.bat` na raiz do projeto:
- Dê dois cliques em `run.bat` ou digite `./run.bat` no terminal.
- Ele verificará suas configurações de Java, compilará o projeto vinculando o Jsoup e Gson da pasta `lib` e executará o programa gerando o arquivo `historico.json` na raiz do projeto.
