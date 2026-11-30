package app;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

import model.Produtor;
import model.SubZonaPlantio;
import model.Terreno;
import model.plantas.Cultura;
import model.zonas.*;
import persistence.GeradorCartilhaService;
import persistence.PersistenciaCSV;

/**
 * Classe principal (Main) responsável por orquestrar e validar o fluxo completo
 * da Etapa 1 (Primeiro Acesso, Planejamento Agroecológico, Persistência CSV e
 * Geração da Cartilha Técnica).
 */
public class Exec {
    public static void main(String[] args) {
        System.out.println("       SISTEMA DE GESTÃO AGROECOLÓGICA E SUSTENTÁVEL (MVP)       ");

        // 1. VERIFICAÇÃO DE ACESSO (1º Acesso vs. Retorno do Produtor)
        if (PersistenciaCSV.existeCadastroSalvo()) {
            // System.out.println("[SISTEMA] Cadastro existente detectado na pasta
            // 'dados/'!");
            try {
                Terreno terrenoSalvo = PersistenciaCSV.carregarTerreno();
                if (terrenoSalvo != null) {
                    System.out.println("Bem-vindo(a) de volta, " + terrenoSalvo.getProdutor().getNomeCompleto() + "!");
                    System.out.println("Propriedade em: " + terrenoSalvo.getMunicipio() + " ("
                            + terrenoSalvo.getTamanhoTerreno() + " m²)");
                    System.out.println("\n--- DIAGNÓSTICO CARREGADO ---");
                    System.out.println(terrenoSalvo.getInformacoesPorteTerreno());
                    System.out.println("\n--- ZONEAMENTO CARREGADO ---");
                    System.out.println(terrenoSalvo.getPercentualZonas());
                }
            } catch (IOException e) {
                System.out.println("Erro ao ler os arquivos salvos: " + e.getMessage());
            }
            System.out.println(
                    "\n(Dica: Para simular um novo Primeiro Acesso, apague a pasta 'dados' e rode novamente.)");
            return;
        }

        // 2. ETAPA 1.1: CADASTRO DO PRODUTOR E DIAGNÓSTICO DA PROPRIEDADE
        System.out.println("[ETAPA 1.1] Nenhum cadastro encontrado. Iniciando Primeiro Acesso...\n");
        Scanner entrada = new Scanner(System.in);

        System.out.println("              Dados Pessoais              ");
        System.out.print("Nome Produtor(a): ");
        String nomeCompleto = entrada.nextLine();

        System.out.print("Documento: ");
        String documentoProprietario = entrada.nextLine();

        System.out.print(
                "\nQual é o principal objetivo da produção neste terreno?\n" +
                        "[1] Consumo Familiar     - Foco em variedade de alimentos frescos para o sustento da família.\n"
                        +
                        "[2] Venda Regular        - Foco em produção contínua e alto giro para feiras e comércio semanal.\n"
                        +
                        "[3] Venda na Entressafra - Foco em culturas resistentes e armazenáveis para vender fora de época.\n"
                        +
                        "Escolha uma opção: ");
        double opcObjetivo = entrada.nextDouble();
        entrada.nextLine();

        String objetivo = null;
        if (opcObjetivo == 1) {
            objetivo = Produtor.CONSUMO_FAMILIAR;
        } else if (opcObjetivo == 2) {
            objetivo = Produtor.VENDA_REGULAR;
        } else if (opcObjetivo == 3) {
            objetivo = Produtor.VENDA_ENTRESSAFRA;
        }
        Produtor produtor = new Produtor(nomeCompleto, documentoProprietario, objetivo);

        System.out.println("\n              Dados Propriedade              ");
        System.out.print("Localidade: ");
        String municipio = entrada.nextLine();

        System.out.print("Área Total (m²): ");
        double tamanhoTerreno = entrada.nextDouble();

        System.out.print(
                "\nQual é o clima predominante na região do terreno?\n" +
                        "[1] Equatorial           - Quente e muito úmido o ano inteiro, com chuvas abundantes (ex: Norte).\n"
                        +
                        "[2] Semiárido            - Quente e seco, com chuvas escassas e irregulares (ex: Sertão Nordestino).\n"
                        +
                        "[3] Tropical             - Quente com duas estações bem definidas: verão chuvoso e inverno seco (ex: Centro-Oeste).\n"
                        +
                        "[4] Tropical de Altitude - Temperaturas mais amenas e chuvas concentradas no verão (ex: serras do Sudeste).\n"
                        +
                        "[5] Tropical Atlântico   - Quente e úmido sob influência do oceano, com chuvas bem distribuídas (ex: Litoral).\n"
                        +
                        "[6] Subtropical          - Quatro estações definidas, com verões quentes e invernos frios (ex: Sul).\n"
                        +
                        "Escolha uma opção: ");
        int opcClima = entrada.nextInt();
        entrada.nextLine();

        String climaRegiao = null;
        if (opcClima == 1) {
            climaRegiao = Terreno.EQUATORIAL;
        } else if (opcClima == 2) {
            climaRegiao = Terreno.SEMIARIDO;
        } else if (opcClima == 3) {
            climaRegiao = Terreno.TROPICAL;
        } else if (opcClima == 4) {
            climaRegiao = Terreno.TROPICAL_ALTITUDE;
        } else if (opcClima == 5) {
            climaRegiao = Terreno.TROPICAL_ATLANTICO;
        } else if (opcClima == 6) {
            climaRegiao = Terreno.SUBTROPICAL;
        }

        System.out.print(
                "\nQual é o tipo de solo predominante no terreno?\n" +
                        "[1] Arenoso   - Solto e leve, escoa a água rápido e seca com facilidade.\n" +
                        "[2] Argiloso  - Pesado e compacto, retém bastante água e vira barro quando molhado.\n" +
                        "[3] Pedregoso - Raso e com muitas pedras/cascalho, comum em regiões secas e serranas.\n" +
                        "[4] Humífero  - Escuro, fofo e rico em matéria orgânica (terra preta muito fértil).\n" +
                        "Escolha uma opção: ");
        int opcSolo = entrada.nextInt();
        entrada.nextLine();

        String tipoSolo = null;
        if (opcSolo == 1) {
            tipoSolo = Terreno.ARENOSO;
        } else if (opcSolo == 2) {
            tipoSolo = Terreno.ARGILOSO;
        } else if (opcSolo == 3) {
            tipoSolo = Terreno.PEDREGOSO;
        } else if (opcSolo == 4) {
            tipoSolo = Terreno.HUMIFERO;
        }
        Terreno terreno = new Terreno(produtor, municipio, tamanhoTerreno, climaRegiao, tipoSolo);

        // 3. ETAPA 1.2: CONHECENDO E DEFININDO AS 5 ZONAS AGROECOLÓGICAS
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
        System.out.println("          ENTENDA AS 5 ZONAS AGROECOLÓGICAS DO SEU TERRENO       ");
        for (int i = 0; i < todasZonas.length; i++) {
            System.out.println("\n" + (i + 1) + ". " + todasZonas[i].getTituloZona());
            System.out.println(todasZonas[i].getDescricaoZona() + "\n");
        }

        // Bloco 2: Sugestão e Ajuste Interativo com Redistribuição Automática
        boolean divisaoConfirmada = false;
        while (!divisaoConfirmada) {
            System.out.println("          SUGESTÃO DE REPARTIÇÃO DAS 5 ZONAS AGROECOLÓGICAS      ");
            System.out.println(terreno.getPercentualZonas() + "\n");

            System.out.print(
                    "[1] Usar esta sugestão\n" +
                            "[2] Desabilitar uma zona (recalcula automaticamente)\n" +
                            "[3] Personalizar percentuais manualmente\n" +
                            "Escolha uma opção: ");
            int opcDivisaoZonas = entrada.nextInt();
            entrada.nextLine();

            if (opcDivisaoZonas == 1) {
                if (terreno.percentualTotalAceito() == 100.0) {
                    divisaoConfirmada = true;
                } else {
                    System.out.println("Aviso: A soma atual está em " + terreno.percentualTotalAceito()
                            + "%. Ajuste para fechar 100%.");
                }

            } else if (opcDivisaoZonas == 2) {
                System.out.print("Digite o número da zona que deseja desabilitar (1 a 5): ");
                int numZona = entrada.nextInt();
                entrada.nextLine();

                if (numZona >= 1 && numZona <= 5) {
                    terreno.editarZona(nomesOficiais[numZona - 1]); // Zera a zona escolhida
                    terreno.redistribuirZonas(); // Recalcula proporcionalmente para fechar 100%
                    System.out.println("\n-> Zona desabilitada! O sistema recalculou proporcionalmente as demais.");
                } else {
                    System.out.println("Número de zona inválido.");
                }
            } else if (opcDivisaoZonas == 3) {
                boolean acaoFuncionou = false;
                while (!acaoFuncionou) {
                    System.out.println("\nInforme o novo percentual para cada zona (a soma deve dar exatamente 100%):");
                    double[] novos = new double[5];
                    double soma = 0;
                    entrada.nextLine();

                    for (int i = 0; i < 5; i++) {
                        System.out.print(" -> " + nomesOficiais[i] + " (%): ");
                        novos[i] = entrada.nextDouble();
                        soma += novos[i];
                        if (novos[i] < 0 || novos[i] > 100) {
                            System.out.println("Erro: O percentual deve ser entre 0 e 100.");
                            i--; // Repete a pergunta da mesma zona
                            continue;
                        }
                        System.out.println("-> Você ocupou " + soma + "% da area do terreno.");
                    }
                    if (soma == 100.0) {
                        terreno.adicionandoPercentualZonas(novos[0], novos[1], novos[2], novos[3], novos[4]);
                        System.out.println("\n-> Percentuais personalizados aplicados com sucesso!");
                        acaoFuncionou = true;
                        divisaoConfirmada = true;
                    } else {
                        System.out.println("\nErro: A soma deu " + soma
                                + "%. A divisão precisa fechar exatamente em 100%. Tente novamente.\n");
                    }
                }
            }
        }

        // Sincroniza o percentual e a área (m²) final dentro de cada objeto Zona
        for (int i = 0; i < todasZonas.length; i++) {
            todasZonas[i].sincronizarComTerreno(i);
        }

        // 4. ETAPA 1.4: PLANEJAMENTO DA HORTA BIOINTENSIVA E CONSÓRCIOS
        if (horta.getTamanhoZonaPercentual() > 0 && horta.getTamanhoZonaM2() > 0) {
            System.out.printf("[ETAPA 1.4] PLANEJANDO HORTA BIOINTENSIVA (Área: %.1f m²)\n", horta.getTamanhoZonaM2());

            ArrayList<Cultura> listaCulturasPermitidasNaHorta = horta.filtrarPreSelecao();
            if (listaCulturasPermitidasNaHorta.isEmpty()) {
                System.out.println("Nenhuma hortaliça compatível com o clima/área desta horta.");
            } else {
                // PARTE A: ESCOLHA DAS CULTURAS
                System.out.println("Selecione quais culturas você deseja plantar na horta:");
                for (int indiceCultura = 0; indiceCultura < listaCulturasPermitidasNaHorta.size(); indiceCultura++) {
                    Cultura culturaCandidata = listaCulturasPermitidasNaHorta.get(indiceCultura);
                    String nomeCulturaAtual = culturaCandidata.getNomePlanta();

                    while (true) {
                        System.out.print("• Deseja cultivar " + nomeCulturaAtual + "? [1 - Sim | 0 - Não]: ");
                        String respostaSimOuNao = entrada.nextLine().trim();

                        if (respostaSimOuNao.equals("1")) {
                            horta.filtragemPorUsuario(indiceCultura);
                            System.out.println("  -> " + nomeCulturaAtual + " adicionada à sua lista!");
                            if (!culturaCandidata.getAvisoPrePlantio().isEmpty()) {
                                System.out.println("  [AVISO TÉCNICO]: " + culturaCandidata.getAvisoPrePlantio() + "\n");
                            }
                            System.out.println();
                            break;
                        } else if (respostaSimOuNao.equals("0")) {
                            System.out.println();
                            break;
                        } else {
                            System.out.println("  [!] Opção inválida. Digite apenas 1 para Sim ou 0 para Não.");
                        }
                    }
                }

                // PARTE B: DIVISÃO DE PERCENTUAL DOS CANTEIROS E QUANTIDADE DE PLANTAS
                ArrayList<Cultura> listaCulturasSelecionadasHorta = horta.getCulturasSelecionadaEmHorta();
                if (listaCulturasSelecionadasHorta.isEmpty()) {
                    System.out.println("Nenhuma cultura selecionada para a horta.");
                } else {
                    System.out.println("\n--- Divisão de Área dos Canteiros da Horta ---");
                    for (int indiceSelecionada = 0; indiceSelecionada < listaCulturasSelecionadasHorta .size(); indiceSelecionada++) {
                        double percentualDisponivelNaHorta = 100.0 - horta.getPercentualTotalAlocadoHorta();
                        if (percentualDisponivelNaHorta <= 0.01) {
                            System.out.println("100% da área da horta já foi preenchida!");
                            break;
                        }

                        Cultura culturaPrincipal = listaCulturasSelecionadasHorta.get(indiceSelecionada);
                        boolean canteiroAlocadoComSucesso = false;

                        while (!canteiroAlocadoComSucesso) {
                            System.out.printf(
                                    "Disponível: %.1f%% | Área mín. por planta: %.2f m² | Percentual para %s (0 para pular): ",
                                    percentualDisponivelNaHorta, culturaPrincipal.getAreaMinimaExigidaPorPlantaM2(),
                                    culturaPrincipal.getNomePlanta());
                            double percentualInformadoPeloUsuario = Double.parseDouble(entrada.nextLine().trim().replace(",", "."));

                            if (percentualInformadoPeloUsuario == 0) {
                                break;
                            }

                            int totalCanteirosAntes = horta.getSubZonasHorta().size();
                            horta.adicionarSubZonaEmHorta(indiceSelecionada, percentualInformadoPeloUsuario);

                            if (horta.getSubZonasHorta().size() > totalCanteirosAntes) {
                                canteiroAlocadoComSucesso = true;
                                SubZonaPlantio canteiroRecemCriado = horta.getSubZonasHorta().get(horta.getSubZonasHorta().size() - 1);
                                System.out.printf("-> Canteiro criado! Área: %.2f m² (Suporta de %d a %d plantas).\n",
                                        canteiroRecemCriado.getAreaDestinadaZonaPlantasCanteiroM2(),
                                        canteiroRecemCriado.getQuantidadeMinimaPlantasCanteiro(),
                                        canteiroRecemCriado.getQuantidadeMaximaPlantasCanteiro());

                                // Define quantas mudas/pés da cultura principal o produtor quer colocar
                                System.out.printf(
                                        "   Quantas plantas de %s deseja colocar neste canteiro? (Mín: %d | Máx: %d): ",
                                        culturaPrincipal.getNomePlanta(),
                                        canteiroRecemCriado.getQuantidadeMinimaPlantasCanteiro(),
                                        canteiroRecemCriado.getQuantidadeMaximaPlantasCanteiro());
                                int quantidadeMudasEscolhida = Integer.parseInt(entrada.nextLine().trim());
                                canteiroRecemCriado.setQuantidadeAtualPlantasCanteiro(quantidadeMudasEscolhida);
                                System.out.println("   -> Quantidade definida: "
                                        + canteiroRecemCriado.getQuantidadeAtualPlantasCanteiro() + " plantas.\n");
                            } else {
                                System.out.println(
                                        "-> Percentual inválido (ultrapassa 100% ou a área resultante não comporta a planta). Tente novamente.\n");
                            }
                        }
                    }

                    // PARTE C: GARANTIR QUE FECHOU OS 100% DA HORTA
                    while (!horta.isZonaTotalmentePreenchida() && !horta.getSubZonasHorta().isEmpty()) {
                        double percentualFaltanteHorta = 100.0 - horta.getPercentualTotalAlocadoHorta();
                        System.out.printf("\nAinda falta alocar %.1f%% da horta. Escolha um canteiro para ajustar:\n", percentualFaltanteHorta);

                        ArrayList<SubZonaPlantio> listaCanteirosHorta = horta.getSubZonasHorta();
                        for (int indiceCanteiro = 0; indiceCanteiro < listaCanteirosHorta.size(); indiceCanteiro++) {
                            System.out.printf("[%d] %s (Atual: %.1f%%)\n",
                                    indiceCanteiro,
                                    listaCanteirosHorta.get(indiceCanteiro).getCulturaPrincipalCanteiro().getNomePlanta(),
                                    listaCanteirosHorta.get(indiceCanteiro).getSubPercentualZonaPlantasCanteiro());
                        }

                        System.out.print("Digite o índice do canteiro para editar: ");
                        int indiceCanteiroParaEditar = Integer.parseInt(entrada.nextLine().trim());

                        System.out.print("Digite o NOVO percentual total para esse canteiro: ");
                        double novoPercentualCanteiro = Double.parseDouble(entrada.nextLine().trim().replace(",", "."));

                        horta.editarSubZonaHorta(indiceCanteiroParaEditar, novoPercentualCanteiro);
                    }

                    // PARTE D: CONSÓRCIO NAS ENTRELINHAS DA HORTA
                    System.out.println("\nConsórcio de Plantas Companheiras na Horta");
                    ArrayList<SubZonaPlantio> listaCanteirosCriadosHorta = horta.getSubZonasHorta();

                    for (int indiceCanteiro = 0; indiceCanteiro < listaCanteirosCriadosHorta.size(); indiceCanteiro++) {
                        SubZonaPlantio canteiroAtual = listaCanteirosCriadosHorta.get(indiceCanteiro);
                        Cultura culturaPrincipal = canteiroAtual.getCulturaPrincipalCanteiro();

                        if (canteiroAtual.getOpcoesCompanheiras(listaCulturasPermitidasNaHorta).isEmpty()) {
                            System.out.println("\nCanteiro de " + culturaPrincipal.getNomePlanta()
                                    + ": Nenhuma companheira compatível ou espaço livre nas entrelinhas.");
                            continue;
                        }

                        System.out.println("\nCanteiro de " + culturaPrincipal.getNomePlanta() + ":");
                        System.out.print("Deseja adicionar plantas companheiras na entrelinha? [1 - Sim | 0 - Não]: ");
                        String desejaConsorciarHorta = entrada.nextLine().trim();

                        if (desejaConsorciarHorta.equals("1")) {
                            while (!canteiroAtual.getOpcoesCompanheiras(listaCulturasPermitidasNaHorta).isEmpty()) {
                                ArrayList<Cultura> listaCompanheirasCompatíveis = canteiroAtual
                                        .getOpcoesCompanheiras(listaCulturasPermitidasNaHorta);

                                System.out.println(
                                        "  Companheiras compatíveis (sem alelopatia e com espaço nas entrelinhas):");
                                for (int indiceAmiga = 0; indiceAmiga < listaCompanheirasCompatíveis
                                        .size(); indiceAmiga++) {
                                    System.out.println("  [" + indiceAmiga + "] "
                                            + listaCompanheirasCompatíveis.get(indiceAmiga).getNomePlanta());
                                }
                                System.out.println("  [-1] Encerrar consórcio neste canteiro");

                                System.out.print("  Escolha o número da companheira: ");
                                int indiceCompanheiraEscolhida = Integer.parseInt(entrada.nextLine().trim());
                                if (indiceCompanheiraEscolhida == -1) {
                                    break;
                                }
                                if (indiceCompanheiraEscolhida >= 0
                                        && indiceCompanheiraEscolhida < listaCompanheirasCompatíveis.size()) {
                                    String nomeCompanheiraAdicionada = listaCompanheirasCompatíveis
                                            .get(indiceCompanheiraEscolhida).getNomePlanta();
                                    canteiroAtual.adicionarConsorciadaCanteiro(indiceCompanheiraEscolhida,
                                            listaCulturasPermitidasNaHorta);
                                    System.out
                                            .println("  -> " + nomeCompanheiraAdicionada + " adicionada ao consórcio!");
                                } else {
                                    System.out.println("  [!] Índice inválido.");
                                }
                            }
                        }
                    }
                }
            }
        }
        // 5. ETAPA 1.5: PLANEJAMENTO DO SISTEMA AGROFLORESTAL (SAF) E CONSÓRCIOS
        if (saf.getTamanhoZonaPercentual() > 0 && saf.getTamanhoZonaM2() > 0) {
            System.out.printf("[ETAPA 1.5] PLANEJANDO SISTEMA AGROFLORESTAL - SAF (Área: %.1f m²)\n",
                    saf.getTamanhoZonaM2());
            ArrayList<Cultura> listaEspeciesPermitidasNoSAF = saf.filtrarPreSelecao();

            if (listaEspeciesPermitidasNoSAF.isEmpty()) {
                System.out.println("Nenhuma espécie agroflorestal compatível com o clima, solo e área deste terreno.");
            } else {
                // PARTE A: ESCOLHA DAS ESPÉCIES DO SAF
                System.out.println(
                        "Selecione quais espécies você deseja implantar no SAF (filtradas por clima, solo e área):");
                for (int indiceEspecie = 0; indiceEspecie < listaEspeciesPermitidasNoSAF.size(); indiceEspecie++) {
                    Cultura especieCandidata = listaEspeciesPermitidasNoSAF.get(indiceEspecie);
                    String nomeEspecieAtual = especieCandidata.getNomePlanta();
                    while (true) {
                        System.out.print("• Deseja cultivar " + nomeEspecieAtual + " no SAF? [1 - Sim | 0 - Não]: ");
                        String respostaSimOuNaoSAF = entrada.nextLine().trim();
                        if (respostaSimOuNaoSAF.equals("1")) {
                            saf.filtragemPorUsuario(indiceEspecie);
                            System.out.println("  -> " + nomeEspecieAtual + " adicionada à lista do SAF!");
                            if (!especieCandidata.getAvisoPrePlantio().isEmpty()) {
                                System.out.println("  [AVISO TÉCNICO]: " + especieCandidata.getAvisoPrePlantio());
                            }
                            System.out.println();
                            break;
                        } else if (respostaSimOuNaoSAF.equals("0")) {
                            System.out.println();
                            break;
                        } else {
                            System.out.println("  [!] Opção inválida. Digite apenas 1 para Sim ou 0 para Não.");
                        }
                    }
                }

                // PARTE B: DIVISÃO DE PERCENTUAL DOS TALHÕES E QUANTIDADE DE PLANTAS
                ArrayList<Cultura> listaEspeciesSelecionadasSAF = saf.getCulturasSelecionadaEmSAF();
                if (listaEspeciesSelecionadasSAF.isEmpty()) {
                    System.out.println("Nenhuma espécie selecionada para o SAF.");
                } else {
                    System.out.println("\n--- Divisão de Área dos Talhões Agroflorestais ---");
                    for (int indiceSelecionada = 0; indiceSelecionada < listaEspeciesSelecionadasSAF
                            .size(); indiceSelecionada++) {
                        double percentualDisponivelNoSAF = 100.0 - saf.getPercentualTotalAlocadoSAF();
                        if (percentualDisponivelNoSAF <= 0.01) {
                            System.out.println("100% da área do SAF já foi preenchida!");
                            break;
                        }
                        Cultura especiePrincipal = listaEspeciesSelecionadasSAF.get(indiceSelecionada);
                        boolean talhaoAlocadoComSucesso = false;
                        while (!talhaoAlocadoComSucesso) {
                            System.out.printf(
                                    "Disponível: %.1f%% | Área mín. exigida: %.2f m² | Percentual para %s (0 para pular): ",
                                    percentualDisponivelNoSAF, especiePrincipal.getAreaMinimaExigidaPorPlantaM2(),
                                    especiePrincipal.getNomePlanta());
                            double percentualInformadoPeloUsuario = Double
                                    .parseDouble(entrada.nextLine().trim().replace(",", "."));
                            if (percentualInformadoPeloUsuario == 0) {
                                break;
                            }
                            int totalTalhoesAntes = saf.getSubZonasSAF().size();
                            saf.adicionarSubZonaEmSAF(indiceSelecionada, percentualInformadoPeloUsuario);
                            if (saf.getSubZonasSAF().size() > totalTalhoesAntes) {
                                talhaoAlocadoComSucesso = true;
                                SubZonaPlantio talhaoRecemCriado = saf.getSubZonasSAF()
                                        .get(saf.getSubZonasSAF().size() - 1);
                                System.out.printf("-> Talhão criado! Área: %.2f m² (Suporta de %d a %d plantas).\n",
                                        talhaoRecemCriado.getAreaDestinadaZonaPlantasCanteiroM2(),
                                        talhaoRecemCriado.getQuantidadeMinimaPlantasCanteiro(),
                                        talhaoRecemCriado.getQuantidadeMaximaPlantasCanteiro());
                                System.out.printf(
                                        "   Quantas mudas/pés de %s deseja plantar neste talhão? (Mín: %d | Máx: %d): ",
                                        especiePrincipal.getNomePlanta(),
                                        talhaoRecemCriado.getQuantidadeMinimaPlantasCanteiro(),
                                        talhaoRecemCriado.getQuantidadeMaximaPlantasCanteiro());
                                int quantidadePlantasEscolhidaSAF = Integer.parseInt(entrada.nextLine().trim());
                                talhaoRecemCriado.setQuantidadeAtualPlantasCanteiro(quantidadePlantasEscolhidaSAF);
                                System.out.println("   -> Quantidade definida: "
                                        + talhaoRecemCriado.getQuantidadeAtualPlantasCanteiro() + " plantas.\n");
                            } else {
                                System.out.println(
                                        "-> Percentual inválido (ultrapassa 100% ou a área resultante é menor que o exigido pela espécie). Tente novamente.\n");
                            }
                        }
                    }

                    // PARTE C: GARANTIR QUE FECHOU OS 100% DO SAF
                    while (!saf.isZonaTotalmentePreenchida() && !saf.getSubZonasSAF().isEmpty()) {
                        double percentualFaltanteSAF = 100.0 - saf.getPercentualTotalAlocadoSAF();
                        System.out.printf("\nAinda falta alocar %.1f%% do SAF. Escolha um talhão para ajustar:\n",
                                percentualFaltanteSAF);
                        ArrayList<SubZonaPlantio> listaTalhoesSAF = saf.getSubZonasSAF();
                        for (int indiceTalhao = 0; indiceTalhao < listaTalhoesSAF.size(); indiceTalhao++) {
                            System.out.printf("[%d] %s (Atual: %.1f%%)\n",
                                    indiceTalhao,
                                    listaTalhoesSAF.get(indiceTalhao).getCulturaPrincipalCanteiro().getNomePlanta(),
                                    listaTalhoesSAF.get(indiceTalhao).getSubPercentualZonaPlantasCanteiro());
                        }
                        System.out.print("Digite o índice do talhão para editar: ");
                        int indiceTalhaoParaEditar = Integer.parseInt(entrada.nextLine().trim());
                        System.out.print("Digite o NOVO percentual total para esse talhão: ");
                        double novoPercentualTalhao = Double.parseDouble(entrada.nextLine().trim().replace(",", "."));
                        saf.editarSubZonaSAF(indiceTalhaoParaEditar, novoPercentualTalhao);
                    }

                    // PARTE D: CONSÓRCIO NAS ENTRELINHAS DO SAF
                    System.out.println("\n--- Consórcio Multiestrato nas Entrelinhas do SAF ---");
                    ArrayList<SubZonaPlantio> listaTalhoesCriadosSAF = saf.getSubZonasSAF();
                    for (int indiceTalhao = 0; indiceTalhao < listaTalhoesCriadosSAF.size(); indiceTalhao++) {
                        SubZonaPlantio talhaoAtual = listaTalhoesCriadosSAF.get(indiceTalhao);
                        Cultura especiePrincipal = talhaoAtual.getCulturaPrincipalCanteiro();

                        if (talhaoAtual.getOpcoesCompanheiras(listaEspeciesPermitidasNoSAF).isEmpty()) {
                            System.out.println("\nTalhão de " + especiePrincipal.getNomePlanta()
                                    + ": Nenhuma espécie companheira compatível ou espaço livre nas entrelinhas.");
                            continue;
                        }

                        System.out.println("\nTalhão de " + especiePrincipal.getNomePlanta() + ":");
                        System.out.print("Deseja adicionar espécies companheiras na entrelinha? [1 - Sim | 0 - Não]: ");
                        String desejaConsorciarSAF = entrada.nextLine().trim();

                        if (desejaConsorciarSAF.equals("1")) {
                            while (!talhaoAtual.getOpcoesCompanheiras(listaEspeciesPermitidasNoSAF).isEmpty()) {
                                ArrayList<Cultura> listaCompanheirasCompativeisSAF = talhaoAtual
                                        .getOpcoesCompanheiras(listaEspeciesPermitidasNoSAF);

                                System.out.println(
                                        "  Espécies companheiras compatíveis (sem alelopatia e com espaço nas entrelinhas):");
                                for (int indiceAmiga = 0; indiceAmiga < listaCompanheirasCompativeisSAF
                                        .size(); indiceAmiga++) {
                                    System.out.println("  [" + indiceAmiga + "] "
                                            + listaCompanheirasCompativeisSAF.get(indiceAmiga).getNomePlanta());
                                }
                                System.out.println("  [-1] Encerrar consórcio neste talhão");
                                System.out.print("  Escolha o número da espécie companheira: ");
                                int indiceCompanheiraEscolhidaSAF = Integer.parseInt(entrada.nextLine().trim());
                                if (indiceCompanheiraEscolhidaSAF == -1) {
                                    break;
                                }
                                if (indiceCompanheiraEscolhidaSAF >= 0
                                        && indiceCompanheiraEscolhidaSAF < listaCompanheirasCompativeisSAF.size()) {
                                    String nomeCompanheiraAdicionadaSAF = listaCompanheirasCompativeisSAF
                                            .get(indiceCompanheiraEscolhidaSAF).getNomePlanta();
                                    talhaoAtual.adicionarConsorciadaCanteiro(indiceCompanheiraEscolhidaSAF,
                                            listaEspeciesPermitidasNoSAF);
                                    System.out.println(
                                            "  -> " + nomeCompanheiraAdicionadaSAF + " adicionada ao consórcio!");
                                } else {
                                    System.out.println("  [!] Índice inválido.");
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}