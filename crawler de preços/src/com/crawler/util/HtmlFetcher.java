package com.crawler.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Utilitario para buscar o conteudo HTML de uma pagina web.
 */
public class HtmlFetcher {

    // User-Agent padrao para simular um navegador real e evitar bloqueios simples
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    /**
     * Busca o HTML de uma pagina web a partir de sua URL.
     * 
     * @param urlString URL da pagina web.
     * @return O HTML da pagina como String, ou null em caso de falha.
     */
    public static String fetchHtml(String urlString) {
        StringBuilder html = new StringBuilder();
        HttpURLConnection connection = null;

        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            
            // Configurando a requisicao com headers de navegador real
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setRequestProperty("Accept-Language", "pt-BR,pt;q=0.9,en-US;q=0.8,en;q=0.7");
            connection.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8");
            
            // Definindo timeouts de conexao e leitura
            connection.setConnectTimeout(8000); // 8 segundos de timeout de conexao
            connection.setReadTimeout(8000);    // 8 segundos de timeout de leitura
            
            // Verifica o codigo de status da resposta HTTP
            int responseCode = connection.getResponseCode();
            
            // Tratamento especifico de erros 403 (Proibido) e 500 (Erro no Servidor)
            if (responseCode == 403) {
                System.err.println("[Erro HTTP 403] Acesso proibido/recusado pelo servidor para a URL: " + urlString);
                return null;
            } else if (responseCode == 500) {
                System.err.println("[Erro HTTP 500] Erro interno do servidor remoto para a URL: " + urlString);
                return null;
            } else if (responseCode != HttpURLConnection.HTTP_OK) {
                System.err.println("[Erro HTTP " + responseCode + "] Falha na requisicao para a URL: " + urlString);
                return null;
            }

            // Le a resposta usando UTF-8 para evitar problemas com caracteres especiais
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    html.append(line).append("\n");
                }
            }

        } catch (Exception e) {
            System.err.println("Erro durante a requisicao HTTP para a URL " + urlString + ": " + e.getMessage());
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }

        return html.toString();
    }
}
