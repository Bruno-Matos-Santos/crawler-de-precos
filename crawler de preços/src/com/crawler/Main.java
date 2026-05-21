package com.crawler;

import com.crawler.model.LinkProduto;
import com.crawler.model.Produto;
import com.crawler.model.HistoricoPreco;
import com.crawler.parser.AmazonParser;
import com.crawler.parser.KabumParser;
import com.crawler.parser.ParserManager;
import com.crawler.service.PriceCrawlerService;
import com.crawler.util.HtmlFetcher;
import com.crawler.util.JsonExporter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe principal para inicializacao do crawler de precos.
 * Define a estrutura de dados inicial com alguns produtos, demonstra o HtmlFetcher, os Parsers,
 * o ParserManager, o HistoricoPreco, executa o servico de crawler e exporta para JSON.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Inicializando Crawler de Precos (Estrutura de Dados) ===");

        // Criando a lista de produtos
        List<Produto> produtos = new ArrayList<>();

        // Criando Produto 1: Smartphone com links em diferentes lojas
        Produto smartphone = new Produto("Smartphone Samsung Galaxy S24 Ultra");
        smartphone.addLink(new LinkProduto("Kabum", "https://www.kabum.com.br/produto/520171"));
        smartphone.addLink(new LinkProduto("Pichau", "https://www.pichau.com.br/smartphone-samsung-galaxy-s24-ultra-5g-256gb-12gb-ram-cinza-titanio-sm-s928bzuqzto"));
        produtos.add(smartphone);

        // Criando Produto 2: Notebook
        Produto notebook = new Produto("Notebook Dell Inspiron 15");
        notebook.addLink(new LinkProduto("Kabum", "https://www.kabum.com.br/produto/471164"));
        notebook.addLink(new LinkProduto("Terabyte", "https://www.terabyteshop.com.br/produto/29100/notebook-dell-inspiron-15-intel-core-i5-1235u-8gb-ssd-512gb-156-linux-preto"));
        produtos.add(notebook);

        // Criando Produto 3: Console de Videogame
        Produto console = new Produto("PlayStation 5 Slim");
        console.addLink(new LinkProduto("Kabum", "https://www.kabum.com.br/produto/518428"));
        console.addLink(new LinkProduto("Terabyte", "https://www.terabyteshop.com.br/produto/31099/console-playstation-5-slim-returnal-e-ratchet-clank-1tb-com-1-controle"));
        produtos.add(console);

        // Criando Produto 4: Placa de Video
        Produto placaVideo = new Produto("Placa de Video RTX 4070");
        placaVideo.addLink(new LinkProduto("Kabum", "https://www.kabum.com.br/produto/475626"));
        placaVideo.addLink(new LinkProduto("Pichau", "https://www.pichau.com.br/placa-de-video-gigabyte-geforce-rtx-4070-windforce-v2-oc-12gb-gddr6-192-bit-gv-n4070wf3ocv2-12gd"));
        produtos.add(placaVideo);

        // Criando Produto 5: Monitor Gamer
        Produto monitor = new Produto("Monitor Gamer LG UltraGear 24");
        monitor.addLink(new LinkProduto("Kabum", "https://www.kabum.com.br/produto/472908"));
        monitor.addLink(new LinkProduto("Pichau", "https://www.pichau.com.br/monitor-gamer-lg-ultragear-24-pol-ips-fhd-1ms-144hz-freesync-hdmi-dp-24gn600-b"));
        produtos.add(monitor);

        // Exibindo a lista de produtos e seus links correspondentes no console
        System.out.println("\nProdutos cadastrados para monitoramento de precos:");
        for (Produto produto : produtos) {
            System.out.println("\nProduto: " + produto.getNome());
            System.out.println("Links Cadastrados (" + produto.getLinks().size() + "):");
            for (LinkProduto link : produto.getLinks()) {
                System.out.printf(" - Loja: %-15s | URL: %s%n", link.getLoja(), link.getUrl());
            }
        }

        // Demonstração da função de buscar HTML
        System.out.println("\n=== Testando a busca de HTML ===");
        String urlTeste = "https://example.com";
        System.out.println("Buscando HTML de: " + urlTeste);
        
        String htmlResult = HtmlFetcher.fetchHtml(urlTeste);
        if (htmlResult != null) {
            System.out.println("HTML recuperado com sucesso!");
            // Exibe as primeiras 15 linhas do HTML retornado para demonstração
            System.out.println("Amostra do HTML (primeiras 15 linhas):");
            String[] linhas = htmlResult.split("\n");
            for (int i = 0; i < Math.min(15, linhas.length); i++) {
                System.out.println(linhas[i]);
            }
            if (linhas.length > 15) {
                System.out.println("... [conteúdo restante omitido] ...");
            }
        } else {
            System.err.println("Nao foi possivel obter o HTML de " + urlTeste);
        }

        // Demonstração da extração de preço da Amazon (Jsoup)
        System.out.println("\n=== Testando a extracao de precos da Amazon (Jsoup) ===");
        
        // Mock 1: HTML simulado com formato de preço brasileiro
        String htmlMockAmazon1 = "<html><body>" +
                "  <div id=\"corePrice_feature_div\">" +
                "    <span class=\"a-price priceToPay\">" +
                "      <span class=\"a-offscreen\">R$ 4.299,99</span>" +
                "    </span>" +
                "  </div>" +
                "</body></html>";

        // Mock 2: HTML simulado com formato de preço americano
        String htmlMockAmazon2 = "<html><body>" +
                "  <span class=\"a-price\">" +
                "    <span class=\"a-offscreen\">$499.00</span>" +
                "  </span>" +
                "</body></html>";

        // Mock 3: HTML sem preço
        String htmlMockAmazonSemPreco = "<html><body><h1>Produto Esgotado</h1></body></html>";

        System.out.println("Extraindo preco do Mock Amazon 1 (Esperado: 4299.99)...");
        double precoAmazon1 = AmazonParser.extrairPrecoAmazon(htmlMockAmazon1);
        System.out.println("Resultado: " + precoAmazon1);

        System.out.println("Extraindo preco do Mock Amazon 2 (Esperado: 499.0)...");
        double precoAmazon2 = AmazonParser.extrairPrecoAmazon(htmlMockAmazon2);
        System.out.println("Resultado: " + precoAmazon2);

        System.out.println("Extraindo preco do Mock Amazon Sem Preco (Esperado: -1.0)...");
        double precoAmazon3 = AmazonParser.extrairPrecoAmazon(htmlMockAmazonSemPreco);
        System.out.println("Resultado: " + precoAmazon3);

        // Demonstração da extração de preço da Kabum (Jsoup)
        System.out.println("\n=== Testando a extracao de precos da Kabum (Jsoup) ===");

        // Mock Kabum 1: Utilizando metadado itemprop="price"
        String htmlMockKabum1 = "<html><head>" +
                "  <meta itemprop=\"price\" content=\"1249.90\">" +
                "</head><body>" +
                "  <h4 class=\"finalPrice\">R$ 1.299,00</h4>" +
                "</body></html>";

        // Mock Kabum 2: Utilizando a classe finalPrice tradicional brasileira
        String htmlMockKabum2 = "<html><body>" +
                "  <h4 class=\"finalPrice\">R$ 2.450,00</h4>" +
                "</body></html>";

        // Mock Kabum 3: HTML sem preço
        String htmlMockKabumSemPreco = "<html><body><h1>Produto Indisponivel</h1></body></html>";

        System.out.println("Extraindo preco do Mock Kabum 1 (Esperado: 1249.90)...");
        double precoKabum1 = KabumParser.extrairPrecoKabum(htmlMockKabum1);
        System.out.println("Resultado: " + precoKabum1);

        System.out.println("Extraindo preco do Mock Kabum 2 (Esperado: 2450.0)...");
        double precoKabum2 = KabumParser.extrairPrecoKabum(htmlMockKabum2);
        System.out.println("Resultado: " + precoKabum2);

        System.out.println("Extraindo preco do Mock Kabum Sem Preco (Esperado: -1.0)...");
        double precoKabum3 = KabumParser.extrairPrecoKabum(htmlMockKabumSemPreco);
        System.out.println("Resultado: " + precoKabum3);

        // Demonstração do ParserManager unificado
        System.out.println("\n=== Testando o ParserManager unificado ===");
        
        System.out.println("Obtendo preco da Amazon via ParserManager (Esperado: 4299.99)...");
        double precoGerenciadorAmazon = ParserManager.obterPreco("Amazon", htmlMockAmazon1);
        System.out.println("Resultado: " + precoGerenciadorAmazon);

        System.out.println("Obtendo preco da Kabum via ParserManager (Esperado: 1249.90)...");
        double precoGerenciadorKabum = ParserManager.obterPreco("kabum", htmlMockKabum1); // teste de caixa baixa
        System.out.println("Resultado: " + precoGerenciadorKabum);

        System.out.println("Obtendo preco de Loja Nao Suportada (ex: Magalu) (Esperado: -1.0)...");
        double precoGerenciadorNaoSuportado = ParserManager.obterPreco("Magalu", htmlMockAmazon1);
        System.out.println("Resultado: " + precoGerenciadorNaoSuportado);

        // Criação e armazenamento de histórico de preços persistente
        System.out.println("\n=== Carregando Historico de Precos ===");
        String caminhoJson = "historico.json";
        List<HistoricoPreco> historico = JsonExporter.carregarHistoricoDeJson(caminhoJson);

        // Populando a lista com alguns dados antigos padrão se for a primeira execução (sem arquivo histórico.json)
        if (historico.isEmpty()) {
            System.out.println("Nenhum historico previo encontrado. Inicializando com dados ficticios...");
            historico.add(new HistoricoPreco("Smartphone Samsung Galaxy S24 Ultra", 4499.00, "Amazon", LocalDate.now().minusDays(3)));
            historico.add(new HistoricoPreco("Smartphone Samsung Galaxy S24 Ultra", 4350.00, "Magalu", LocalDate.now().minusDays(2)));
            historico.add(new HistoricoPreco("Notebook Dell Inspiron 15", 3200.00, "Dell", LocalDate.now().minusDays(1)));
            historico.add(new HistoricoPreco("PlayStation 5 Slim", 3599.00, "Amazon", LocalDate.now().minusDays(1)));
        }

        // Exibindo o histórico de preços inicial
        System.out.println("\nHistorico de Precos Atual (" + historico.size() + " registros):");
        for (HistoricoPreco registro : historico) {
            System.out.printf(" - [%s] Produto: %-38s | Preco: R$ %-8.2f | Loja: %s%n",
                    registro.getData(), registro.getProduto(), registro.getPreco(), registro.getLoja());
        }

        // Executando o crawler para rastrear novos preços dos produtos
        PriceCrawlerService.executarCrawler(produtos, historico);

        // Exibindo o histórico de preços atualizado
        System.out.println("===================================================");
        System.out.println("  HISTORICO DE PRECOS ATUALIZADO (Total: " + historico.size() + " registros)");
        System.out.println("===================================================");
        for (HistoricoPreco registro : historico) {
            System.out.printf(" - [%s] Produto: %-38s | Preco: R$ %-8.2f | Loja: %s%n",
                    registro.getData(), registro.getProduto(), registro.getPreco(), registro.getLoja());
        }

        // Salvando o historico atualizado no arquivo JSON
        System.out.println();
        JsonExporter.salvarHistoricoEmJson(historico, caminhoJson);
    }
}


