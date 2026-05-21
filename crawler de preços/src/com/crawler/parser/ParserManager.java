package com.crawler.parser;

/**
 * Gerenciador responsavel por direcionar o HTML da loja correspondente ao parser correto.
 */
public class ParserManager {

    /**
     * Obtem o preco de um produto baseado na loja fornecida e no conteudo HTML da pagina.
     * 
     * @param loja O nome da loja (ex: "Amazon", "Kabum").
     * @param html O conteudo HTML da pagina.
     * @return O preco extraido como double, ou -1.0 caso a loja nao seja suportada ou ocorra erro.
     */
    public static double obterPreco(String loja, String html) {
        if (loja == null || html == null) {
            return -1.0;
        }

        // Normaliza o nome da loja para evitar problemas com maiusculas/minusculas ou espacos
        String lojaNormalizada = loja.trim().toLowerCase();

        switch (lojaNormalizada) {
            case "amazon":
                return AmazonParser.extrairPrecoAmazon(html);
            case "kabum":
                return KabumParser.extrairPrecoKabum(html);
            case "casas bahia":
            case "casasbahia":
                return CasasBahiaParser.extrairPrecoCasasBahia(html);
            case "pichau":
                return PichauParser.extrairPrecoPichau(html);
            case "terabyte":
            case "terabyteshop":
                return TerabyteParser.extrairPrecoTerabyte(html);
            default:
                System.err.println("Loja nao suportada para extracao de preco: " + loja);
                return -1.0;
        }
    }
}
