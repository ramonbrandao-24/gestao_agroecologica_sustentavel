package persistence;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import model.Produtor;
import model.SubZonaPlantio;
import model.Terreno;
import model.animais.LoteAnimal;
import model.plantas.Cultura;
import model.zonas.*;

/**
 * Gera a Cartilha Agroecológica Personalizada em formato Markdown (.md)
 * estruturada
 * conforme as diretrizes de numeração progressiva (ABNT NBR 6024) e referências
 * técnicas (ABNT NBR 6023).
 */
public class GeradorCartilhaService {

        public static String gerarCartilhaPersonalizada(
                        Terreno terreno,
                        ZonaHorta horta,
                        ZonaSAF saf,
                        ZonaPiqueteAnimal piquete,
                        ZonaCiclagem ciclagem,
                        ZonaPreservacao preservacao) throws IOException {

                File pasta = new File("dados");
                if (!pasta.exists()) {
                        pasta.mkdirs();
                }

                Locale ptBR = Locale.of("pt", "BR"); // Define o padrão brasileiro para formatar números
                Produtor produtor = terreno.getProdutor();
                String nomeLimpo = produtor.getNomeCompleto().trim().replaceAll("[^a-zA-Z0-9]", "_");
                String caminhoArquivo = "dados/Cartilha_Agroecologica_" + nomeLimpo + ".md";
                String dataHoraAtual = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm"));

                try (BufferedWriter escrever = new BufferedWriter(
                                new OutputStreamWriter(new FileOutputStream(caminhoArquivo), StandardCharsets.UTF_8))) {

                        // ------------------- CAPA IDÊNTICA AO MODELO (PÁGINA 1 ISOLADA)
                        // -------------------
                        int anoAtual = LocalDateTime.now().getYear();

                        escrever.write(
                                        "<div style=\"display: flex; flex-direction: column; justify-content: space-between; align-items: center; text-align: center; height: 95vh; padding: 30px 20px; page-break-after: always;\">\n\n");

                        // 1. Espaçador invisível no topo para manter o título no centro vertical da
                        // folha
                        escrever.write("  <div></div>\n\n");

                        // 2. Bloco Central (Título + Subtítulo + Nome do Produtor)
                        escrever.write("  <div>\n");
                        escrever.write(
                                        "    <h2 style=\"border-bottom: none; font-size: 16pt; margin: 0; letter-spacing: 0.5px;\">SISTEMA DE GESTÃO AGROECOLÓGICA E SUSTENTÁVEL</h2>\n");
                        escrever.write(
                                        "    <p style=\"font-size: 11pt; margin: 6px 0 35px 0;\">Relatório Técnico de Planejamento Produtivo e Zoneamento Ambiental</p>\n");
                        escrever.write("    <p style=\"font-size: 10pt; font-weight: bold; margin: 0;\">"
                                        + produtor.getNomeCompleto().toUpperCase() + "</p>\n");
                        escrever.write("  </div>\n\n");

                        // 3. Rodapé da Capa (Localidade e Ano)
                        escrever.write("  <div>\n");
                        escrever.write("    <p style=\"font-size: 10pt; font-weight: bold; margin: 0;\">"
                                        + terreno.getMunicipio().toUpperCase() + "</p>\n");
                        escrever.write(
                                        "    <p style=\"font-size: 10pt; font-weight: bold; margin: 2px 0 0 0;\">"
                                                        + anoAtual + "</p>\n");
                        escrever.write("  </div>\n\n");

                        escrever.write("</div>\n\n");
                        // ------------------- FIM DA CAPA -------------------

                        // ------------------- CABEÇALHO E FICHA TÉCNICA (INÍCIO DA PÁGINA 2)
                        // -------------------
                        escrever.write("<div>\n\n");

                        // 1. Título Principal e Data de Emissão
                        escrever.write(
                                        "  <h2 style=\"border-bottom: none; font-size: 16pt; margin: 0; letter-spacing: 0.5px;\">CARTILHA TÉCNICA DE PLANEJAMENTO AGROECOLÓGICO E SUSTENTÁVEL</h2>\n");
                        escrever.write("  <p style=\"font-size: 10pt; margin: 4px 0 24px 0;\"><strong>Emissão:</strong> "
                                        + dataHoraAtual + "</p>\n\n");

                        // 2. Bloco: Dados Pessoais (Subtítulo centralizado + 2 colunas alinhadas)
                        escrever.write(
                                        "  <p style=\"text-align: center; font-size: 11pt; font-weight: bold; margin: 0 0 8px 0;\">Dados Pessoais</p>\n");
                        escrever.write(
                                        "  <div style=\"display: flex; justify-content: space-between; font-size: 10pt; line-height: 1.6; margin-bottom: 22px;\">\n");
                        escrever.write("    <div>\n");
                        escrever.write("      <div><strong>Produtor(a):</strong> " + produtor.getNomeCompleto()
                                        + "</div>\n");
                        escrever.write(
                                        "      <div><strong>Documento:</strong> " + produtor.getDocumentoProprietario()
                                                        + "</div>\n");
                        escrever.write("      <div><strong>Objetivo:</strong> " + produtor.getObjetivoTerreno()
                                        + "</div>\n");
                        escrever.write("    </div>\n");
                        escrever.write("    <div style=\"text-align: right;\">\n");
                        escrever.write("      <div><strong>Localidade:</strong> " + terreno.getMunicipio()
                                        + "</div>\n");
                        escrever.write("    </div>\n");
                        escrever.write("  </div>\n\n");

                        // 3. Bloco: Dados da Propriedade (Subtítulo centralizado + 3 colunas
                        // distribuídas)
                        escrever.write(
                                        "  <p style=\"text-align: center; font-size: 11pt; font-weight: bold; margin: 0 0 8px 0;\">Dados da Propriedade</p>\n");
                        escrever.write(String.format(ptBR,
                                        "  <div style=\"display: flex; justify-content: space-between; font-size: 10pt; margin-bottom: 18px;\">\n"
                                                        +
                                                        "    <div><strong>Área Total:</strong> %,.1f m²</div>\n" +
                                                        "    <div><strong>Clima:</strong> %s</div>\n" +
                                                        "    <div><strong>Solo Predominante:</strong> %s</div>\n" +
                                                        "  </div>\n\n",
                                        terreno.getTamanhoTerreno(), terreno.getClimaRegiao(), terreno.getTipoSolo()));

                        escrever.write("</div>\n\n");
                        escrever.write("---\n\n");
                        // ------------------- FIM DO CABEÇALHO -------------------

                        // 1 SEÇÃO PRIMÁRIA
                        escrever.write(
                                        "<h2 style=\"border-bottom: none; margin-top: 10px;\">1. DIAGNÓSTICO DO PORTE DA PROPRIEDADE</h2>\n\n");
                        String[] linhasPorte = terreno.getInformacoesPorteTerreno().split("\n");
                        for (String linha : linhasPorte) {
                                String[] partes = linha.split(": ", 2);
                                if (partes.length == 2) {
                                        escrever.write("* **" + partes[0] + ":** " + partes[1] + "\n");
                                }
                        }
                        escrever.write("\n---\n\n");

                        // 2 SEÇÃO PRIMÁRIA
                        escrever.write(
                                        "<h2 style=\"border-bottom: none; margin-top: 10px;\">2. MAPA DE ZONEAMENTO FUNCIONAL (VISÃO GERAL)</h2>\n\n");
                        ZonaAgroecologica[] todasZonas = { horta, saf, piquete, ciclagem, preservacao };
                        int subSecao = 1;
                        for (ZonaAgroecologica z : todasZonas) {
                                if (z != null && z.getTamanhoZonaPercentual() > 0) {
                                        escrever.write(String.format(ptBR,
                                                        "<h3 style=\"border-bottom: none;\">2.%d %s — %.1f%% (%,.1f m²)</h3>\n\n",
                                                        subSecao++, z.getTituloZona(), z.getTamanhoZonaPercentual(),
                                                        z.getTamanhoZonaM2()));

                                        for (String linhaDesc : z.getDescricaoZona().split("\n")) {
                                                String limpa = linhaDesc.replace("• ", "");
                                                String[] partes = limpa.split(": ", 2);
                                                if (partes.length == 2) {
                                                        escrever.write("* **" + partes[0] + ":** " + partes[1] + "\n");
                                                } else {
                                                        escrever.write("* " + limpa + "\n");
                                                }
                                        }
                                        escrever.write("\n");
                                }
                        }
                        escrever.write("---\n\n");

                        // 3 SEÇÃO PRIMÁRIA
                        escrever.write(
                                        "<h2 style=\"border-bottom: none; margin-top: 10px;\">3. GUIA PRÁTICO DE CULTIVO, ESPAÇAMENTO E CONSÓRCIOS</h2>\n\n");
                        if (horta != null && !horta.getSubZonasHorta().isEmpty()) {
                                escrever.write(String.format(ptBR,
                                                "<h3 style=\"border-bottom: none;\">3.1 Zona 1: Horta Biointensiva e Medicinal (%,.1f m²)</h3>\n\n",
                                                horta.getTamanhoZonaM2()));
                                escreverSubZonas(escrever, horta.getSubZonasHorta(), "3.1", "Canteiro", ptBR);
                        }
                        if (saf != null && !saf.getSubZonasSAF().isEmpty()) {
                                escrever.write(String.format(ptBR,
                                                "<h3 style=\"border-bottom: none;\">3.2 Zona 2: Sistema Agroflorestal — SAF (%,.1f m²)</h3>\n\n",
                                                saf.getTamanhoZonaM2()));
                                escreverSubZonas(escrever, saf.getSubZonasSAF(), "3.2", "Talhão", ptBR);
                        }
                        escrever.write("---\n\n");

                        // 4 SEÇÃO PRIMÁRIA
                        escrever.write(
                                        "<h2 style=\"border-bottom: none; margin-top: 10px;\">4. PLANO DE CRIAÇÃO ANIMAL E BEM-ESTAR</h2>\n\n");
                        if (piquete != null && piquete.getTamanhoZonaPercentual() > 0) {
                                escrever.write(String.format(ptBR,
                                                "<h3 style=\"border-bottom: none;\">4.1 Zona 3: Piquetes e Integração Animal (%,.1f m²)</h3>\n\n",
                                                piquete.getTamanhoZonaM2()));
                                boolean temAnimal = false;
                                for (LoteAnimal lote : piquete.getTamanhoSubLotesFinais()) {
                                        if (lote.getSubPercentualZona() > 0) {
                                                temAnimal = true;
                                                escrever.write(String.format(ptBR,
                                                                "* **Espécie:** %s — %,.2f m² (%.1f%% da zona animal)\n",
                                                                lote.getEspecie().getNomeEspecie(),
                                                                lote.getAreaDestinadaM2(),
                                                                lote.getSubPercentualZona()));
                                                escrever.write("  * **Lotação:** " + lote.getQuantidadeAtual()
                                                                + " animais iniciais *(Capacidade ética máxima: "
                                                                + lote.getCapacidadeMaxima()
                                                                + ")*\n");
                                                if (lote.getEspecie().isExigeTanque()) {
                                                        escrever.write(
                                                                        "  * **Atenção Estrutural:** Exige construção de tanque escavado ou elevado com oxigenação.\n");
                                                }
                                                escrever.write(
                                                                "  * **Integração Ecológica:** "
                                                                                + lote.getEspecie().getDicaIntegracao()
                                                                                + "\n\n");
                                        }
                                }
                                if (!temAnimal)
                                        escrever.write("* Nenhum lote animal alocado até o momento.\n\n");
                        } else {
                                escrever.write("* Zona de integração animal não ativada neste planejamento.\n\n");
                        }
                        escrever.write("---\n\n");

                        // 5 SEÇÃO PRIMÁRIA
                        escrever.write(
                                        "<h2 style=\"border-bottom: none; margin-top: 10px;\">5. IMPLANTAÇÃO PRÁTICA: CICLAGEM E PRESERVAÇÃO</h2>\n\n");
                        if (ciclagem != null && ciclagem.getTamanhoZonaPercentual() > 0) {
                                escrever.write(String.format(ptBR,
                                                "<h3 style=\"border-bottom: none;\">5.1 Zona 4: Ciclagem de Nutrientes (%,.1f m²)</h3>\n\n",
                                                ciclagem.getTamanhoZonaM2()));
                                escrever.write(
                                                "* **Estruturação:** Monte leiras de compostagem em local sombreado e ventilado, intercalando camadas de material seco (palha, folhas de poda do SAF) e material úmido (esterco dos animais, restos da horta).\n");
                                escrever.write(
                                                "* **Ponto de Uso:** Revire a pilha a cada 15 dias e mantenha úmida (sem encharcar). O composto estará pronto em 60 a 90 dias, quando estiver escuro, frio e com cheiro de terra de mata.\n\n");
                        }
                        if (preservacao != null && preservacao.getTamanhoZonaPercentual() > 0) {
                                escrever.write(String.format(ptBR,
                                                "<h3 style=\"border-bottom: none;\">5.2 Zona 5: Preservação e Biodiversidade (%,.1f m²)</h3>\n\n",
                                                preservacao.getTamanhoZonaM2()));
                                escrever.write(
                                                "* **Estruturação:** Mantenha a vegetação nativa preservada e implante barreiras quebra-vento nas bordas contra o vento dominante (usando árvores rústicas como gliricídia, leucena ou espécies nativas locais).\n");
                                escrever.write(
                                                "* **Meliponicultura:** Instale caixas de abelhas sem ferrão adaptadas ao clima local voltadas para o sol da manhã, aumentando em até 30% a frutificação do SAF.\n\n");
                        }
                        escrever.write("---\n\n");

                        // 6 SEÇÃO PRIMÁRIA
                        escrever.write(
                                        "<h2 style=\"border-bottom: none; margin-top: 10px;\">6. INSIGHTS PERSONALIZADOS PARA SUA PROPRIEDADE</h2>\n\n");
                        escreverInsightsPersonalizados(escrever, terreno, piquete, ciclagem);
                        escrever.write("\n---\n\n");

                        // 7 SEÇÃO PRIMÁRIA (REFERÊNCIAS NBR 6023)
                        escrever.write("<h2 style=\"border-bottom: none; margin-top: 10px;\">7. REFERÊNCIAS TÉCNICAS</h2>\n\n");
                        escrever.write(
                                        "PEREIRA FILHO, I. A.; RAMALHO, M. A. P.; CRUZ, J. C. **Consórcio milho-feijão**. Sete Lagoas: Embrapa Milho e Sorgo, 2000.\n\n");
                        escrever.write(
                                        "WILLEY, R. W. Intercropping — Its Importance and Research Needs. Part 1. Competition and Yield Advantages. **Field Crop Abstracts**, v. 32, p. 1-10, 1979.\n\n");
                        escrever.write("---\n\n");

                        // NOTA TÉCNICA FINAL
                        escrever.write(
                                        "> **Aviso Técnico:** Este plano foi gerado com base em princípios agroecológicos e parâmetros técnicos gerais. Recomenda-se consultar um Engenheiro Agrônomo, Zootecnista ou técnico da extensão rural (EMATER) local para análises de solo.\n");
                }

                return caminhoArquivo;
        }

        private static void escreverSubZonas(BufferedWriter escrever, ArrayList<SubZonaPlantio> subZonas,
                        String prefixoSecao, String tipoSubZona, Locale ptBR) throws IOException {
                int contador = 1;
                for (SubZonaPlantio sub : subZonas) {
                        Cultura principal = sub.getCulturaPrincipalCanteiro();
                        escrever.write(String.format(ptBR,
                                        "<h4 style=\"border-bottom: none;\">%s.%d %s de %s — %,.2f m² (%.1f%% da zona)</h4>\n\n",
                                        prefixoSecao, contador++, tipoSubZona, principal.getNomePlanta(),
                                        sub.getAreaDestinadaZonaPlantasCanteiroM2(),
                                        sub.getSubPercentualZonaPlantasCanteiro()));
                        escrever.write("* **Cultura Principal:** " + principal.getNomePlanta() + "\n");
                        escrever.write(String.format(ptBR, "* **Quantidade:** %,d pés *(Capacidade máxima: %,d)*\n",
                                        sub.getQuantidadeAtualPlantasCanteiro(),
                                        sub.getQuantidadeMaximaPlantasCanteiro()));
                        escrever.write("* **Espaçamento e Manejo:** " + principal.getGuiaManejo() + "\n");

                        if (!principal.getAvisoPrePlantio().isBlank()) {
                                escrever.write("> **Alerta de Pré-Plantio:** " + principal.getAvisoPrePlantio() + "\n");
                        }

                        ArrayList<Cultura> companheiras = sub.getCulturasConsorciadasCanteiro();
                        ArrayList<Integer> qtds = sub.getQuantidadesConsorciadas();
                        if (!companheiras.isEmpty()) {
                                escrever.write("* **Consórcio nas Entrelinhas (50% de densidade — Índice LER):**\n");
                                for (int i = 0; i < companheiras.size(); i++) {
                                        Cultura comp = companheiras.get(i);
                                        escrever.write(String.format(ptBR,
                                                        "  * **%s (%,d pés):** Plantar intercalado nas ruas da cultura principal. %s\n",
                                                        comp.getNomePlanta(), qtds.get(i), comp.getGuiaManejo()));
                                }
                        }
                        escrever.write("\n");
                }
        }

        private static void escreverInsightsPersonalizados(BufferedWriter escrever, Terreno terreno,
                        ZonaPiqueteAnimal piquete, ZonaCiclagem ciclagem) throws IOException {
                String obj = terreno.getProdutor().getObjetivoTerreno();
                String solo = terreno.getTipoSolo();
                if (Produtor.CONSUMO_FAMILIAR.equals(obj)) {
                        escrever.write(
                                        "* Estratégia de Consumo Familiar: Faça o plantio escalonado (plante pequenas quantidades a cada 15 dias) para ter colheita fresca toda semana sem desperdício.\n");
                } else if (Produtor.VENDA_REGULAR.equals(obj)) {
                        escrever.write(
                                        "* Estratégia de Venda Regular: Padronize a colheita nas primeiras horas da manhã, mantenha a higiene pós-colheita e organize entregas semanais de cestas agroecológicas.\n");
                } else if (Produtor.VENDA_ENTRESSAFRA.equals(obj)) {
                        escrever.write(
                                        "* Estratégia de Entressafra: Priorize o armazenamento adequado de grãos secos, cura de bulbos (cebola/alho), conservação de raízes no solo (mandioca) e produção de polpas congeladas.\n");
                }
                if (Terreno.ARENOSO.equals(solo)) {
                        escrever.write(
                                        "* Manejo de Solo Arenoso: Solos arenosos perdem água e nutrientes rápido. Mantenha sempre uma camada grossa de cobertura morta (palhada/mulching) sobre os canteiros.\n");
                } else if (Terreno.ARGILOSO.equals(solo)) {
                        escrever.write(
                                        "* Manejo de Solo Argiloso: Evite o pisoteio quando estiver muito úmido para não compactar e garanta boa drenagem nos canteiros.\n");
                } else if (Terreno.PEDREGOSO.equals(solo)) {
                        escrever.write(
                                        "* Manejo de Solo Pedregoso: Utilize canteiros elevados com composto orgânico e priorize espécies rústicas de raízes adaptadas.\n");
                }
                if (piquete != null && piquete.getTamanhoZonaPercentual() > 0 && ciclagem != null
                                && ciclagem.getTamanhoZonaPercentual() > 0) {
                        escrever.write(
                                        "* Ciclo Fechado (Zero Desperdício): Direcione o esterco dos animais e sobras vegetais para a Zona de Ciclagem. Nunca aplique esterco fresco direto nas raízes; aguarde o curtimento.\n");
                }
        }
}