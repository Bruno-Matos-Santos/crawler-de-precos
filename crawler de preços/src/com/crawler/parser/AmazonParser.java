package com.crawler.parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

/**
 * Analisador de HTML especifico para a Amazon.
 */
public class AmazonParser {

    /**
     * Extrai o preco de um produto a partir do HTML de uma pagina da Amazon.
     * 
     * @param html O conteudo HTML da pagina do produto.
     * @return O preco extraido como double, ou -1.0 se nao for encontrado.
     */
    public static double extrairPrecoAmazon(String html) {
        if (html == null || html.trim().isEmpty()) {
            return -1.0;
        }

        try {
            Document doc = Jsoup.parse(html);
            if (doc == null) {
                return -1.0;
            }

            // Seletores CSS comuns utilizados pela Amazon para exibir precos de produtos
            String[] selectors = {
                "span.a-price span.a-offscreen",         // Formato padrao atual
                "span.priceToPay span.a-offscreen",       // Preco destacado para compra
                "span#priceblock_ourprice",              // Layouts legados
                "span#priceblock_dealprice",             // Promocoes relampago legadas
                "span.a-color-price",                    // Preco generico colorido
                "#corePrice_feature_div .a-offscreen",   // Box de preco principal
                "span.a-price-whole"                     // Ultimo recurso (apenas parte inteira)
            };

            for (String selector : selectors) {
                Elements elements = doc.select(selector);
                if (elements != null && !elements.isEmpty()) {
                    for (Element element : elements) {
                        if (element != null) {
                            String text = element.text().trim();
                            if (!text.isEmpty()) {
                                double preco = parsePreco(text);
                                if (preco > 0) {
                                    return preco;
                                }
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Erro ao processar o HTML da Amazon com Jsoup: " + e.getMessage());
        }

        return -1.0;
    }

    /**
     * Limpa e converte a string de preco para um tipo double.
     * Suporta tanto formato brasileiro (Ex: R$ 4.299,99) quanto americano (Ex: $499.99).
     */
    private static double parsePreco(String precoTexto) {
        if (precoTexto == null || precoTexto.trim().isEmpty()) {
            return -1.0;
        }

        try {
            // Remove simbolos monetarios e espaços em branco/inquebraveis (nbsp)
            String limpo = precoTexto
                    .replace("R$", "")
                    .replace("$", "")
                    .replace("US$", "")
                    .replaceAll("\u00a0", "") // Espaço nao-quebravel (&nbsp;)
                    .replaceAll("[^0-9,,\\.]", "") // Mantem numeros, virgulas e pontos
                    .trim();

            if (limpo.isEmpty()) {
                return -1.0;
            }

            // Tratamento de formato com base nos separadores presentes
            if (limpo.contains(",") && limpo.contains(".")) {
                // Formato brasileiro: 1.234,56 -> Ponto e depois virgula
                if (limpo.lastIndexOf('.') < limpo.lastIndexOf(',')) {
                    limpo = limpo.replace(".", "").replace(",", ".");
                } else {
                    // Formato americano: 1,234.56 -> Virgula e depois ponto
                    limpo = limpo.replace(",", "");
                }
            } else if (limpo.contains(",")) {
                // Se contem apenas virgula, ex: "499,90" ou "1.000" (se for milhar)
                int indexVirgula = limpo.lastIndexOf(',');
                // Se existirem exatamente 2 digitos apos a virgula, consideramos decimal
                if (limpo.length() - indexVirgula - 1 == 2) {
                    limpo = limpo.replace(",", ".");
                } else {
                    limpo = limpo.replace(",", "");
                }
            }

            return Double.parseDouble(limpo);
        } catch (NumberFormatException e) {
            System.err.println("[Erro Conversao] Nao foi possivel converter o texto '" + precoTexto + "' para numero: " + e.getMessage());
            return -1.0;
        } catch (Exception e) {
            System.err.println("[Erro Inesperado] Falha no parsePreco: " + e.getMessage());
            return -1.0;
        }
    }
}
