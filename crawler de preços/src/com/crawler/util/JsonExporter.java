package com.crawler.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.crawler.model.HistoricoPreco;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilitario para persistencia de dados de historico de precos em arquivos no formato JSON.
 */
public class JsonExporter {

    /**
     * Salva uma lista de registros de HistoricoPreco em um arquivo JSON formatado.
     * 
     * @param historico Lista contendo o historico de precos.
     * @param caminhoArquivo Caminho do arquivo JSON de destino.
     */
    public static void salvarHistoricoEmJson(List<HistoricoPreco> historico, String caminhoArquivo) {
        if (historico == null || caminhoArquivo == null) {
            return;
        }

        System.out.println("Salvando o historico de precos em formato JSON...");

        // Cria o Gson configurando a impressao bonita (Pretty Printing) e o adaptador do LocalDate
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateTypeAdapter())
                .setPrettyPrinting()
                .create();

        try (FileWriter writer = new FileWriter(caminhoArquivo)) {
            gson.toJson(historico, writer);
            System.out.println("Historico salvo com sucesso no arquivo: " + caminhoArquivo);
        } catch (IOException e) {
            System.err.println("Erro ao gravar no arquivo JSON '" + caminhoArquivo + "': " + e.getMessage());
        }
    }

    /**
     * Carrega a lista de registros de HistoricoPreco a partir de um arquivo JSON.
     * 
     * @param caminhoArquivo Caminho do arquivo JSON de origem.
     * @return Lista contendo o historico carregado, ou uma nova lista vazia se nao existir ou houver falha.
     */
    public static List<HistoricoPreco> carregarHistoricoDeJson(String caminhoArquivo) {
        List<HistoricoPreco> historico = new ArrayList<>();
        if (caminhoArquivo == null) {
            return historico;
        }

        File arquivo = new File(caminhoArquivo);
        if (!arquivo.exists()) {
            System.out.println("Arquivo de historico '" + caminhoArquivo + "' nao encontrado. Iniciando nova lista.");
            return historico;
        }

        System.out.println("Carregando historico de precos do arquivo JSON...");

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateTypeAdapter())
                .create();

        try (FileReader reader = new FileReader(arquivo)) {
            Type listType = new TypeToken<List<HistoricoPreco>>() {}.getType();
            List<HistoricoPreco> carregado = gson.fromJson(reader, listType);
            if (carregado != null) {
                historico.addAll(carregado);
                System.out.println("Historico carregado com sucesso. Registros importados: " + historico.size());
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo JSON '" + caminhoArquivo + "': " + e.getMessage());
        }

        return historico;
    }
}

