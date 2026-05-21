package com.crawler.parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

/**
 * Analisador de HTML especifico para as Casas Bahia.
 */
public class CasasBahiaParser {

    /**
     * Extrai o preco de um produto a partir do HTML de uma pagina das Casas Bahia.
     * 
     * @param html O conteudo HTML da pagina do produto.
     * @return O preco extraido como double, ou -1.0 se nao for encontrado.
     */
    public static double extrairPrecoCasasBahia(String html) {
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

            // 2. Seletores CSS comuns utilizados pelas Casas Bahia para exibir precos
            String[] selectors = {
                "[data-testid=\"product-price\"]",      // Seletor moderno de preco
                "span.product-price-value",             // Seletor tradicional
                "span.price-sales",                     // Seletor tradicional 2
                "div.price-sales-container",            // Container
                "span#valorpixel",                      // Legado
                ".product-price",                       // Generico
                "span.sales-price"                      // Promocional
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
            System.err.println("Erro ao processar o HTML das Casas Bahia com Jsoup: " + e.getMessage());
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
            System.err.println("[Erro Conversao] Nao foi possivel converter o texto '" + precoTexto + "' para numero: " + e.getMessage());
            return -1.0;
        } catch (Exception e) {
            System.err.println("[Erro Inesperado] Falha no parsePreco: " + e.getMessage());
            return -1.0;
        }
    }
}
