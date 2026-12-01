package app;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

import model.Produtor;
import model.SubZonaPlantio;
import model.Terreno;
import model.animais.EspecieAnimal;
import model.animais.LoteAnimal;
import model.plantas.Cultura;
import model.zonas.*;
import persistence.GeradorCartilhaService;
import persistence.PersistenciaCSV;

/**
 * Classe principal (Main) responsável por orquestrar todo o fluxo da Etapa 1:
 * Verificação de acesso, cadastro do produtor e da terra, zoneamento educativo,
 * planejamento de cultivos consorciados (Horta e SAF), criação animal ética,
 * persistência em CSV e geração do Plano Agroecológico personalizado.
 */
public class Exec {
    // Scanner único da aplicação para leitura segura de entradas no console
    private static final Scanner entrada = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("          SISTEMA DE GESTÃO AGROECOLÓGICA E SUSTENTÁVEL (MVP)            ");
        System.out.println("=========================================================================\n");

        // -------------------  1. VERIFICAÇÃO DE ACESSO  -------------------
        // Verifica se já existe um cadastro salvo na pasta 'dados/' para decidir
        // entre carregar o painel da propriedade ou iniciar o Primeiro Acesso.
        if (PersistenciaCSV.existeCadastroSalvo()) {
            System.out.println("[SISTEMA] Propriedade já cadastrada! Carregando seus dados...\n");
            try {
                Terreno terrenoSalvo = PersistenciaCSV.carregarTerreno();
                if (terrenoSalvo != null) {
                    System.out.println("Bem-vindo(a) de volta, " + terrenoSalvo.getProdutor().getNomeCompleto() + "!");
                    System.out.println("Localidade: " + terrenoSalvo.getMunicipio() + " | Área Total: "
                            + terrenoSalvo.getTamanhoTerreno() + " m²");
                    System.out.println("\n--- DIAGNÓSTICO DA PROPRIEDADE ---");
                    System.out.println(terrenoSalvo.getInformacoesPorteTerreno());
                    System.out.println("\n--- ZONEAMENTO ATUAL ---");
                    System.out.println(terrenoSalvo.getPercentualZonas());
                }
            } catch (IOException e) {
                System.out.println("[ERRO DE LEITURA] Não foi possível carregar os dados: " + e.getMessage());
            }
            System.out.println("\n(Nota: Este sistema gerencia 1 propriedade por instalação. Para simular um novo cadastro, apague a pasta 'dados/' e execute novamente.)");
            return;
        }

        // -------------------  2. ETAPA 1.1: CADASTRO DO PRODUTOR  -------------------
        System.out.println("[ETAPA 1.1] Nenhum cadastro encontrado. Vamos iniciar o planejamento da sua terra!\n");

        System.out.println("------------------------  DADOS PESSOAIS  ------------------------");
        String nomeCompleto = lerTextoObrigatorio("Nome completo do(a) produtor(a): ");
        String documentoProprietario = lerTextoObrigatorio("Documento (CPF ou CNPJ): ");

        String objetivo = null;
        while (objetivo == null) {
            System.out.print(
                "\nQual é o principal objetivo da produção neste terreno?\n" +
                " [1] Consumo Familiar     - Foco em variedade de alimentos frescos para o sustento da família.\n" +
                " [2] Venda Regular        - Foco em produção contínua e alto giro para feiras e comércio semanal.\n" +
                " [3] Venda na Entressafra - Foco em culturas resistentes e armazenáveis para vender fora de época.\n" +
                "Escolha uma opção (1 a 3): "
            );
            int opcObjetivo = lerInteiroSeguro();
            if (opcObjetivo == 1) {
                objetivo = Produtor.CONSUMO_FAMILIAR;
            } else if (opcObjetivo == 2) {
                objetivo = Produtor.VENDA_REGULAR;
            } else if (opcObjetivo == 3) {
                objetivo = Produtor.VENDA_ENTRESSAFRA;
            } else {
                System.out.println(" [!] Opção inválida. Digite 1, 2 ou 3.");
            }
        }
        Produtor produtor = new Produtor(nomeCompleto, documentoProprietario, objetivo);
        // -------------------  3. CADASTRO DA PROPRIEDADE  -------------------
        System.out.println("\n----------------------  DADOS DA PROPRIEDADE  --------------------");
        System.out.print("Município / Localidade (opcional — pressione Enter para pular): ");
        String municipio = entrada.nextLine();

        double tamanhoTerreno = 0;
        while (tamanhoTerreno <= 0) {
            System.out.print("Área Total do terreno em m² (ex: 10000 ou 10000,5): ");
            tamanhoTerreno = lerDecimalSeguro();
            if (tamanhoTerreno <= 0) {
                System.out.println(" [!] A área do terreno deve ser maior que zero.");
            }
        }

        String climaRegiao = null;
        while (climaRegiao == null) {
            System.out.print(
                "\nQual é o clima predominante na região do terreno?\n" +
                " [1] Equatorial           - Quente e muito úmido o ano inteiro, com chuvas abundantes (ex: Norte).\n" +
                " [2] Semiárido            - Quente e seco, com chuvas escassas e irregulares (ex: Sertão Nordestino).\n" +
                " [3] Tropical             - Quente com duas estações bem definidas: verão chuvoso e inverno seco (ex: Centro-Oeste).\n" +
                " [4] Tropical de Altitude - Temperaturas mais amenas e chuvas concentradas no verão (ex: serras do Sudeste).\n" +
                " [5] Tropical Litorâneo   - Quente e úmido sob influência do oceano, com chuvas bem distribuídas (ex: Litoral).\n" +
                " [6] Subtropical          - Quatro estações definidas, com verões quentes e invernos frios (ex: Sul).\n" +
                "Escolha uma opção (1 a 6): "
            );
            int opcClima = lerInteiroSeguro();
            if (opcClima == 1) climaRegiao = Terreno.EQUATORIAL;
            else if (opcClima == 2) climaRegiao = Terreno.SEMIARIDO;
            else if (opcClima == 3) climaRegiao = Terreno.TROPICAL;
            else if (opcClima == 4) climaRegiao = Terreno.TROPICAL_ALTITUDE;
            else if (opcClima == 5) climaRegiao = Terreno.TROPICAL_LITORANEO;
            else if (opcClima == 6) climaRegiao = Terreno.SUBTROPICAL;
            else System.out.println(" [!] Opção inválida. Escolha um número de 1 a 6.");
        }

        String tipoSolo = null;
        while (tipoSolo == null) {
            System.out.print(
                "\nQual é o tipo de solo predominante no terreno?\n" +
                " [1] Arenoso   - Solto e leve, escoa a água rápido e seca com facilidade.\n" +
                " [2] Argiloso  - Pesado e compacto, retém bastante água e vira barro quando molhado.\n" +
                " [3] Pedregoso - Raso e com muitas pedras/cascalho, comum em regiões secas e serranas.\n" +
                " [4] Humífero  - Escuro, fofo e rico em matéria orgânica (terra preta muito fértil).\n" +
                "Escolha uma opção (1 a 4): "
            );
            int opcSolo = lerInteiroSeguro();
            if (opcSolo == 1) tipoSolo = Terreno.ARENOSO;
            else if (opcSolo == 2) tipoSolo = Terreno.ARGILOSO;
            else if (opcSolo == 3) tipoSolo = Terreno.PEDREGOSO;
            else if (opcSolo == 4) tipoSolo = Terreno.HUMIFERO;
            else System.out.println(" [!] Opção inválida. Escolha um número de 1 a 4.");
        }

        // Instancia o terreno e exibe a classificação automática de porte
        Terreno terreno = new Terreno(produtor, municipio, tamanhoTerreno, climaRegiao, tipoSolo);
        System.out.println("\n----------------  DIAGNÓSTICO AUTOMÁTICO DA TERRA  ---------------");
        System.out.println(terreno.getInformacoesPorteTerreno());

        // -------------------  4. ETAPA 1.2: CONHECENDO E DEFININDO AS 5 ZONAS  -------------------
        ZonaHorta horta = new ZonaHorta(terreno);
        ZonaSAF saf = new ZonaSAF(terreno);
        ZonaPiqueteAnimal piquete = new ZonaPiqueteAnimal(terreno);
        ZonaCiclagem ciclagem = new ZonaCiclagem(terreno);
        ZonaPreservacao preservacao = new ZonaPreservacao(terreno);

        ZonaAgroecologica[] todasZonas = { horta, saf, piquete, ciclagem, preservacao };
        String[] nomesOficiais = {
            "Horta Biointensiva e Medicinal",
            "Sistema Agroflorestal",
            "Piquetes e Integração Animal",
            "Ciclagem de Nutrientes",
            "Preservação e Biodiversidade"
        };

        // Bloco 1: Explicação educativa de cada zona (Consciência Agroecológica)
        System.out.println("\n=========================================================================");
        System.out.println("              ENTENDA AS 5 ZONAS AGROECOLÓGICAS DO SEU TERRENO           ");
        System.out.println("=========================================================================");
        for (int i = 0; i < todasZonas.length; i++) {
            System.out.println("\n" + (i + 1) + ". " + todasZonas[i].getTituloZona().toUpperCase());
            System.out.println(todasZonas[i].getDescricaoZona());
        }

        // Bloco 2: Sugestão e Ajuste Interativo com Redistribuição Automática
        boolean divisaoConfirmada = false;
        while (!divisaoConfirmada) {
            System.out.println("\n=========================================================================");
            System.out.println("              SUGESTÃO DE REPARTIÇÃO DAS 5 ZONAS AGROECOLÓGICAS          ");
            System.out.println("=========================================================================");
            System.out.println(terreno.getPercentualZonas() + "\n");

            System.out.print(
                "[1] Usar esta sugestão\n" +
                "[2] Desabilitar uma zona (o sistema recalcula automaticamente as demais)\n" +
                "[3] Personalizar percentuais manualmente\n" +
                "Escolha uma opção (1 a 3): "
            );
            int opcDivisaoZonas = lerInteiroSeguro();

            if (opcDivisaoZonas == 1) {
                if (terreno.percentualTotalAceito() == 100.0) {
                    divisaoConfirmada = true;
                } else {
                    System.out.println(" [!] A soma atual está em " + terreno.percentualTotalAceito()
                            + "%. Ajuste para fechar exatamente 100%.");
                }

            } else if (opcDivisaoZonas == 2) {
                System.out.print("Digite o número da zona que deseja desabilitar (1 a 5): ");
                int numZona = lerInteiroSeguro();

                if (numZona >= 1 && numZona <= 5) {
                    try {
                        terreno.editarZona(nomesOficiais[numZona - 1]); // Zera a zona escolhida (exige ao menos 1 ativa)
                        terreno.redistribuirZonas(); // Recalcula proporcionalmente para fechar 100%
                        System.out.println("\n -> Zona desabilitada! O sistema recalculou proporcionalmente a nova divisão:");
                    } catch (IllegalStateException e) {
                        System.out.println("\n [BLOQUEADO] " + e.getMessage());
                    }
                } else {
                    System.out.println(" [!] Número de zona inválido. Digite de 1 a 5.");
                }

            } else if (opcDivisaoZonas == 3) {
                boolean acaoFuncionou = false;
                while (!acaoFuncionou) {
                    System.out.println("\nInforme o novo percentual para cada zona (a soma deve fechar exatamente 100%):");
                    double[] novos = new double[5];
                    double soma = 0;

                    for (int i = 0; i < 5; i++) {
                        System.out.print(" -> " + nomesOficiais[i] + " (%): ");
                        double valorDigitado = lerDecimalSeguro();

                        if (valorDigitado < 0 || valorDigitado > 100) {
                            System.out.println(" [!] Erro: O percentual deve estar entre 0 e 100.");
                            i--; // Repete a pergunta da mesma zona
                            continue;
                        }

                        novos[i] = valorDigitado;
                        soma = Math.round((soma + valorDigitado) * 10.0) / 10.0;
                        System.out.println("    Você já ocupou " + soma + "% da área total do terreno.");
                    }

                    if (soma == 100.0) {
                        terreno.adicionandoPercentualZonas(novos[0], novos[1], novos[2], novos[3], novos[4]);
                        System.out.println("\n -> Percentuais personalizados aplicados com sucesso!");
                        acaoFuncionou = true;
                        divisaoConfirmada = true;
                    } else {
                        System.out.println("\n [!] A soma deu " + soma
                                + "%. A divisão precisa fechar exatamente em 100%. Tente novamente.\n");
                    }
                }
            } else {
                System.out.println(" [!] Opção inválida. Digite 1, 2 ou 3.");
            }
        }

        // Sincroniza o percentual e a área (m²) final dentro de cada objeto Zona
        // e atualiza a pré-seleção de animais caso a área de piquetes tenha mudado
        for (int i = 0; i < todasZonas.length; i++) {
            todasZonas[i].sincronizarComTerreno(i);
        }
        piquete.filtrarPreSelecao();

        // -------------------  5. ETAPA 1.4 (PARTE A): HORTA BIOINTENSIVA  -------------------
        if (horta.getTamanhoZonaPercentual() > 0 && horta.getTamanhoZonaM2() > 0) {
            System.out.println("\n=========================================================================");
            System.out.printf("     ETAPA 1.4: PLANEJAMENTO DA HORTA BIOINTENSIVA (%.1f%% | %.2f m²)    \n",
                    horta.getTamanhoZonaPercentual(), horta.getTamanhoZonaM2());
            System.out.println("=========================================================================");

            ArrayList<Cultura> listaCulturasPermitidasNaHorta = horta.filtrarPreSelecao();
            if (listaCulturasPermitidasNaHorta.isEmpty()) {
                System.out.println("Nenhuma hortaliça compatível com o clima e o espaço desta horta.");
            } else {
                // PARTE A: ESCOLHA DAS CULTURAS PARA A PROPRIEDADE
                System.out.println("\n[Passo 1/4] Selecione quais culturas você deseja cultivar na sua horta:");
                for (int indiceCultura = 0; indiceCultura < listaCulturasPermitidasNaHorta.size(); indiceCultura++) {
                    Cultura culturaCandidata = listaCulturasPermitidasNaHorta.get(indiceCultura);
                    String nomeCulturaAtual = culturaCandidata.getNomePlanta();

                    while (true) {
                        System.out.printf(" • Deseja cultivar %s (Mín: %.2f m²)? [1 - Sim | 0 - Não]: ",
                                nomeCulturaAtual, culturaCandidata.getAreaMinimaExigidaPorPlantaM2());
                        int opc = lerInteiroSeguro();

                        if (opc == 1) {
                            horta.filtragemPorUsuario(indiceCultura);
                            System.out.println("   -> " + nomeCulturaAtual + " adicionada à sua seleção!");
                            if (!culturaCandidata.getAvisoPrePlantio().isBlank()) {
                                System.out.println("   [AVISO TÉCNICO]: " + culturaCandidata.getAvisoPrePlantio());
                            }
                            System.out.println();
                            break;
                        } else if (opc == 0) {
                            System.out.println();
                            break;
                        } else {
                            System.out.println("   [!] Opção inválida. Digite apenas 1 para Sim ou 0 para Não.");
                        }
                    }
                }

                // PARTE B: DIVISÃO DE PERCENTUAL DOS CANTEIROS E QUANTIDADE DE PLANTAS
                ArrayList<Cultura> listaCulturasSelecionadasHorta = horta.getCulturasSelecionadaEmHorta();
                if (listaCulturasSelecionadasHorta.isEmpty()) {
                    System.out.println("Nenhuma cultura selecionada para a horta.");
                } else {
                    System.out.println("[Passo 2/4] Divisão da área da Horta em Canteiros (soma deve fechar até 100%):");
                    for (int indiceSelecionada = 0; indiceSelecionada < listaCulturasSelecionadasHorta.size(); indiceSelecionada++) {
                        double percentualDisponivelNaHorta = Math.round((100.0 - horta.getPercentualTotalAlocadoHorta()) * 10.0) / 10.0;
                        if (percentualDisponivelNaHorta <= 0.0) {
                            System.out.println(" -> 100% da área da horta já foi distribuída!");
                            break;
                        }

                        Cultura culturaPrincipal = listaCulturasSelecionadasHorta.get(indiceSelecionada);
                        boolean canteiroAlocadoComSucesso = false;

                        while (!canteiroAlocadoComSucesso) {
                            System.out.printf(
                                    "\n Área livre na Horta: %.1f%% | Espaço mínimo para %s: %.2f m²\n" +
                                    " Qual percentual (%%) da Horta deseja destinar para %s (digite 0 para pular)? ",
                                    percentualDisponivelNaHorta, culturaPrincipal.getNomePlanta(),
                                    culturaPrincipal.getAreaMinimaExigidaPorPlantaM2(), culturaPrincipal.getNomePlanta());
                            double percentualInformado = lerDecimalSeguro();

                            if (percentualInformado == 0) {
                                break;
                            }

                            int totalCanteirosAntes = horta.getSubZonasHorta().size();
                            horta.adicionarSubZonaEmHorta(indiceSelecionada, percentualInformado);

                            if (horta.getSubZonasHorta().size() > totalCanteirosAntes) {
                                canteiroAlocadoComSucesso = true;
                                SubZonaPlantio canteiroRecemCriado = horta.getSubZonasHorta().get(horta.getSubZonasHorta().size() - 1);
                                System.out.printf(" -> Canteiro criado! Área: %.2f m² (Suporta de %d a %d plantas).\n",
                                        canteiroRecemCriado.getAreaDestinadaZonaPlantasCanteiroM2(),
                                        canteiroRecemCriado.getQuantidadeMinimaPlantasCanteiro(),
                                        canteiroRecemCriado.getQuantidadeMaximaPlantasCanteiro());
                                System.out.printf(
                                        "    Quantas mudas/pés de %s deseja plantar neste canteiro? (Mín: %d | Máx: %d): ",
                                        culturaPrincipal.getNomePlanta(),
                                        canteiroRecemCriado.getQuantidadeMinimaPlantasCanteiro(),
                                        canteiroRecemCriado.getQuantidadeMaximaPlantasCanteiro());
                                int quantidadeMudasEscolhida = lerInteiroSeguro();
                                canteiroRecemCriado.setQuantidadeAtualPlantasCanteiro(quantidadeMudasEscolhida);
                                System.out.println("    -> Quantidade registrada: "
                                        + canteiroRecemCriado.getQuantidadeAtualPlantasCanteiro() + " plantas.\n");
                            } else {
                                System.out.println(
                                        " [!] Percentual inválido: ultrapassa os 100% disponíveis ou a área resultante é menor que o mínimo exigido pela cultura. Tente novamente.");
                            }
                        }
                    }

                    // PARTE C: GARANTIR QUE FECHOU OS 100% DA HORTA
                    while (!horta.isZonaTotalmentePreenchida() && !horta.getSubZonasHorta().isEmpty()) {
                        double percentualFaltanteHorta = Math.round((100.0 - horta.getPercentualTotalAlocadoHorta()) * 10.0) / 10.0;
                        System.out.printf("\n[Passo 3/4] Ainda resta %.1f%% de área livre na horta. Escolha um canteiro para ajustar:\n", percentualFaltanteHorta);

                        ArrayList<SubZonaPlantio> listaCanteirosHorta = horta.getSubZonasHorta();
                        for (int indiceCanteiro = 0; indiceCanteiro < listaCanteirosHorta.size(); indiceCanteiro++) {
                            System.out.printf(" [%d] %s (Atual: %.1f%%)\n",
                                    indiceCanteiro,
                                    listaCanteirosHorta.get(indiceCanteiro).getCulturaPrincipalCanteiro().getNomePlanta(),
                                    listaCanteirosHorta.get(indiceCanteiro).getSubPercentualZonaPlantasCanteiro());
                        }

                        System.out.print("Digite o índice do canteiro que deseja editar: ");
                        int indiceCanteiroParaEditar = lerInteiroSeguro();

                        if (indiceCanteiroParaEditar < 0 || indiceCanteiroParaEditar >= listaCanteirosHorta.size()) {
                            System.out.println(" [!] Índice de canteiro inválido. Tente novamente.");
                            continue;
                        }

                        System.out.print("Digite o NOVO percentual total para esse canteiro: ");
                        double novoPercentualCanteiro = lerDecimalSeguro();
                        horta.editarSubZonaHorta(indiceCanteiroParaEditar, novoPercentualCanteiro);
                    }

                    // PARTE D: CONSÓRCIO NAS ENTRELINHAS DA HORTA
                    System.out.println("\n[Passo 4/4] Consórcio de Plantas Companheiras nas Entrelinhas da Horta:");
                    ArrayList<SubZonaPlantio> listaCanteirosCriadosHorta = horta.getSubZonasHorta();

                    for (int indiceCanteiro = 0; indiceCanteiro < listaCanteirosCriadosHorta.size(); indiceCanteiro++) {
                        SubZonaPlantio canteiroAtual = listaCanteirosCriadosHorta.get(indiceCanteiro);
                        Cultura culturaPrincipal = canteiroAtual.getCulturaPrincipalCanteiro();

                        if (canteiroAtual.getOpcoesCompanheiras(listaCulturasPermitidasNaHorta).isEmpty()) {
                            System.out.println("\n • Canteiro de " + culturaPrincipal.getNomePlanta()
                                    + ": Nenhuma companheira compatível ou espaço livre nas entrelinhas.");
                            continue;
                        }

                        System.out.println("\n • Canteiro de " + culturaPrincipal.getNomePlanta() + ":");
                        System.out.print("   Deseja plantar espécies companheiras nas entrelinhas? [1 - Sim | 0 - Não]: ");
                        int desejaConsorciarHorta = lerInteiroSeguro();

                        if (desejaConsorciarHorta == 1) {
                            while (!canteiroAtual.getOpcoesCompanheiras(listaCulturasPermitidasNaHorta).isEmpty()) {
                                ArrayList<Cultura> listaCompanheirasCompativeis = canteiroAtual.getOpcoesCompanheiras(listaCulturasPermitidasNaHorta);
                                System.out.println("   Companheiras compatíveis (sem alelopatia e com espaço disponível):");
                                for (int indiceAmiga = 0; indiceAmiga < listaCompanheirasCompativeis.size(); indiceAmiga++) {
                                    System.out.println("    [" + indiceAmiga + "] " + listaCompanheirasCompativeis.get(indiceAmiga).getNomePlanta());
                                }
                                System.out.println("    [-1] Encerrar consórcio neste canteiro");
                                System.out.print("   Escolha o número da companheira: ");
                                int indiceCompanheiraEscolhida = lerInteiroSeguro();
                                if (indiceCompanheiraEscolhida == -1) {
                                    break;
                                }
                                if (indiceCompanheiraEscolhida >= 0 && indiceCompanheiraEscolhida < listaCompanheirasCompativeis.size()) {
                                    String nomeCompanheiraAdicionada = listaCompanheirasCompativeis.get(indiceCompanheiraEscolhida).getNomePlanta();
                                    canteiroAtual.adicionarConsorciadaCanteiro(indiceCompanheiraEscolhida, listaCulturasPermitidasNaHorta);
                                    System.out.println("   -> " + nomeCompanheiraAdicionada + " adicionada ao consórcio!");
                                } else {
                                    System.out.println("   [!] Índice inválido.");
                                }
                            }
                        }
                    }
                }
            }
        }
                // -------------------  6. ETAPA 1.4 (PARTE B): SISTEMA AGROFLORESTAL (SAF)  -------------------
        if (saf.getTamanhoZonaPercentual() > 0 && saf.getTamanhoZonaM2() > 0) {
            System.out.println("\n=========================================================================");
            System.out.printf("   ETAPA 1.4: PLANEJAMENTO DO SISTEMA AGROFLORESTAL - SAF (%.1f%% | %.2f m²) \n",
                    saf.getTamanhoZonaPercentual(), saf.getTamanhoZonaM2());
            System.out.println("=========================================================================");

            ArrayList<Cultura> listaEspeciesPermitidasNoSAF = saf.filtrarPreSelecao();
            if (listaEspeciesPermitidasNoSAF.isEmpty()) {
                System.out.println("Nenhuma espécie agroflorestal compatível com o clima, solo e área deste terreno.");
            } else {
                // PARTE A: ESCOLHA DAS ESPÉCIES DO SAF
                System.out.println("\n[Passo 1/4] Selecione quais espécies deseja implantar no SAF (filtradas por clima, solo e área):");
                for (int indiceEspecie = 0; indiceEspecie < listaEspeciesPermitidasNoSAF.size(); indiceEspecie++) {
                    Cultura especieCandidata = listaEspeciesPermitidasNoSAF.get(indiceEspecie);
                    String nomeEspecieAtual = especieCandidata.getNomePlanta();

                    while (true) {
                        System.out.printf(" • Deseja cultivar %s (Mín: %.2f m²)? [1 - Sim | 0 - Não]: ",
                                nomeEspecieAtual, especieCandidata.getAreaMinimaExigidaPorPlantaM2());
                        int respostaSAF = lerInteiroSeguro();

                        if (respostaSAF == 1) {
                            saf.filtragemPorUsuario(indiceEspecie);
                            System.out.println("   -> " + nomeEspecieAtual + " adicionada à lista do SAF!");
                            if (!especieCandidata.getAvisoPrePlantio().isBlank()) {
                                System.out.println("   [AVISO TÉCNICO]: " + especieCandidata.getAvisoPrePlantio());
                            }
                            System.out.println();
                            break;
                        } else if (respostaSAF == 0) {
                            System.out.println();
                            break;
                        } else {
                            System.out.println("   [!] Opção inválida. Digite apenas 1 para Sim ou 0 para Não.");
                        }
                    }
                }

                // PARTE B: DIVISÃO DE PERCENTUAL DOS TALHÕES E QUANTIDADE DE PLANTAS
                ArrayList<Cultura> listaEspeciesSelecionadasSAF = saf.getCulturasSelecionadaEmSAF();
                if (listaEspeciesSelecionadasSAF.isEmpty()) {
                    System.out.println("Nenhuma espécie selecionada para o SAF.");
                } else {
                    System.out.println("[Passo 2/4] Divisão da área do SAF em Talhões Agroflorestais (soma até 100%):");
                    for (int indiceSelecionada = 0; indiceSelecionada < listaEspeciesSelecionadasSAF.size(); indiceSelecionada++) {
                        double percentualDisponivelNoSAF = Math.round((100.0 - saf.getPercentualTotalAlocadoSAF()) * 10.0) / 10.0;
                        if (percentualDisponivelNoSAF <= 0.0) {
                            System.out.println(" -> 100% da área do SAF já foi distribuída!");
                            break;
                        }

                        Cultura especiePrincipal = listaEspeciesSelecionadasSAF.get(indiceSelecionada);
                        boolean talhaoAlocadoComSucesso = false;

                        while (!talhaoAlocadoComSucesso) {
                            System.out.printf(
                                    "\n Área livre no SAF: %.1f%% | Espaço mínimo para %s: %.2f m²\n" +
                                    " Qual percentual (%%) do SAF deseja destinar para %s (digite 0 para pular)? ",
                                    percentualDisponivelNoSAF, especiePrincipal.getNomePlanta(),
                                    especiePrincipal.getAreaMinimaExigidaPorPlantaM2(), especiePrincipal.getNomePlanta());
                            double percentualInformado = lerDecimalSeguro();

                            if (percentualInformado == 0) {
                                break;
                            }

                            int totalTalhoesAntes = saf.getSubZonasSAF().size();
                            saf.adicionarSubZonaEmSAF(indiceSelecionada, percentualInformado);

                            if (saf.getSubZonasSAF().size() > totalTalhoesAntes) {
                                talhaoAlocadoComSucesso = true;
                                SubZonaPlantio talhaoRecemCriado = saf.getSubZonasSAF().get(saf.getSubZonasSAF().size() - 1);
                                System.out.printf(" -> Talhão criado! Área: %.2f m² (Suporta de %d a %d plantas).\n",
                                        talhaoRecemCriado.getAreaDestinadaZonaPlantasCanteiroM2(),
                                        talhaoRecemCriado.getQuantidadeMinimaPlantasCanteiro(),
                                        talhaoRecemCriado.getQuantidadeMaximaPlantasCanteiro());

                                System.out.printf(
                                        "    Quantas mudas/pés de %s deseja plantar neste talhão? (Mín: %d | Máx: %d): ",
                                        especiePrincipal.getNomePlanta(),
                                        talhaoRecemCriado.getQuantidadeMinimaPlantasCanteiro(),
                                        talhaoRecemCriado.getQuantidadeMaximaPlantasCanteiro());
                                int quantidadePlantasEscolhidaSAF = lerInteiroSeguro();
                                talhaoRecemCriado.setQuantidadeAtualPlantasCanteiro(quantidadePlantasEscolhidaSAF);
                                System.out.println("    -> Quantidade registrada: "
                                        + talhaoRecemCriado.getQuantidadeAtualPlantasCanteiro() + " plantas.\n");
                            } else {
                                System.out.println(
                                        " [!] Percentual inválido: ultrapassa os 100% disponíveis ou a área resultante é menor que o exigido pela espécie. Tente novamente.");
                            }
                        }
                    }

                    // PARTE C: GARANTIR QUE FECHOU OS 100% DO SAF
                    while (!saf.isZonaTotalmentePreenchida() && !saf.getSubZonasSAF().isEmpty()) {
                        double percentualFaltanteSAF = Math.round((100.0 - saf.getPercentualTotalAlocadoSAF()) * 10.0) / 10.0;
                        System.out.printf("\n[Passo 3/4] Ainda resta %.1f%% de área livre no SAF. Escolha um talhão para ajustar:\n",
                                percentualFaltanteSAF);

                        ArrayList<SubZonaPlantio> listaTalhoesSAF = saf.getSubZonasSAF();
                        for (int indiceTalhao = 0; indiceTalhao < listaTalhoesSAF.size(); indiceTalhao++) {
                            System.out.printf(" [%d] %s (Atual: %.1f%%)\n",
                                    indiceTalhao,
                                    listaTalhoesSAF.get(indiceTalhao).getCulturaPrincipalCanteiro().getNomePlanta(),
                                    listaTalhoesSAF.get(indiceTalhao).getSubPercentualZonaPlantasCanteiro());
                        }

                        System.out.print("Digite o índice do talhão que deseja editar: ");
                        int indiceTalhaoParaEditar = lerInteiroSeguro();

                        if (indiceTalhaoParaEditar < 0 || indiceTalhaoParaEditar >= listaTalhoesSAF.size()) {
                            System.out.println(" [!] Índice de talhão inválido. Tente novamente.");
                            continue;
                        }

                        System.out.print("Digite o NOVO percentual total para esse talhão: ");
                        double novoPercentualTalhao = lerDecimalSeguro();
                        saf.editarSubZonaSAF(indiceTalhaoParaEditar, novoPercentualTalhao);
                    }

                    // PARTE D: CONSÓRCIO NAS ENTRELINHAS DO SAF
                    System.out.println("\n[Passo 4/4] Consórcio Multiestrato nas Entrelinhas do SAF:");
                    ArrayList<SubZonaPlantio> listaTalhoesCriadosSAF = saf.getSubZonasSAF();

                    for (int indiceTalhao = 0; indiceTalhao < listaTalhoesCriadosSAF.size(); indiceTalhao++) {
                        SubZonaPlantio talhaoAtual = listaTalhoesCriadosSAF.get(indiceTalhao);
                        Cultura especiePrincipal = talhaoAtual.getCulturaPrincipalCanteiro();

                        if (talhaoAtual.getOpcoesCompanheiras(listaEspeciesPermitidasNoSAF).isEmpty()) {
                            System.out.println("\n • Talhão de " + especiePrincipal.getNomePlanta() + ": Nenhuma espécie companheira compatível ou espaço livre nas entrelinhas.");
                            continue;
                        }

                        System.out.println("\n • Talhão de " + especiePrincipal.getNomePlanta() + ":");
                        System.out.print("   Deseja plantar espécies companheiras nas entrelinhas? [1 - Sim | 0 - Não]: ");
                        int desejaConsorciarSAF = lerInteiroSeguro();

                        if (desejaConsorciarSAF == 1) {
                            while (!talhaoAtual.getOpcoesCompanheiras(listaEspeciesPermitidasNoSAF).isEmpty()) {
                                ArrayList<Cultura> listaCompanheirasCompativeisSAF = talhaoAtual.getOpcoesCompanheiras(listaEspeciesPermitidasNoSAF);
                                System.out.println("   Espécies companheiras compatíveis (sem alelopatia e com espaço disponível):");
                                for (int indiceAmiga = 0; indiceAmiga < listaCompanheirasCompativeisSAF.size(); indiceAmiga++) {
                                    System.out.println("    [" + indiceAmiga + "] " + listaCompanheirasCompativeisSAF.get(indiceAmiga).getNomePlanta());
                                }

                                System.out.println("    [-1] Encerrar consórcio neste talhão");
                                System.out.print("   Escolha o número da espécie companheira: ");

                                int indiceCompanheiraEscolhidaSAF = lerInteiroSeguro();
                                if (indiceCompanheiraEscolhidaSAF == -1) {
                                    break;
                                }
                                if (indiceCompanheiraEscolhidaSAF >= 0 && indiceCompanheiraEscolhidaSAF < listaCompanheirasCompativeisSAF.size()) {
                                    String nomeCompanheiraAdicionadaSAF = listaCompanheirasCompativeisSAF.get(indiceCompanheiraEscolhidaSAF).getNomePlanta();
                                    talhaoAtual.adicionarConsorciadaCanteiro(indiceCompanheiraEscolhidaSAF,
                                    listaEspeciesPermitidasNoSAF);
                                    System.out.println("   -> " + nomeCompanheiraAdicionadaSAF + " adicionada ao consórcio!");
                                } else {
                                    System.out.println("   [!] Índice inválido.");
                                }
                            } // 1. Fecha o while das companheiras
                        } // 2. Fecha o if (desejaConsorciarSAF == 1)
                    } // 3. Fecha o for dos talhões
                } // 4. Fecha o else das espécies selecionadas
            } // 5. Fecha o else das espécies permitidas
        } // 6. Fecha o if (saf.getTamanhoZonaPercentual() > 0 && saf.getTamanhoZonaM2() > 0)


        // -------------------  7. ETAPA 1.3: PIQUETES E INTEGRAÇÃO ANIMAL  -------------------
        if (piquete.getTamanhoZonaPercentual() > 0 && piquete.getTamanhoZonaM2() > 0) {
            System.out.println("\n=========================================================================");
            System.out.printf("   ETAPA 1.3: PLANEJAMENTO DE CRIAÇÃO ANIMAL E PISCICULTURA (%.1f%% | %.2f m²) \n", piquete.getTamanhoZonaPercentual(), piquete.getTamanhoZonaM2());
            System.out.println("=========================================================================");

                ArrayList<EspecieAnimal> catalogoAnimais = piquete.getEspecieAnimaisSubZona();
                System.out.println("\nEspécies avaliadas para o tamanho da sua Zona Animal:");
                for (int i = 0; i < catalogoAnimais.size(); i++) {
                    EspecieAnimal esp = catalogoAnimais.get(i);
                    boolean liberada = piquete.getEspeciesPermitidas().contains(esp);
                    System.out.printf(" [%d] %s — %s (Área mín.: %.1f m² | Densidade: %.2f m²/animal)\n",
                            i, esp.getNomeEspecie(),
                            (liberada ? "DISPONÍVEL" : "BLOQUEADA POR ESPAÇO"),
                            esp.getAreaMinimaM2(), esp.getM2PorAnimal());
                }

                while (piquete.getPercentualTotalAlocado() < 100.0) {
                    double percentualLivreAnimal = Math.round((100.0 - piquete.getPercentualTotalAlocado()) * 10.0) / 10.0;
                    System.out.printf("\nÁrea livre na Zona Animal: %.1f%%\n", percentualLivreAnimal);
                    System.out.print("Digite o índice da espécie (0 a 5) para alocar espaço (ou -1 para concluir): ");
                    int indiceEspecie = lerInteiroSeguro();

                    if (indiceEspecie == -1) {
                        break;
                    }
                    if (indiceEspecie < 0 || indiceEspecie >= catalogoAnimais.size()) {
                        System.out.println(" [!] Índice inválido. Digite de 0 a 5 ou -1 para encerrar.");
                        continue;
                    }

                    System.out.print("Qual percentual (%) da Zona Animal deseja destinar para "
                            + catalogoAnimais.get(indiceEspecie).getNomeEspecie() + "? ");
                    double subPercentual = lerDecimalSeguro();

                    try {
                        String resultado = piquete.definirSubPercentualEspecie(indiceEspecie, subPercentual);
                        System.out.println(" -> " + resultado);

                        if (subPercentual > 0) {
                            LoteAnimal loteAtual = piquete.getTamanhoSubLotesFinais().get(indiceEspecie);
                            System.out.printf("    Quantos animais iniciais deseja cadastrar? (0 a %d): ",
                                    loteAtual.getCapacidadeMaxima());
                            int qtdAnimais = lerInteiroSeguro();
                            loteAtual.alterarQuantidade(qtdAnimais);
                            System.out.println("    -> Lotação inicial registrada: " + loteAtual.getQuantidadeAtual() + " animais.");
                        }
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println(" -> [ALERTA DE BEM-ESTAR ANIMAL] " + e.getMessage());
                    }
                }
            }

            // -------------------  8. ETAPA 1.5: CONCLUSÃO, CSV E DOWNLOAD DO PLANO  -------------------
            System.out.println("\n=========================================================================");
            System.out.println("        CONCLUINDO PLANEJAMENTO E GERANDO SEU PLANO AGROECOLÓGICO        ");
            System.out.println("=========================================================================");

            try {
                // 1. Salva os dados estruturados nos arquivos CSV internos
                PersistenciaCSV.salvarPlanejamentoCompleto(terreno, horta, saf, piquete);
                System.out.println(" [OK] Dados da propriedade salvos com segurança na pasta 'dados/'.");

                // 2. Gera o documento técnico personalizado (.md) para o produtor
                String caminhoPlano = GeradorCartilhaService.gerarCartilhaPersonalizada(
                    terreno, horta, saf, piquete, ciclagem, preservacao
                );
                File arquivoPlano = new File(caminhoPlano);
                System.out.println(" [OK] Plano Agroecológico gerado em: " + arquivoPlano.getAbsolutePath());

                // 3. Abre automaticamente o documento gerado no computador do usuário
                if (Desktop.isDesktopSupported() && arquivoPlano.exists()) {
                    System.out.println(" [OK] Abrindo seu Plano Agroecológico na tela...");
                    Desktop.getDesktop().open(arquivoPlano);
                }

                System.out.println("\n=== PLANEJAMENTO CONCLUÍDO COM SUCESSO! ===");
            } catch (IOException e) {
                System.out.println(" [ERRO AO GRAVAR ARQUIVOS] " + e.getMessage());
            }
        }

    // -------------------  MÉTODOS AUXILIARES DE LEITURA SEGURA  -------------------
    /** Lê um texto obrigatório e impede que o usuário avance deixando o campo vazio. */
    private static String lerTextoObrigatorio(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = entrada.nextLine();
            if (texto != null && !texto.isBlank()) {
                return texto.trim();
            }
            System.out.println(" [!] Este campo é obrigatório. Por favor, preencha.");
        }
    }

    /** Lê um número inteiro de forma segura, evitando erro caso o usuário digite letras. */
    private static int lerInteiroSeguro() {
        while (true) {
            String linha = entrada.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.print(" [!] Entrada inválida. Digite apenas um número inteiro: ");
            }
        }
    }

    /** Lê um número decimal aceitando tanto vírgula (1000,5) quanto ponto (1000.5). */
    private static double lerDecimalSeguro() {
        while (true) {
            String linha = entrada.nextLine().trim().replace(",", ".");
            try {
                return Double.parseDouble(linha);
            } catch (NumberFormatException e) {
                System.out.print(" [!] Número inválido. Digite novamente (ex: 1000.5 ou 1000,5): ");
            }
        }
    }
}