package com.crawler.parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

/**
 * Analisador de HTML especifico para a Pichau.
 */
public class PichauParser {

    /**
     * Extrai o preco de um produto a partir do HTML de uma pagina da Pichau.
     * 
     * @param html O conteudo HTML da pagina do produto.
     * @return O preco extraido como double, ou -1.0 se nao for encontrado.
     */
    public static double extrairPrecoPichau(String html) {
        if (html == null || html.trim().isEmpty()) {
            return -1.0;
        }

        try {
            Document doc = Jsoup.parse(html);
            if (doc == null) {
                return -1.0;
            }

            // 1. Tentar buscar tags de metadados SEO (contem o valor limpo no padrao 1299.90)
            Element metaPrice = doc.selectFirst("meta[itemprop=price]");
            if (metaPrice != null) {
                String priceAttr = metaPrice.attr("content").trim();
                if (!priceAttr.isEmpty()) {
                    double preco = parsePreco(priceAttr);
                    if (preco > 0) {
                        return preco;
                    }
                }
            }

            // 2. Seletores CSS comuns utilizados pela Pichau para exibir precos de produtos
            String[] selectors = {
                "[data-testid=\"price-value\"]",       // Seletor moderno de preco
                ".priceCard",                          // Classe do container de preco
                "[class*=\"priceCard\"]",              // Classes similares a priceCard
                "div.price-sales",                     // Seletor de preco de venda tradicional
                ".jss-price",                          // Preco com prefixo jss
                "span.price-sales"                     // Preco promocional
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
            System.err.println("Erro ao processar o HTML da Pichau com Jsoup: " + e.getMessage());
        }

        return -1.0;
    }

    /**
     * Limpa e converte a string de preco para um tipo double.
     */
    private static double parsePreco(String precoTexto) {
        if (precoTexto == null || precoTexto.trim().isEmpty()) {
            return -1.0;
        }

        try {
            String limpo = precoTexto
                    .replace("R$", "")
                    .replace("R$ ", "")
                    .replace("$", "")
                    .replaceAll("\u00a0", "")
                    .replaceAll("[^0-9,,\\.]", "")
                    .trim();

            if (limpo.isEmpty()) {
                return -1.0;
            }

            if (limpo.contains(",") && limpo.contains(".")) {
                if (limpo.lastIndexOf('.') < limpo.lastIndexOf(',')) {
                    limpo = limpo.replace(".", "").replace(",", ".");
                } else {
                    limpo = limpo.replace(",", "");
                }
            } else if (limpo.contains(",")) {
                int indexVirgula = limpo.lastIndexOf(',');
                if (limpo.length() - indexVirgula - 1 == 2) {
                    limpo = limpo.replace(",", ".");
                } else {
                    limpo = limpo.replace(",", "");
                }
            }

            return Double.parseDouble(limpo);
        } catch (NumberFormatException e) {
            System.err.println("[Erro Conversao Pichau] Nao foi possivel converter '" + precoTexto + "' para numero: " + e.getMessage());
            return -1.0;
        } catch (Exception e) {
            System.err.println("[Erro Inesperado Pichau] Falha no parsePreco: " + e.getMessage());
            return -1.0;
        }
    }
}
