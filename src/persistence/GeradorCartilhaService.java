package persistence;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import model.Produtor;
import model.SubZonaPlantio;
import model.Terreno;
import model.animais.LoteAnimal;
import model.plantas.Cultura;
import model.zonas.ZonaAgroecologica;
import model.zonas.ZonaCiclagem;
import model.zonas.ZonaHorta;
import model.zonas.ZonaPiqueteAnimal;
import model.zonas.ZonaPreservacao;
import model.zonas.ZonaSAF;

/**
 * Gera uma cartilha/plano informativo em PDF na pasta Downloads do usuário,
 * mantendo
 * um arquivo HTML auxiliar acessível. A diagramação inspira-se em convenções de
 * relatórios técnicos (ABNT NBR 10719, NBR 6024 e NBR 6023:2025), mas não
 * declara
 * certificação orgânica, conformidade jurídica ou substituição de laudo
 * técnico.
 */
public final class GeradorCartilhaService {
        private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
        private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", PT_BR);
        private static final String AVISO = "Este documento é um instrumento educativo e de planejamento preliminar. "
                        + "Não é laudo agronômico, projeto executivo, licença ambiental, certificação orgânica, recomendação veterinária "
                        + "ou parecer jurídico. Confirme espécie/cultivar, disponibilidade hídrica, solo, instalações, sanidade e "
                        + "legislação aplicável com assistência técnica local.";

        private GeradorCartilhaService() {
        }

        /**
         * Gera o Plano Agroecológico em PDF na pasta Downloads do usuário (sem expor
         * CPF/CNPJ).
         * Retorna o caminho absoluto do arquivo gerado.
         */
        public static String gerarCartilhaPersonalizada(
                        Terreno terreno,
                        ZonaHorta horta,
                        ZonaSAF saf,
                        ZonaPiqueteAnimal piquete,
                        ZonaCiclagem ciclagem,
                        ZonaPreservacao preservacao) throws IOException {

                if (terreno == null || terreno.getProdutor() == null) {
                        throw new IllegalArgumentException(
                                        "Terreno e produtor são obrigatórios para gerar a cartilha.");
                }

                Path dirDownloads = Path.of(System.getProperty("user.home"), "Downloads").toAbsolutePath().normalize();
                Files.createDirectories(dirDownloads);

                String nomeLimpo = terreno.getProdutor().getNomeCompleto().trim().replaceAll("[^\\p{L}0-9]+", "_");
                Path htmlTemp = Files.createTempFile("Plano_Agroecologico_" + nomeLimpo + "_", ".html");
                Path pdfDestino = dirDownloads.resolve("Plano_Agroecologico_" + nomeLimpo + ".pdf");

                String htmlConteudo = montarHtml(terreno, horta, saf, piquete, ciclagem, preservacao);
                Files.writeString(htmlTemp, htmlConteudo, StandardCharsets.UTF_8);

                boolean pdfOk = converterHtmlParaPdf(htmlTemp, pdfDestino);
                Files.deleteIfExists(htmlTemp);

                if (!pdfOk) {
                        Path htmlFallback = dirDownloads.resolve("Plano_Agroecologico_" + nomeLimpo + ".html");
                        Files.writeString(htmlFallback, htmlConteudo, StandardCharsets.UTF_8);
                        return htmlFallback.toString();
                }

                return pdfDestino.toString();
        }

        private static boolean converterHtmlParaPdf(Path htmlOrigem, Path pdfDestino) {
                List<String> candidatos = new ArrayList<>();
                String chromeEnv = System.getenv("CHROME_BIN");
                if (chromeEnv != null && !chromeEnv.isBlank()) {
                        candidatos.add(chromeEnv.trim());
                }
                candidatos.add("msedge");
                candidatos.add("C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe");
                candidatos.add("C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe");
                candidatos.add("google-chrome");
                candidatos.add("C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe");
                candidatos.add("chromium");
                candidatos.add("chromium-browser");

                String uriHtml = htmlOrigem.toUri().toString();
                String caminhoSaida = pdfDestino.toAbsolutePath().toString();

                for (String bin : candidatos) {
                        try {
                                ProcessBuilder pb = new ProcessBuilder(
                                                bin,
                                                "--headless",
                                                "--disable-gpu",
                                                "--no-pdf-header-footer",
                                                "--print-to-pdf=" + caminhoSaida,
                                                uriHtml);
                                pb.redirectErrorStream(true);
                                Process processo = pb.start();
                                boolean terminou = processo.waitFor(20, TimeUnit.SECONDS);
                                if (!terminou) {
                                        processo.destroyForcibly();
                                        continue;
                                }
                                if (processo.exitValue() == 0 && Files.isRegularFile(pdfDestino)
                                                && Files.size(pdfDestino) > 500) {
                                        return true;
                                }
                        } catch (Exception ignored) {
                                // Tenta o próximo executável disponível
                        }
                }
                return false;
        }

        private static String montarHtml(
                        Terreno terreno, ZonaHorta horta, ZonaSAF saf,
                        ZonaPiqueteAnimal piquete, ZonaCiclagem ciclagem, ZonaPreservacao preservacao) {

                StringBuilder b = new StringBuilder(20000);
                Produtor produtor = terreno.getProdutor();
                String nome = produtor.getNomeCompleto();
                String localidade = terreno.getMunicipio().isBlank() ? "Localidade não informada"
                                : terreno.getMunicipio();
                int anoAtual = LocalDate.now().getYear();

                b.append("<!doctype html><html lang=\"pt-BR\"><head><meta charset=\"utf-8\">")
                                .append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
                                .append("<title>Plano Agroecológico Informativo — ").append(esc(nome))
                                .append("</title>")
                                .append("<style>").append(css()).append("</style></head><body>");

                // ------------------- CAPA -------------------
                b.append("<header class=\"capa\">")
                                .append("  <div class=\"capa-topo\"><p class=\"institucional\">SISTEMA DE GESTÃO AGROECOLÓGICA E SUSTENTÁVEL</p>")
                                .append("  <p class=\"sub-institucional\">Planejamento Produtivo Preliminar e Zoneamento Ambiental</p></div>")
                                .append("  <div class=\"capa-centro\"><h1>CARTILHA TÉCNICA DA PROPRIEDADE</h1>")
                                .append("  <p class=\"subtitulo\">Zoneamento funcional, consórcios e diretrizes de manejo sustentável</p>")
                                .append("  <p class=\"autor-capa\">").append(esc(nome.toUpperCase(PT_BR)))
                                .append("</p></div>")
                                .append("  <div class=\"capa-rodape\"><p>").append(esc(localidade.toUpperCase(PT_BR)))
                                .append("</p>")
                                .append("  <p>").append(anoAtual).append("</p></div>")
                                .append("</header>");

                // ------------------- CORPO DO DOCUMENTO -------------------
                b.append("<main>");

                // 1 IDENTIFICAÇÃO E ESCOPO
                b.append("<section><h2>1 IDENTIFICAÇÃO E ESCOPO</h2>")
                                .append("<dl class=\"ficha\">")
                                .append(item("Produtor(a)", nome))
                                .append(item("Localidade", localidade))
                                .append(item("Objetivo produtivo", produtor.getObjetivoTerreno()))
                                .append(item("Data de emissão", LocalDate.now().format(DATA)))
                                .append("</dl>")
                                .append("<p>Este documento organiza os parâmetros registrados no sistema e apresenta orientações técnicas preliminares. ")
                                .append("Por segurança de dados, documentos pessoais (CPF/CNPJ) não são impressos neste relatório.</p>")
                                .append("<div class=\"alerta\"><strong>Nota de escopo e responsabilidade:</strong> ")
                                .append(esc(AVISO)).append("</div>")
                                .append("</section>");

                // 2 CARACTERIZAÇÃO DA PROPRIEDADE
                b.append("<section><h2>2 CARACTERIZAÇÃO DA PROPRIEDADE</h2>")
                                .append("<dl class=\"ficha\">")
                                .append(item("Área total cadastrada", fmt(terreno.getTamanhoTerreno()) + " m²"))
                                .append(item("Clima predominante", terreno.getClimaRegiao()))
                                .append(item("Tipo de solo informado", terreno.getTipoSolo()))
                                .append("</dl>")
                                .append("<p><strong>Classificação interna do sistema:</strong> ")
                                .append(esc(terreno.getInformacoesPorteTerreno().replace("\n", " — ")))
                                .append(". <em>(Nota: trata-se de agrupamento programático interno para sugestão inicial de áreas; não constitui classificação fundiária ou enquadramento legal.)</em></p>")
                                .append("</section>");

                // 3 ZONEAMENTO FUNCIONAL PROPOSTO
                b.append("<section><h2>3 ZONEAMENTO FUNCIONAL PROPOSTO</h2>")
                                .append("<p>A distribuição abaixo reflete os percentuais sugeridos ou ajustados durante o planejamento. ")
                                .append("Sua implantação física deve respeitar o relevo, a disponibilidade de água e a legislação ambiental vigente ")
                                .append("(Áreas de Preservação Permanente — APPs e Reserva Legal).</p>")
                                .append("<table><thead><tr><th scope=\"col\">Zona Agroecológica</th><th scope=\"col\">Percentual</th><th scope=\"col\">Área Estimada</th></tr></thead><tbody>");

                ZonaAgroecologica[] zonas = { horta, saf, piquete, ciclagem, preservacao };
                for (ZonaAgroecologica z : zonas) {
                        if (z != null) {
                                b.append("<tr><th scope=\"row\">").append(esc(z.getTituloZona())).append("</th>")
                                                .append("<td>").append(fmt(z.getTamanhoZonaPercentual()))
                                                .append("%</td>")
                                                .append("<td>").append(fmt(z.getTamanhoZonaM2()))
                                                .append(" m²</td></tr>");
                        }
                }
                b.append("</tbody></table>");

                int sub = 1;
                for (ZonaAgroecologica z : zonas) {
                        if (z != null && z.getTamanhoZonaPercentual() > 0) {
                                b.append("<h3>3.").append(sub++).append(" ").append(esc(z.getTituloZona()))
                                                .append("</h3><ul>");
                                for (String linha : z.getDescricaoZona().split("\n")) {
                                        String limpa = linha.replace("• ", "");
                                        String[] partes = limpa.split(": ", 2);
                                        if (partes.length == 2) {
                                                b.append("<li><strong>").append(esc(partes[0])).append(":</strong> ")
                                                                .append(esc(partes[1])).append("</li>");
                                        } else {
                                                b.append("<li>").append(esc(limpa)).append("</li>");
                                        }
                                }
                                b.append("</ul>");
                        }
                }
                b.append("</section>");

                // 4 HORTA BIOINTENSIVA E CULTIVOS
                b.append("<section><h2>4 HORTA BIOINTENSIVA E CULTIVOS</h2>");
                if (horta == null || horta.getSubZonasHorta().isEmpty()) {
                        b.append("<p>Nenhum canteiro cadastrado nesta etapa.</p>");
                } else {
                        escreverSubzonas(b, horta.getSubZonasHorta(), "4", "Canteiro");
                }
                b.append("<p class=\"nota-tecnica\"><strong>Diretrizes técnicas (Horta e Irrigação):</strong> Hortas em pequenos espaços podem combinar ")
                                .append("folhosas, raízes e condimentos respeitando luminosidade, espaço e exigência hídrica de cada espécie. ")
                                .append("No Semiárido, hortaliças sensíveis ao calor (como alface) exigem escolha de cultivares adaptadas de verão, ")
                                .append("época favorável ou sombreamento, e não exclusão automática. A irrigação deve responder à umidade ")
                                .append("observada no solo, ao clima e à fase da cultura, priorizando sistemas localizados bem dimensionados. ")
                                .append("A rotação por famílias botânicas auxilia no manejo fitossanitário, mas não substitui a análise de compatibilidade ")
                                .append("de consórcios nem garante erradicação de patógenos de ampla gama de hospedeiros.</p>")
                                .append("</section>");

                // 5 SISTEMA AGROFLORESTAL (SAF)
                b.append("<section><h2>5 SISTEMA AGROFLORESTAL (SAF)</h2>");
                if (saf == null || saf.getSubZonasSAF().isEmpty()) {
                        b.append("<p>Nenhum talhão agroflorestal cadastrado nesta etapa.</p>");
                } else {
                        escreverSubzonas(b, saf.getSubZonasSAF(), "5", "Talhão");
                }
                b.append("<p class=\"nota-tecnica\"><strong>Diretrizes técnicas (SAF):</strong> O arranjo espacial e temporal de um SAF deve ")
                                .append("considerar arquitetura de copa, competição por luz e água, regime de chuvas/estiagem, solo e capacidade de manejo. ")
                                .append("Os valores de área mínima por planta e o teto de 50% da área para entrelinhas utilizados nos cálculos são ")
                                .append("parâmetros conservadores internos do sistema para planejamento inicial, não regras agronômicas universais.</p>")
                                .append("</section>");

                // 6 CRIAÇÃO ANIMAL E BEM-ESTAR
                b.append("6 CRIAÇÃO ANIMAL E INTEGRAÇÃO");
                boolean temLote = false;
                if (piquete != null && piquete.getTamanhoZonaPercentual() > 0) {
                        int subAnimal = 1;
                        for (LoteAnimal lote : piquete.getTamanhoSubLotesFinais()) {
                                if (lote.getSubPercentualZona() > 0) {
                                        temLote = true;
                                        b.append("6.").append(subAnimal++).append(" ")
                                                        .append(esc(lote.getEspecie().getNomeEspecie())).append("")
                                                        .append("Área destinada: ")
                                                        .append(fmt(lote.getAreaDestinadaM2())).append(" m² (")
                                                        .append(fmt(lote.getSubPercentualZona()))
                                                        .append("% da zona animal)")
                                                        .append("Lotação planejada: ").append(lote.getQuantidadeAtual())
                                                        .append(" animais iniciais (limite interno do catálogo: ")
                                                        .append(lote.getCapacidadeMaxima()).append(")");
                                        if (lote.getEspecie().isExigeTanque()) {
                                                b.append("Infraestrutura hídrica: Exige viveiro/tanque escavado ou elevado com controle de oxigenação e renovação.");
                                        }
                                        b.append("Integração ecológica: ")
                                                        .append(esc(lote.getEspecie().getDicaIntegracao())).append("")
                                                        .append("");
                                }
                        }
                }
                if (!temLote) {
                        b.append("Nenhum lote animal alocado neste planejamento.");
                }
                b.append("<p class=\"nota-tecnica\"><strong>Diretrizes técnicas:</strong> As densidades utilizadas pelo software ")
                                .append("são referências preliminares inspiradas na Portaria MAPA nº 52/2021 (regulamento técnico da produção orgânica, que ")
                                .append("distingue abrigo interno, área externa, sombreamento arbóreo e peso vivo para ruminantes). Não constituem limite ")
                                .append("legal único, pois a lotação real depende da capacidade de suporte da pastagem, clima, peso vivo e manejo [10]. ")
                                .append("Na piscicultura, o povoamento depende da espécie, biomassa final, qualidade da água e aeração, e não apenas da área superficial [12] [13].")
                                .append("</p></section>");
                // 7 CICLAGEM DE NUTRIENTES, REÚSO E PRESERVAÇÃO
                b.append("7 CICLAGEM DE NUTRIENTES, REÚSO E PRESERVAÇÃO");
                if (ciclagem != null && ciclagem.getTamanhoZonaPercentual() > 0) {
                        b.append("Compostagem Aeróbia (Zona 4 — ").append(fmt(ciclagem.getTamanhoZonaM2()))
                                        .append(" m²): ")
                                        .append("Intercale camadas de material rico em carbono (palhada, podas trituradas) e nitrogênio (esterco animal, restos vegetais). ")
                                        .append("Nunca aplique esterco ou resíduos orgânicos in natura diretamente nas lavouras; aguarde a estabilização e ")
                                        .append("maturação térmica do composto, mantendo umidade equilibrada (faixa de 50% a 60% em processos aeróbios controlados) e ")
                                        .append("reviramentos conforme a temperatura e aeração da leira [14] [15].");
                }
                b.append("Reúso de Água de Piscicultura: A água de trocas parciais de tanques contém nutrientes (nitrogênio e fósforo) ")
                                .append("que podem auxiliar na fertirrigação, mas exige avaliação sanitária e microbiológica — especialmente em hortaliças folhosas ")
                                .append("consumidas cruas — evitando escoamento superficial para corpos d'água [16] [17] [18].");
                if (preservacao != null && preservacao.getTamanhoZonaPercentual() > 0) {
                        b.append("Preservação e Meliponicultura (Zona 5 — ").append(fmt(preservacao.getTamanhoZonaM2()))
                                        .append(" m²): ")
                                        .append("Mantenha a vegetação nativa e barreiras quebra-vento. A criação de abelhas sem ferrão (meliponíneos nativos adaptados ")
                                        .append("à região) favorece a polinização de frutíferas e culturas agrícolas, devendo contar com pasto apícola e fonte de água limpa [19].");
                }
                b.append("");
                // 8 ESTRATÉGIAS ADAPTADAS AO PERFIL DA PROPRIEDADE
                b.append("8 ESTRATÉGIAS ADAPTADAS AO PERFIL DA PROPRIEDADE");
                String obj = produtor.getObjetivoTerreno();
                String solo = terreno.getTipoSolo();
                if (Produtor.CONSUMO_FAMILIAR.equals(obj)) {
                        b.append("Objetivo — Consumo Familiar: Adote o plantio escalonado em pequenos lotes quinzenais para garantir oferta contínua de alimentos frescos e evitar perdas pós-colheita [1].");
                } else if (Produtor.VENDA_REGULAR.equals(obj)) {
                        b.append("Objetivo — Venda Regular: Planeje o escalonamento semanal de colheita nas horas mais frescas do dia, higienização adequada e diversificação de cestas agroecológicas [2].");
                } else if (Produtor.VENDA_ENTRESSAFRA.equals(obj)) {
                        b.append("Objetivo — Venda na Entressafra: Priorize culturas com boa conservação pós-colheita (cura de bulbos, secagem adequada de grãos, raízes mantidas no solo como mandioca e processamento artesanal) [2].");
                }
                if (Terreno.ARENOSO.equals(solo)) {
                        b.append("Manejo de Solo Arenoso: Solos arenosos possuem baixa retenção hídrica; utilize cobertura morta (palhada) permanente e irrigação localizada de menor volume e maior frequência [4].");
                } else if (Terreno.ARGILOSO.equals(solo)) {
                        b.append("Manejo de Solo Argiloso: Evite tráfego ou pisoteio com solo encharcado para prevenir compactação e garanta boa drenagem nos canteiros [2] [4].");
                } else if (Terreno.PEDREGOSO.equals(solo)) {
                        b.append("Manejo de Solo Pedregoso: Utilize canteiros elevados enriquecidos com composto orgânico estabilizado e priorize espécies rústicas adaptadas [1] [2].");
                } else if (Terreno.HUMIFERO.equals(solo)) {
                        b.append("Manejo de Solo Humífero: Mantenha a cobertura vegetal viva ou morta para preservar a matéria orgânica e a atividade biológica do solo [2].");
                }
                b.append("");
                // 9 REFERÊNCIAS (ABNT NBR 6023:2025)
                b.append("<section class=\"referencias\"><h2>9 REFERÊNCIAS</h2>")
                                .append("[1] EMBRAPA HORTALIÇAS. Horta em pequenos espaços. 4. imp. Brasília, DF: Embrapa Hortaliças, 2017. Disponível em: embrapa.br.")
                                .append("[2] AMARO, G. B. et al. Recomendações técnicas para o cultivo de hortaliças em agricultura familiar. Brasília, DF: Embrapa Hortaliças, 2007. (Circular Técnica, 47). Disponível em: embrapa.br.")
                                .append("[3] SILVA, L. M. et al. Características agronômicas e qualidade de cultivares de alface em épocas de cultivo no oeste alagoano. Revista Caatinga, Mossoró, v. 35, n. 4, 2022. Disponível em: ufersa.edu.br.")
                                .append("[4] COELHO, E. F. et al. Sistemas e manejo de irrigação de baixo custo para agricultura familiar. 2. ed. rev. Brasília, DF: Embrapa, 2017. Disponível em: embrapa.br.")
                                .append("[5] LOPES, C. A.; REIS, A. Rotação e sucessão de culturas em hortaliças cultivadas em pequenas áreas no manejo de doenças. Brasília, DF: Embrapa Hortaliças, 2016. (Circular Técnica, 152). Disponível em: embrapa.br.")
                                .append("[6] EMBRAPA. Estratégia de recuperação: Sistemas Agroflorestais — SAFs. Brasília, DF: Portal Embrapa, Código Florestal. Disponível em: embrapa.br.")
                                .append("[7] EMBRAPA CAPRINOS E OVINOS. Sistema Agroflorestal para Pequenas Propriedades Rurais no Semiárido. Sobral: Embrapa Caprinos e Ovinos, 2015. Disponível em: embrapa.br.")
                                .append("[8] MICCOLIS, A. et al. Restauração ecológica com Sistemas Agroflorestais: como conciliar conservação com produção. Opções para Cerrado e Caatinga. Brasília, DF: Instituto Sociedade, População e Natureza – ISPN / Centro Internacional de Pesquisa Agroflorestal – ICRAF, 2016. Disponível em: embrapa.br.")
                                .append("[9] BRASIL. Ministério da Agricultura, Pecuária e Abastecimento. Portaria MAPA nº 52, de 15 de março de 2021. Estabelece o Regulamento Técnico para os Sistemas Orgânicos de Produção. Diário Oficial da União, Brasília, DF, 23 mar. 2021. Disponível em: www.gov.br.")
                                .append("[10] EMBRAPA GADO DE CORTE. Considerações sobre índices de produtividade da pecuária de corte em Mato Grosso do Sul. Campo Grande: Embrapa Gado de Corte. (Documentos, 70). Disponível em: embrapa.br.")
                                .append("[11] BRASIL. Ministério da Agricultura, Pecuária e Abastecimento. Suinocultura: uma só saúde e um só bem-estar. Brasília, DF: MAPA. Disponível em: www.gov.br.")
                                .append("[12] EMBRAPA. Manual de piscicultura familiar em viveiros escavados. 2. ed. Brasília, DF: Embrapa, 2024. Disponível em: embrapa.br.")
                                .append("[13] ITUASSÚ, D. R. et al. Cálculo de povoamento de viveiros e tanques-rede. Sinop: Embrapa Agrossilvipastoril, 2015. Disponível em: embrapa.br.")
                                .append("[14] INÁCIO, C. T.; MILLER, P. R. M. Compostagem: ciência e prática para a gestão de resíduos orgânicos / WANGEN, D. R. B.; FREITAS, I. C. V. Monitoramento químico e físico do processo de compostagem de diferentes resíduos orgânicos. São Carlos: Embrapa Instrumentação, 2005. (Circular Técnica, 292). Disponível em: embrapa.br.")
                                .append("[15] EMBRAPA TABULEIROS COSTEIROS. Compostagem de resíduos para produção de adubo orgânico na pequena propriedade. Aracaju: Embrapa Tabuleiros Costeiros, 2010. (Circular Técnica, 59). Disponível em: http://www.cpatc.embrapa.br/publicacoes_2010/ct_59.pdf.")
                                .append("[16] MAROUELLI, W. A. et al. Qualidade e segurança sanitária da água para fins de irrigação. Brasília, DF: Embrapa Hortaliças, 2014. (Circular Técnica, 134). Disponível em: embrapa.br.")
                                .append("[17] EMBRAPA CLIMA TEMPERADO. Manual de instalação do sistema de recirculação de água para produção de peixes e olerícolas. Pelotas: Embrapa Clima Temperado. Disponível em: embrapa.br.")
                                .append("[18] INSTITUTO FEDERAL FLUMINENSE. Reutilização do efluente de piscicultura para fertirrigação. Boletim do Observatório Ambiental Alberto Ribeiro Lamego, Campos dos Goytacazes. Disponível em: iff.edu.br.")
                                .append("[19] VENTURIERI, G. C. Criação de abelhas indígenas sem ferrão. Belém, PA: Embrapa Amazônia Oriental, 2004.")
                                .append("</section></main></body></html>");
                return b.toString();
        }

        private static void escreverSubzonas(StringBuilder b, ArrayList<SubZonaPlantio> subZonas, String prefixo,
                        String tipo) {
                int contador = 1;
                for (SubZonaPlantio sub : subZonas) {
                        Cultura principal = sub.getCulturaPrincipalCanteiro();
                        b.append("").append(prefixo).append(".").append(contador++).append(" ")
                                        .append(esc(tipo)).append(" de ").append(esc(principal.getNomePlanta()))
                                        .append(" — ").append(fmt(sub.getAreaDestinadaZonaPlantasCanteiroM2()))
                                        .append(" m² (")
                                        .append(fmt(sub.getSubPercentualZonaPlantasCanteiro())).append("% da zona)")
                                        .append("Cultura principal: ").append(esc(principal.getNomePlanta())).append("")
                                        .append("Quantidade planejada: ")
                                        .append(sub.getQuantidadeAtualPlantasCanteiro())
                                        .append(" pés (capacidade máxima estimada: ")
                                        .append(sub.getQuantidadeMaximaPlantasCanteiro()).append(")")
                                        .append("Espaçamento e manejo: ").append(esc(principal.getGuiaManejo()))
                                        .append("");
                        if (!principal.getAvisoPrePlantio().isBlank()) {
                                b.append("</ul><div class=\"alerta\"><strong>Alerta de pré-plantio:</strong> ")
                                                .append(esc(principal.getAvisoPrePlantio())).append("</div><ul>");
                        }

                        ArrayList<Cultura> companheiras = sub.getCulturasConsorciadasCanteiro();
                        ArrayList<Integer> qtds = sub.getQuantidadesConsorciadas();
                        if (!companheiras.isEmpty()) {
                                b.append("<li><strong>Consórcio nas entrelinhas (critério interno: teto de 50% da área):</strong><ul>");
                                for (int i = 0; i < companheiras.size(); i++) {
                                        Cultura comp = companheiras.get(i);
                                        b.append("<li><strong>").append(esc(comp.getNomePlanta())).append(" (")
                                                        .append(qtds.get(i))
                                                        .append(" pés):</strong> ").append(esc(comp.getGuiaManejo()))
                                                        .append("</li>");
                                }
                                b.append("</ul></li>");
                        }
                        b.append("</ul></article>");
                }
        }

        private static String item(String rotulo, String valor) {
                return "<div class=\"ficha-item\"><dt>" + esc(rotulo) + "</dt><dd>" + esc(valor) + "</dd></div>";
        }

        private static String fmt(double valor) {
                return String.format(PT_BR, "%,.1f", valor);
        }

        private static String esc(String texto) {
                if (texto == null)
                        return "";
                return texto.replace("&", "&amp;")
                                .replace("<", "&lt;")
                                .replace(">", "&gt;")
                                .replace("\"", "&quot;");
        }

        private static String css() {
                return "@page { size: A4; margin: 22mm 20mm 20mm 25mm; }"
                                + "body { font-family: 'Segoe UI', Arial, sans-serif; line-height: 1.55; font-size: 10.5pt; margin: 0; }"
                                + ".capa { display: flex; flex-direction: column; justify-content: space-between; align-items: center; text-align: center; height: 248mm; page-break-after: always; }"
                                + ".institucional { font-size: 13pt; font-weight: bold; letter-spacing: 0.8px; margin: 0; }"
                                + ".sub-institucional { font-size: 10pt; margin: 4px 0 0 0; }"
                                + ".capa-centro h1 { font-size: 18pt; margin: 0 0 8px 0; letter-spacing: 0.5px; }"
                                + ".subtitulo { font-size: 11pt; margin: 0 0 36px 0; }"
                                + ".autor-capa { font-size: 11pt; font-weight: bold; margin: 0; }"
                                + ".capa-rodape p { font-size: 10.5pt; font-weight: bold; margin: 2px 0; }"
                                + "section { margin-bottom: 18px; padding-bottom: 12px; }"
                                + "section:last-child { border-bottom: none; }"
                                + "h2 { font-size: 12.5pt; margin: 0 0 10px 0; text-transform: uppercase; letter-spacing: 0.3px; }"
                                + "h3 { font-size: 11pt; margin: 12px 0 6px 0; }"
                                + "ul { margin: 4px 0 10px 0; padding-left: 20px; }"
                                + "li { margin-bottom: 4px; text-align: justify; }"
                                + "p { margin: 6px 0 10px 0; text-align: justify; }"
                                + ".ficha { display: grid; grid-template-columns: 1fr 1fr; gap: 8px 16px; padding: 10px 14px; border-radius: 4px; margin: 8px 0 12px 0; }"
                                + ".ficha-item dt { font-weight: bold; font-size: 9.5pt; }"
                                + ".ficha-item dd { margin: 0; font-size: 10.5pt; }"
                                + "table { width: 100%; border-collapse: collapse; margin: 10px 0 14px 0; font-size: 10pt; }"
                                + "th, td { padding: 7px 10px; text-align: left; }"
                                + "thead th {font-weight: bold; }"
                                + ".alerta { padding: 8px 12px; margin: 8px 0; font-size: 9.8pt; }"
                                + ".nota-tecnica { border-left: 4px padding: 8px 12px; font-size: 9.8pt; }"
                                + ".referencias p { text-align: left; font-size: 9.2pt; line-height: 1.45; margin-bottom: 8px; word-break: break-word; }";
        }
}