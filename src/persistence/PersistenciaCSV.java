package persistence;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import model.Produtor;
import model.SubZonaPlantio;
import model.Terreno;
import model.animais.LoteAnimal;
import model.plantas.Cultura;
import model.zonas.*;

/**
 * Gerencia a persistência dos dados do sistema em arquivos CSV dentro da pasta "dados/".
 * Permite salvar o planejamento concluído na Etapa 1 e recarregar os objetos na memória
 * a partir do segundo acesso do produtor. */
public class PersistenciaCSV {
    private static final String PASTA_DADOS = "dados";
    private static final String ARQUIVO_PROPRIEDADE = PASTA_DADOS + "/propriedade.csv";
    private static final String ARQUIVO_PLANTIO = PASTA_DADOS + "/subzonas_plantio.csv";
    private static final String ARQUIVO_ANIMAIS = PASTA_DADOS + "/lotes_animais.csv";

    /** Verifica se já existe um cadastro salvo para decidir entre Primeiro Acesso ou Painel Principal. */
    public static boolean existeCadastroSalvo(){
        File arquivo = new File(ARQUIVO_PROPRIEDADE);
        return arquivo.exists() && arquivo.length() > 0;
    }

    /** Remove ou substitui ponto e vírgula em campos de texto livre para não quebrar colunas CSV. */
    private static String sanitizarCSV(String texto) {
        if (texto == null) return "";
        return texto.replace(";", ",").trim();
    }

    /** Grava todos os dados da Etapa 1 nos arquivos CSV correspondentes. */
    public static void salvarPlanejamentoCompleto(Terreno terreno, ZonaHorta horta, ZonaSAF saf, ZonaPiqueteAnimal piquete) throws IOException {
        File pasta = new File(PASTA_DADOS);
        if (!pasta.exists()) {
            pasta.mkdirs(); // Cria um diretório com o nome do arquivo
        }

        salvarPropriedade(terreno);
        salvarSubZonasPlantio(horta, saf);
        salvarLotesAnimais(piquete);
    }

    // -------------------  1. SALVAR PRODUTOR, TERRENO E ZONAS  -------------------
    private static void salvarPropriedade(Terreno terreno) throws IOException {
        try (BufferedWriter escrever = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(ARQUIVO_PROPRIEDADE), StandardCharsets.UTF_8))) {
            Produtor produtor = terreno.getProdutor();
            ArrayList<Double> zona = terreno.getListaPercentualZonas();

            escrever.write("nomeProdutor;documento;objetivo;municipio;tamanhoM2;clima;solo;percHorta;percSAF;percAnimais;percCiclagem;percPreservacao");
            escrever.newLine();

            escrever.write(String.format("%s;%s;%s;%s;%s;%s;%s;%s;%s;%s;%s;%s",
                sanitizarCSV(produtor.getNomeCompleto()),
                sanitizarCSV(produtor.getDocumentoProprietario()),
                sanitizarCSV(produtor.getObjetivoTerreno()),
                sanitizarCSV(terreno.getMunicipio()),
                terreno.getTamanhoTerreno(),
                terreno.getClimaRegiao(),
                terreno.getTipoSolo(),
                zona.get(0), zona.get(1), zona.get(2), zona.get(3), zona.get(4)
            ));
            escrever.newLine();
        }
    }

    // -------------------  2. SALVAR SUB-ZONAS (HORTA E SAF)  -------------------
    private static void salvarSubZonasPlantio(ZonaHorta horta, ZonaSAF saf) throws IOException {
        try (BufferedWriter escrever = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(ARQUIVO_PLANTIO), StandardCharsets.UTF_8))) {
            escrever.write("zonaOrigem;culturaPrincipal;percentualSubZona;qtdAtual;consorcios");
            escrever.newLine();

            if (horta != null) {
                for (SubZonaPlantio sub : horta.getSubZonasHorta()) {
                    escrever.write(formatarLinhaSubZona("HORTA", sub));
                    escrever.newLine();
                }
            }
            if (saf != null) {
                for (SubZonaPlantio sub : saf.getSubZonasSAF()) {
                    escrever.write(formatarLinhaSubZona("SAF", sub));
                    escrever.newLine();
                }
            }
        }
    }

    private static String formatarLinhaSubZona(String origem, SubZonaPlantio sub) {
        // Formata consórcios como: Feijão:10|Jerimum:2
        StringBuilder consorciosStr = new StringBuilder();
        ArrayList<Cultura> comp = sub.getCulturasConsorciadasCanteiro();
        ArrayList<Integer> qtds = sub.getQuantidadesConsorciadas();

        for (int i = 0; i < comp.size(); i++) {
            if (i > 0) consorciosStr.append("|");
            consorciosStr.append(comp.get(i).getNomePlanta()).append(":").append(qtds.get(i));
        }

        return //HORTA;Milho;58;20;Feijão:10|Jerimum:2
            origem + ";" +
            sub.getCulturaPrincipalCanteiro().getNomePlanta() + ";" +
            sub.getSubPercentualZonaPlantasCanteiro() + ";" +
            sub.getQuantidadeAtualPlantasCanteiro() + ";" +
            (consorciosStr.isEmpty() ? "NENHUM" : consorciosStr.toString());
    }

    // -------------------  3. SALVAR LOTES DE ANIMAIS  -------------------
    private static void salvarLotesAnimais(ZonaPiqueteAnimal piquete) throws IOException {
        try (BufferedWriter escrever = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(ARQUIVO_ANIMAIS), StandardCharsets.UTF_8))) {
            escrever.write("indiceFixo;especie;subPercentual;qtdAtual");
            escrever.newLine();

            if (piquete != null) {
                ArrayList<LoteAnimal> lotes = piquete.getTamanhoSubLotesFinais();
                for (int i = 0; i < lotes.size(); i++) {
                    LoteAnimal lote = lotes.get(i);
                    escrever.write(i + ";" + lote.getEspecie().getNomeEspecie() + ";" + lote.getSubPercentualZona() + ";" + lote.getQuantidadeAtual());
                    escrever.newLine(); //6;Bovino;30;10
                }
            }
        }
    }

    // -------------------  4. CARREGAR TERRENO DO ARQUIVO CSV  -------------------
    /** Lê o arquivo propriedade.csv e reconstrói os objetos Produtor e Terreno na memória. */
    public static Terreno carregarTerreno() throws IOException {
        File arquivo = new File(ARQUIVO_PROPRIEDADE);
        if (!arquivo.exists()) return null;

        try (BufferedReader ler = new BufferedReader(new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            ler.readLine(); // Pula o cabeçalho
            String linha = ler.readLine(); // Onde estão os dados
            if (linha == null || linha.isBlank()) return null;

            String[] dados = linha.split(";");
            if (dados.length < 12) {
                throw new IOException("Arquivo propriedade.csv incompleto ou corrompido.");
            }

            Produtor produtor = new Produtor(
                dados[0],                        // nomeCompleto
                dados[1],                        // documento
                dados[2]                         // objetivo
            );
            Terreno terreno = new Terreno(
                produtor,
                dados[3],                        // município
                Double.parseDouble(dados[4]),    // tamanhoM2
                dados[5],                        // clima
                dados[6]                         // solo
            );

            // Restaura os 5 percentuais exatos salvos pelo usuário
            terreno.adicionandoPercentualZonas(
                Double.parseDouble(dados[7]),    // percHorta
                Double.parseDouble(dados[8]),    // percSAF
                Double.parseDouble(dados[9]),    // percAnimais
                Double.parseDouble(dados[10]),   // percCiclagem
                Double.parseDouble(dados[11])    // percPreservacao
            );
            return terreno;
        } catch (IllegalArgumentException e) {
            throw new IOException("Erro ao interpretar valores numéricos no arquivo salvo: " + e.getMessage(), e);
        }
    }
}

