package view;

import java.awt.*;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import model.SubZonaPlantio;
import model.Terreno;
import model.plantas.Cultura;
import model.zonas.ZonaSAF;

/**
 * ETAPA 1.4: PLANEJAMENTO DO SISTEMA AGROFLORESTAL (SAF) E CONSÓRCIOS.
 *  Parte A: escolha das espécies (filtradas por clima, solo e área);
 *  Parte B/C: divisão da área em talhões (a soma precisa fechar 100%) e quantidade de plantas;
 *  Parte D: consórcio de espécies companheiras nas entrelinhas de cada talhão.
 * Ao concluir, fecha a janela e abre a JanelaPiqueteAnimal (próxima etapa).
 */
public class TelaSAF extends JFrame {
    private static final Locale PT_BR = Locale.of("pt", "BR");
    private static final String CARTAO_CULTURAS = "culturas";
    private static final String CARTAO_TALHOES = "talhões";
    private static final String CARTAO_CONSORCIO = "consorcio";

    private final PlanejamentoEtapa1 plano;
    private final ZonaSAF saf;
    private final ArrayList<Cultura> permitidas;
    private final Consumer<PlanejamentoEtapa1> aoConcluir;

    private final CardLayout cartoes = new CardLayout();
    private final JPanel painelCartoes = new JPanel(cartoes);
    private final JLabel rotuloEtapa = new JLabel();
    private final JButton botaoAvancar = new JButton("Avançar");
    private int etapaAtual = 0;
    private final Color corPadrao = UIManager.getColor("Label.foreground");

    // Parte A
    private final ArrayList<JCheckBox> caixasCulturas = new ArrayList<>();
    private final JTextArea areaDetalhes = new JTextArea();

    // Parte B/C
    private final JPanel painelLinhas = new JPanel(new GridBagLayout());
    private final ArrayList<LinhaTalhao> linhas = new ArrayList<>();
    private final JLabel rotuloTotal = new JLabel();

    // Parte D
    private final DefaultListModel<String> modeloTalhoes = new DefaultListModel<>();
    private final JList<String> listaTalhoes = new JList<>(modeloTalhoes);
    private final DefaultListModel<String> modeloOpcoes = new DefaultListModel<>();
    private final JList<String> listaOpcoes = new JList<>(modeloOpcoes);
    private final DefaultListModel<String> modeloAtuais = new DefaultListModel<>();
    private final JList<String> listaAtuais = new JList<>(modeloAtuais);
    private final TitledBorder bordaOpcoes = BorderFactory.createTitledBorder("");

    // -------------------  ENTRADA  -------------------
    /**
     * Abre a tela do SAF. Se a zona estiver desabilitada (0%) ou nenhuma espécie for
     * compatível com o clima/área, avisa o produtor e segue direto para o callback.
     */
    public static void abrir(PlanejamentoEtapa1 plano, Consumer<PlanejamentoEtapa1> aoConcluir) {
        ZonaSAF saf = new ZonaSAF(plano.getTerreno());
        plano.setSaf(saf);

        if (saf.getTamanhoZonaPercentual() <= 0 || saf.getTamanhoZonaM2() <= 0) {
            JOptionPane.showMessageDialog(null, "A Zona do Sistema Agroflorestal não está ativa neste planejamento.",
                    "Etapa 1.4", JOptionPane.INFORMATION_MESSAGE);
            concluirSemTela(plano, aoConcluir);
            return;
        }

        ArrayList<Cultura> permitidas = saf.filtrarPreSelecao();
        if (permitidas.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nenhuma espécie agroflorestal compatível com o clima, solo e área deste terreno.",
                    "Etapa 1.4", JOptionPane.INFORMATION_MESSAGE);
            concluirSemTela(plano, aoConcluir);
            return;
        }

        new TelaSAF(plano, permitidas, aoConcluir).setVisible(true);
    }

    /** Segue para a próxima etapa (JanelaPiqueteAnimal). */
    private static void concluirSemTela(PlanejamentoEtapa1 plano, Consumer<PlanejamentoEtapa1> aoConcluir) {
        JanelaPiqueteAnimal.abrir(plano, aoConcluir);
    }

    private TelaSAF(PlanejamentoEtapa1 plano, ArrayList<Cultura> permitidas,
                    Consumer<PlanejamentoEtapa1> aoConcluir) {
        super("Etapa 1.4 - Sistema Agroflorestal (SAF)");
        this.plano = plano;
        this.saf = plano.getSaf();
        this.permitidas = permitidas;
        this.aoConcluir = aoConcluir;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(criarCabecalho(), BorderLayout.NORTH);

        painelCartoes.add(criarCartaoCulturas(), CARTAO_CULTURAS);
        painelCartoes.add(criarCartaoTalhoes(), CARTAO_TALHOES);
        painelCartoes.add(criarCartaoConsorcio(), CARTAO_CONSORCIO);
        add(painelCartoes, BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        atualizarRotuloEtapa();
        setSize(900, 620);
        setLocationRelativeTo(null);
    }

    // -------------------  MONTAGEM DA TELA  -------------------
    private JPanel criarCabecalho() {
        JLabel titulo = new JLabel(String.format(PT_BR,
                "ETAPA 1.4: SISTEMA AGROFLORESTAL (SAF) (Área: %,.1f m²)", saf.getTamanhoZonaM2()));
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
        rotuloEtapa.setFont(rotuloEtapa.getFont().deriveFont(13f));

        JPanel painel = new JPanel(new GridLayout(2, 1, 0, 2));
        painel.add(titulo);
        painel.add(rotuloEtapa);
        return painel;
    }

    private JPanel criarBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botaoAvancar.addActionListener(e -> avancar());
        painel.add(botaoAvancar);
        getRootPane().setDefaultButton(botaoAvancar);
        return painel;
    }

    private void atualizarRotuloEtapa() {
        switch (etapaAtual) {
            case 0:
                rotuloEtapa.setText("Parte A — Selecione as espécies que deseja implantar no SAF.");
                break;
            case 1:
                rotuloEtapa.setText("Parte B/C — Divida a área do SAF em talhões (a soma deve fechar 100%).");
                break;
            default:
                rotuloEtapa.setText("Parte D — Consórcio multiestrato nas entrelinhas.");
                break;
        }
    }

    // -------------------  PARTE A: ESCOLHA DAS CULTURAS  -------------------
    private JPanel criarCartaoCulturas() {
        JPanel caixas = new JPanel();
        caixas.setLayout(new BoxLayout(caixas, BoxLayout.Y_AXIS));
        for (Cultura cultura : permitidas) {
            JCheckBox caixa = new JCheckBox(cultura.getNomePlanta());
            caixa.addActionListener(e -> mostrarDetalhes(cultura));
            caixasCulturas.add(caixa);
            caixas.add(caixa);
        }
        JScrollPane scrollCaixas = new JScrollPane(caixas);
        scrollCaixas.setBorder(BorderFactory.createTitledBorder("Espécies compatíveis com o clima, o solo e a área"));

        areaDetalhes.setEditable(false);
        areaDetalhes.setLineWrap(true);
        areaDetalhes.setWrapStyleWord(true);
        areaDetalhes.setMargin(new Insets(8, 8, 8, 8));
        areaDetalhes.setText("Clique em uma espécie para ver o espaçamento, o manejo e os avisos técnicos.");
        JScrollPane scrollDetalhes = new JScrollPane(areaDetalhes);
        scrollDetalhes.setBorder(BorderFactory.createTitledBorder("Detalhes"));

        JPanel painel = new JPanel(new GridLayout(1, 2, 10, 0));
        painel.add(scrollCaixas);
        painel.add(scrollDetalhes);
        return painel;
    }

    private void mostrarDetalhes(Cultura cultura) {
        StringBuilder texto = new StringBuilder();
        texto.append(cultura.getNomePlanta()).append("\n\n");
        texto.append(String.format(PT_BR, "Área mínima por planta: %,.2f m²\n\n",
                cultura.getAreaMinimaExigidaPorPlantaM2()));
        texto.append("Espaçamento e manejo: ").append(cultura.getGuiaManejo()).append("\n");
        if (!cultura.getAvisoPrePlantio().isEmpty()) {
            texto.append("\n[AVISO TÉCNICO]: ").append(cultura.getAvisoPrePlantio()).append("\n");
        }
        areaDetalhes.setText(texto.toString());
        areaDetalhes.setCaretPosition(0);
    }

    /** Registra as culturas marcadas na ZonaSAF; retorna false se o produtor desistir. */
    private boolean confirmarCulturas() {
        ArrayList<Integer> marcadas = new ArrayList<>();
        for (int i = 0; i < caixasCulturas.size(); i++) {
            if (caixasCulturas.get(i).isSelected()) {
                marcadas.add(i);
            }
        }

        saf.getCulturasSelecionadaEmSAF().clear();
        saf.getSubZonasSAF().clear();

        if (marcadas.isEmpty()) {
            int resposta = JOptionPane.showConfirmDialog(this,
                    "Nenhuma espécie foi selecionada. Deseja seguir sem planejar o SAF?",
                    "Nenhuma espécie", JOptionPane.YES_NO_OPTION);
            if (resposta == JOptionPane.YES_OPTION) {
                concluir();
            }
            return false;
        }

        for (int indice : marcadas) {
            saf.filtragemPorUsuario(indice);
        }
        return true;
    }

    // -------------------  PARTE B/C: TALHÕES E QUANTIDADES  -------------------
    private JPanel criarCartaoTalhoes() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.add(painelLinhas, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(topo);
        scroll.setBorder(BorderFactory.createTitledBorder("Talhões"));

        rotuloTotal.setFont(rotuloTotal.getFont().deriveFont(Font.BOLD, 14f));

        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.add(scroll, BorderLayout.CENTER);
        painel.add(rotuloTotal, BorderLayout.SOUTH);
        return painel;
    }

    private void montarLinhasTalhoes() {
        painelLinhas.removeAll();
        linhas.clear();

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;

        String[] titulos = { "Espécie", "Área mín./planta", "% do SAF", "Área do talhão", "Plantas possíveis", "Quantidade" };
        for (int col = 0; col < titulos.length; col++) {
            JLabel titulo = new JLabel(titulos[col]);
            titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
            c.gridx = col;
            c.gridy = 0;
            painelLinhas.add(titulo, c);
        }

        int linha = 1;
        for (Cultura cultura : saf.getCulturasSelecionadaEmSAF()) {
            LinhaTalhao nova = new LinhaTalhao(cultura);
            linhas.add(nova);

            c.gridy = linha++;
            c.gridx = 0; painelLinhas.add(new JLabel(cultura.getNomePlanta()), c);
            c.gridx = 1; painelLinhas.add(new JLabel(String.format(PT_BR, "%,.2f m²", cultura.getAreaMinimaExigidaPorPlantaM2())), c);
            c.gridx = 2; painelLinhas.add(nova.percentual, c);
            c.gridx = 3; painelLinhas.add(nova.rotuloArea, c);
            c.gridx = 4; painelLinhas.add(nova.rotuloLimites, c);
            c.gridx = 5; painelLinhas.add(nova.quantidade, c);
        }
        atualizarTotal();
        painelLinhas.revalidate();
        painelLinhas.repaint();
    }

    private double somaPercentuais() {
        double total = 0;
        for (LinhaTalhao linha : linhas) {
            total += linha.getPercentual();
        }
        return total;
    }

    private void atualizarTotal() {
        double total = somaPercentuais();
        String situacao;
        Color cor = corPadrao;
        if (total > 100.0 + 0.01) {
            situacao = String.format(PT_BR, "excede em %.1f%%", total - 100.0);
            cor = Color.RED;
        } else if (Math.abs(total - 100.0) < 0.01) {
            situacao = "SAF totalmente dividido";
            cor = new Color(46, 125, 50);
        } else {
            situacao = String.format(PT_BR, "faltam %.1f%%", 100.0 - total);
        }
        rotuloTotal.setText(String.format(PT_BR, "Alocado: %.1f%% de 100%% (%s)", total, situacao));
        rotuloTotal.setForeground(cor);
    }

    /** Valida a divisão e cria os talhões na ZonaSAF; retorna false se algo estiver errado. */
    private boolean confirmarTalhoes() {
        for (LinhaTalhao linha : linhas) {
            if (!linha.confirmarEdicao()) {
                erro("Há um valor inválido na tabela de talhões.");
                return false;
            }
        }

        for (LinhaTalhao linha : linhas) {
            if (!linha.valida) {
                erro("O talhão de " + linha.cultura.getNomePlanta()
                        + " não tem área suficiente para a espécie. Aumente o percentual ou use 0 para pular.");
                return false;
            }
        }

        double total = somaPercentuais();
        if (total > 100.0 + 0.01) {
            erro(String.format(PT_BR, "A soma dos percentuais (%.1f%%) ultrapassa 100%%.", total));
            return false;
        }
        if (total > 0 && Math.abs(total - 100.0) >= 0.01) {
            erro(String.format(PT_BR, "Ainda faltam %.1f%% do SAF para alocar. A divisão precisa fechar 100%%.",
                    100.0 - total));
            return false;
        }
        if (total <= 0) {
            int resposta = JOptionPane.showConfirmDialog(this,
                    "Nenhum talhão foi criado. Deseja seguir sem talhões no SAF?",
                    "Nenhum talhão", JOptionPane.YES_NO_OPTION);
            return resposta == JOptionPane.YES_OPTION;
        }

        saf.getSubZonasSAF().clear();
        for (int i = 0; i < linhas.size(); i++) {
            LinhaTalhao linha = linhas.get(i);
            double percentual = linha.getPercentual();
            if (percentual <= 0) continue;

            // Evita rejeição por erro de ponto flutuante quando a soma fecha em 100%
            double restante = 100.0 - saf.getPercentualTotalAlocadoSAF();
            if (percentual > restante && percentual - restante < 0.01) {
                percentual = restante;
            }

            int antes = saf.getSubZonasSAF().size();
            saf.adicionarSubZonaEmSAF(i, percentual);
            if (saf.getSubZonasSAF().size() == antes) {
                saf.getSubZonasSAF().clear();
                erro("Não foi possível criar o talhão de " + linha.cultura.getNomePlanta()
                        + " (percentual fora do limite). Ajuste os valores e tente novamente.");
                return false;
            }
            SubZonaPlantio criado = saf.getSubZonasSAF().get(saf.getSubZonasSAF().size() - 1);
            criado.setQuantidadeAtualPlantasCanteiro(linha.getQuantidade());
        }
        return true;
    }

    /** Uma linha da tabela de talhões: cultura, percentual, área e quantidade de plantas. */
    private class LinhaTalhao {
        private final Cultura cultura;
        private final JSpinner percentual = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100.0, 0.5));
        private final JLabel rotuloArea = new JLabel("—");
        private final JLabel rotuloLimites = new JLabel("—");
        private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(0, 0, 0, 1));
        private boolean valida = true;

        LinhaTalhao(Cultura cultura) {
            this.cultura = cultura;
            quantidade.setEnabled(false);
            percentual.addChangeListener(e -> {
                atualizar();
                atualizarTotal();
            });
        }

        double getPercentual() {
            double valor = ((Number) percentual.getValue()).doubleValue();
            return Math.round(valor * 100.0) / 100.0;
        }

        int getQuantidade() {
            return ((Number) quantidade.getValue()).intValue();
        }

        /** Garante que valores digitados (sem Enter) sejam lidos pelos spinners. */
        boolean confirmarEdicao() {
            try {
                percentual.commitEdit();
                quantidade.commitEdit();
                return true;
            } catch (ParseException ex) {
                return false;
            }
        }

        void atualizar() {
            double pct = getPercentual();
            if (pct <= 0) {
                valida = true;
                rotuloArea.setText("—");
                rotuloLimites.setText("—");
                rotuloLimites.setForeground(corPadrao);
                quantidade.setModel(new SpinnerNumberModel(0, 0, 0, 1));
                quantidade.setEnabled(false);
                return;
            }

            double area = pct / 100.0 * saf.getTamanhoZonaM2();
            rotuloArea.setText(String.format(PT_BR, "%,.2f m²", area));

            double minimo = cultura.getAreaMinimaExigidaPorPlantaM2();
            if (area < minimo) {
                valida = false;
                rotuloLimites.setText(String.format(PT_BR, "Área insuficiente (mín. %,.2f m²)", minimo));
                rotuloLimites.setForeground(Color.RED);
                quantidade.setModel(new SpinnerNumberModel(0, 0, 0, 1));
                quantidade.setEnabled(false);
                return;
            }

            valida = true;
            int minPlantas = cultura.isAutofertil() ? 1 : 2;
            int maxPlantas = Math.max(minPlantas, cultura.calcularCapacidadeMaxima(area));
            int anterior = ((Number) quantidade.getValue()).intValue();
            int nova = anterior < minPlantas ? minPlantas : Math.min(anterior, maxPlantas);

            quantidade.setModel(new SpinnerNumberModel(nova, minPlantas, maxPlantas, 1));
            quantidade.setEnabled(true);
            rotuloLimites.setText(minPlantas + " a " + maxPlantas + " plantas");
            rotuloLimites.setForeground(corPadrao);
        }
    }

    // -------------------  PARTE D: CONSÓRCIO NAS ENTRELINHAS  -------------------
    private JPanel criarCartaoConsorcio() {
        listaTalhoes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaTalhoes.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                atualizarConsorcio();
            }
        });
        JScrollPane scrollTalhoes = new JScrollPane(listaTalhoes);
        scrollTalhoes.setBorder(BorderFactory.createTitledBorder("Talhões"));
        scrollTalhoes.setPreferredSize(new Dimension(280, 0));

        listaOpcoes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JButton adicionar = new JButton("Adicionar ao consórcio");
        adicionar.addActionListener(e -> adicionarCompanheira());
        JPanel painelOpcoes = new JPanel(new BorderLayout(0, 6));
        painelOpcoes.setBorder(bordaOpcoes);
        painelOpcoes.add(new JScrollPane(listaOpcoes), BorderLayout.CENTER);
        painelOpcoes.add(adicionar, BorderLayout.SOUTH);

        listaAtuais.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JButton remover = new JButton("Remover selecionada");
        remover.addActionListener(e -> removerCompanheira());
        JPanel painelAtuais = new JPanel(new BorderLayout(0, 6));
        painelAtuais.setBorder(BorderFactory.createTitledBorder("Consórcio atual deste talhão"));
        painelAtuais.add(new JScrollPane(listaAtuais), BorderLayout.CENTER);
        painelAtuais.add(remover, BorderLayout.SOUTH);

        JPanel direita = new JPanel(new GridLayout(2, 1, 0, 8));
        direita.add(painelOpcoes);
        direita.add(painelAtuais);

        JPanel painel = new JPanel(new BorderLayout(10, 0));
        painel.add(scrollTalhoes, BorderLayout.WEST);
        painel.add(direita, BorderLayout.CENTER);
        return painel;
    }

    private void montarConsorcio() {
        modeloTalhoes.clear();
        for (SubZonaPlantio talhao : saf.getSubZonasSAF()) {
            modeloTalhoes.addElement(String.format(PT_BR, "%s — %,.2f m²",
                    talhao.getNomeSubZonaPlantasCanteiro(), talhao.getAreaDestinadaZonaPlantasCanteiroM2()));
        }
        listaTalhoes.setSelectedIndex(0);
    }

    private SubZonaPlantio talhaoSelecionado() {
        int indice = listaTalhoes.getSelectedIndex();
        if (indice < 0 || indice >= saf.getSubZonasSAF().size()) {
            return null;
        }
        return saf.getSubZonasSAF().get(indice);
    }

    /** Recarrega as companheiras disponíveis e as já escolhidas do talhão selecionado. */
    private void atualizarConsorcio() {
        modeloOpcoes.clear();
        modeloAtuais.clear();

        SubZonaPlantio talhao = talhaoSelecionado();
        if (talhao == null) {
            bordaOpcoes.setTitle("Companheiras compatíveis");
            repaint();
            return;
        }

        ArrayList<Cultura> opcoes = talhao.getOpcoesCompanheiras(permitidas);
        for (Cultura opcao : opcoes) {
            modeloOpcoes.addElement(opcao.getNomePlanta());
        }
        bordaOpcoes.setTitle(opcoes.isEmpty()
                ? "Nenhuma companheira compatível ou espaço livre nas entrelinhas"
                : "Companheiras compatíveis (sem alelopatia e com espaço nas entrelinhas)");

        ArrayList<Cultura> escolhidas = talhao.getCulturasConsorciadasCanteiro();
        ArrayList<Integer> quantidades = talhao.getQuantidadesConsorciadas();
        for (int i = 0; i < escolhidas.size(); i++) {
            int qtd = quantidades.get(i);
            modeloAtuais.addElement(escolhidas.get(i).getNomePlanta() + " (" + qtd + (qtd == 1 ? " pé)" : " pés)"));
        }
        repaint();
    }

    private void adicionarCompanheira() {
        SubZonaPlantio talhao = talhaoSelecionado();
        int indice = listaOpcoes.getSelectedIndex();
        if (talhao == null || indice < 0) {
            erro("Selecione uma companheira na lista.");
            return;
        }
        talhao.adicionarConsorciadaCanteiro(indice, permitidas);
        atualizarConsorcio();
    }

    private void removerCompanheira() {
        SubZonaPlantio talhao = talhaoSelecionado();
        int indice = listaAtuais.getSelectedIndex();
        if (talhao == null || indice < 0) {
            erro("Selecione uma planta do consórcio atual para remover.");
            return;
        }
        talhao.removerConsorcio(indice);
        atualizarConsorcio();
    }

    // -------------------  NAVEGAÇÃO  -------------------
    private void avancar() {
        switch (etapaAtual) {
            case 0:
                if (confirmarCulturas()) {
                    montarLinhasTalhoes();
                    irPara(1, CARTAO_TALHOES);
                }
                break;
            case 1:
                if (confirmarTalhoes()) {
                    if (saf.getSubZonasSAF().isEmpty()) {
                        concluir();
                    } else {
                        montarConsorcio();
                        botaoAvancar.setText("Concluir");
                        irPara(2, CARTAO_CONSORCIO);
                    }
                }
                break;
            default:
                concluir();
                break;
        }
    }

    private void irPara(int etapa, String cartao) {
        etapaAtual = etapa;
        cartoes.show(painelCartoes, cartao);
        atualizarRotuloEtapa();
    }

    private void concluir() {
        dispose();
        concluirSemTela(plano, aoConcluir);
    }

    private void erro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }
}