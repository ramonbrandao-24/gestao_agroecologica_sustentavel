package view;

import java.awt.*;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.*;
import model.animais.EspecieAnimal;
import model.animais.LoteAnimal;
import model.zonas.ZonaPiqueteAnimal;

/**
 * ETAPA 1.3: PIQUETES E INTEGRAÇÃO ANIMAL.
 * Lista as 6 espécies do catálogo (as que não cabem na área da zona ficam bloqueadas),
 * divide a zona em lotes por percentual e define a quantidade inicial de animais,
 * respeitando a área mínima e a lotação máxima ética de cada espécie.
 * Ao concluir, fecha a janela e entrega o planejamento ao callback.
 */
public class JanelaPiqueteAnimal extends JFrame {
    private static final Locale PT_BR = Locale.of("pt", "BR");

    private final PlanejamentoEtapa1 plano;
    private final ZonaPiqueteAnimal piquete;
    private final Consumer<PlanejamentoEtapa1> aoConcluir;
    private final Color corPadrao = UIManager.getColor("Label.foreground");
    private final Color corBloqueada = Color.GRAY;

    private final ArrayList<LinhaEspecie> linhas = new ArrayList<>();
    private final JPanel painelLinhas = new JPanel(new GridBagLayout());
    private final JLabel rotuloTotal = new JLabel();
    private final JTextArea areaDetalhes = new JTextArea();

    // -------------------  ENTRADA  -------------------
    /**
     * Abre a janela dos piquetes. Se a zona estiver desabilitada (0%) ou nenhuma espécie
     * couber na área, avisa o produtor e segue direto para o callback.
     */
    public static void abrir(PlanejamentoEtapa1 plano, Consumer<PlanejamentoEtapa1> aoConcluir) {
        ZonaPiqueteAnimal piquete = new ZonaPiqueteAnimal(plano.getTerreno());
        plano.setPiquete(piquete);

        if (piquete.getTamanhoZonaPercentual() <= 0 || piquete.getTamanhoZonaM2() <= 0) {
            JOptionPane.showMessageDialog(null, "A Zona de Piquetes e Integração Animal não está ativa neste planejamento.",
                    "Etapa 1.3", JOptionPane.INFORMATION_MESSAGE);
            concluirSemTela(plano, aoConcluir);
            return;
        }
        if (piquete.getEspeciesPermitidas().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nenhuma espécie animal tem espaço suficiente na área desta zona.",
                    "Etapa 1.3", JOptionPane.INFORMATION_MESSAGE);
            concluirSemTela(plano, aoConcluir);
            return;
        }

        new JanelaPiqueteAnimal(plano, aoConcluir).setVisible(true);
    }

    private static void concluirSemTela(PlanejamentoEtapa1 plano, Consumer<PlanejamentoEtapa1> aoConcluir) {
        if (aoConcluir != null) {
            aoConcluir.accept(plano);
        }
    }

    private JanelaPiqueteAnimal(PlanejamentoEtapa1 plano, Consumer<PlanejamentoEtapa1> aoConcluir) {
        super("Etapa 1.3 - Piquetes e Integração Animal");
        this.plano = plano;
        this.piquete = plano.getPiquete();
        this.aoConcluir = aoConcluir;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarCentro(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        montarLinhas();
        setSize(960, 640);
        setLocationRelativeTo(null);
    }

    // -------------------  MONTAGEM DA TELA  -------------------
    private JPanel criarCabecalho() {
        JLabel titulo = new JLabel(String.format(PT_BR,
                "ETAPA 1.3: PIQUETES E INTEGRAÇÃO ANIMAL (Área: %,.1f m²)", piquete.getTamanhoZonaM2()));
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
        JLabel instrucao = new JLabel("Divida a zona entre as espécies (a soma deve fechar 100%) e defina a quantidade inicial de animais.");

        JPanel painel = new JPanel(new GridLayout(2, 1, 0, 2));
        painel.add(titulo);
        painel.add(instrucao);
        return painel;
    }

    private JSplitPane criarCentro() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.add(painelLinhas, BorderLayout.NORTH);
        JScrollPane scrollLinhas = new JScrollPane(topo);
        scrollLinhas.setBorder(BorderFactory.createTitledBorder("Espécies"));

        areaDetalhes.setEditable(false);
        areaDetalhes.setLineWrap(true);
        areaDetalhes.setWrapStyleWord(true);
        areaDetalhes.setMargin(new Insets(8, 8, 8, 8));
        areaDetalhes.setText("Clique em \"Info\" para ver a dica de integração agroecológica de cada espécie.");
        JScrollPane scrollDetalhes = new JScrollPane(areaDetalhes);
        scrollDetalhes.setBorder(BorderFactory.createTitledBorder("Detalhes"));

        JSplitPane divisor = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollLinhas, scrollDetalhes);
        divisor.setResizeWeight(0.65);
        return divisor;
    }

    private JPanel criarRodape() {
        rotuloTotal.setFont(rotuloTotal.getFont().deriveFont(Font.BOLD, 14f));
        JButton concluir = new JButton("Concluir");
        concluir.addActionListener(e -> concluir());
        getRootPane().setDefaultButton(concluir);

        JPanel painel = new JPanel(new BorderLayout());
        painel.add(rotuloTotal, BorderLayout.WEST);
        painel.add(concluir, BorderLayout.EAST);
        return painel;
    }

    private void montarLinhas() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;

        String[] titulos = { "Espécie", "Área mín.", "m² por animal", "% da zona", "Área do lote", "Lotação máxima", "Quantidade", "" };
        for (int col = 0; col < titulos.length; col++) {
            JLabel titulo = new JLabel(titulos[col]);
            titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
            c.gridx = col;
            c.gridy = 0;
            painelLinhas.add(titulo, c);
        }

        ArrayList<EspecieAnimal> catalogo = piquete.getEspecieAnimaisSubZona();
        for (int i = 0; i < catalogo.size(); i++) {
            EspecieAnimal especie = catalogo.get(i);
            boolean bloqueada = !piquete.getEspeciesPermitidas().contains(especie);
            LinhaEspecie linha = new LinhaEspecie(i, especie, bloqueada);
            linhas.add(linha);

            c.gridy = i + 1;
            c.gridx = 0; painelLinhas.add(linha.rotuloNome, c);
            c.gridx = 1; painelLinhas.add(new JLabel(String.format(PT_BR, "%,.1f m²", especie.getAreaMinimaM2())), c);
            c.gridx = 2; painelLinhas.add(new JLabel(String.format(PT_BR, "%,.2f m²", especie.getM2PorAnimal())), c);
            c.gridx = 3; painelLinhas.add(linha.percentual, c);
            c.gridx = 4; painelLinhas.add(linha.rotuloArea, c);
            c.gridx = 5; painelLinhas.add(linha.rotuloLotacao, c);
            c.gridx = 6; painelLinhas.add(linha.quantidade, c);
            c.gridx = 7; painelLinhas.add(linha.botaoInfo, c);
        }
        atualizarTotal();
    }

    // -------------------  TOTAL E DETALHES  -------------------
    private double somaPercentuais() {
        double total = 0;
        for (LinhaEspecie linha : linhas) {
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
            situacao = "zona totalmente dividida";
            cor = new Color(46, 125, 50);
        } else {
            situacao = String.format(PT_BR, "faltam %.1f%%", 100.0 - total);
        }
        rotuloTotal.setText(String.format(PT_BR, "Alocado: %.1f%% de 100%% (%s)", total, situacao));
        rotuloTotal.setForeground(cor);
    }

    private void mostrarDetalhes(EspecieAnimal especie, boolean bloqueada) {
        StringBuilder texto = new StringBuilder();
        texto.append(especie.getNomeEspecie()).append("\n\n");
        texto.append(String.format(PT_BR, "Área mínima do lote: %,.1f m²\nEspaço por animal: %,.2f m²\n\n",
                especie.getAreaMinimaM2(), especie.getM2PorAnimal()));
        if (bloqueada) {
            texto.append(String.format(PT_BR,
                    "Espécie bloqueada: a Zona de Animais (%,.1f m²) é menor que o mínimo exigido.\n\n",
                    piquete.getTamanhoZonaM2()));
        }
        if (especie.isExigeTanque()) {
            texto.append("Exige construção de tanque/lâmina d'água.\n\n");
        }
        texto.append("Integração agroecológica: ").append(especie.getDicaIntegracao());
        areaDetalhes.setText(texto.toString());
        areaDetalhes.setCaretPosition(0);
    }

    // -------------------  CONCLUSÃO  -------------------
    /** Valida a divisão, grava os lotes na ZonaPiqueteAnimal e fecha a janela. */
    private void concluir() {
        for (LinhaEspecie linha : linhas) {
            if (!linha.confirmarEdicao()) {
                erro("Há um valor inválido na tabela de espécies.");
                return;
            }
        }
        for (LinhaEspecie linha : linhas) {
            if (!linha.valida) {
                erro("O lote de " + linha.especie.getNomeEspecie()
                        + " não tem área suficiente para a espécie. Aumente o percentual ou use 0 para pular.");
                return;
            }
        }

        double total = somaPercentuais();
        if (total > 100.0 + 0.01) {
            erro(String.format(PT_BR, "A soma dos percentuais (%.1f%%) ultrapassa 100%%.", total));
            return;
        }
        if (total > 0 && Math.abs(total - 100.0) >= 0.01) {
            erro(String.format(PT_BR, "Ainda faltam %.1f%% da zona para alocar. A divisão precisa fechar 100%%.",
                    100.0 - total));
            return;
        }
        if (total <= 0) {
            int resposta = JOptionPane.showConfirmDialog(this,
                    "Nenhuma espécie foi escolhida. Deseja seguir sem criação animal?",
                    "Nenhuma espécie", JOptionPane.YES_NO_OPTION);
            if (resposta != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            // Zera os lotes liberados antes de reaplicar (permite tentar de novo após um erro)
            for (LinhaEspecie linha : linhas) {
                if (!linha.bloqueada) {
                    piquete.definirSubPercentualEspecie(linha.indice, 0.0);
                }
            }

            for (LinhaEspecie linha : linhas) {
                double percentual = linha.getPercentual();
                if (linha.bloqueada || percentual <= 0) continue;

                // Evita rejeição por erro de ponto flutuante quando a soma fecha em 100%
                double restante = 100.0 - piquete.getPercentualTotalAlocado();
                if (percentual > restante && percentual - restante < 0.01) {
                    percentual = restante;
                }

                piquete.definirSubPercentualEspecie(linha.indice, percentual);
                LoteAnimal lote = piquete.getTamanhoSubLotesFinais().get(linha.indice);
                lote.alterarQuantidade(linha.getQuantidade());
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            erro(ex.getMessage());
            return;
        }

        dispose();
        concluirSemTela(plano, aoConcluir);
    }

    private void erro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    // -------------------  LINHA DA TABELA  -------------------
    /** Uma linha da tabela: espécie, percentual da zona, área do lote e quantidade de animais. */
    private class LinhaEspecie {
        private final int indice;
        private final EspecieAnimal especie;
        private final boolean bloqueada;
        private final JLabel rotuloNome;
        private final JSpinner percentual = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100.0, 0.5));
        private final JLabel rotuloArea = new JLabel("—");
        private final JLabel rotuloLotacao = new JLabel("—");
        private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(0, 0, 0, 1));
        private final JButton botaoInfo = new JButton("Info");
        private boolean valida = true;

        LinhaEspecie(int indice, EspecieAnimal especie, boolean bloqueada) {
            this.indice = indice;
            this.especie = especie;
            this.bloqueada = bloqueada;
            this.rotuloNome = new JLabel(especie.getNomeEspecie());

            quantidade.setEnabled(false);
            botaoInfo.addActionListener(e -> mostrarDetalhes(especie, bloqueada));

            if (bloqueada) {
                percentual.setEnabled(false);
                rotuloNome.setForeground(corBloqueada);
                rotuloLotacao.setText("Bloqueada: zona menor que o mínimo");
                rotuloLotacao.setForeground(corBloqueada);
            } else {
                percentual.addChangeListener(e -> {
                    atualizar();
                    atualizarTotal();
                });
            }
        }

        double getPercentual() {
            if (bloqueada) return 0.0;
            double valor = ((Number) percentual.getValue()).doubleValue();
            return Math.round(valor * 100.0) / 100.0;
        }

        int getQuantidade() {
            return ((Number) quantidade.getValue()).intValue();
        }

        /** Garante que valores digitados (sem Enter) sejam lidos pelos spinners. */
        boolean confirmarEdicao() {
            if (bloqueada) return true;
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
                rotuloLotacao.setText("—");
                rotuloLotacao.setForeground(corPadrao);
                quantidade.setModel(new SpinnerNumberModel(0, 0, 0, 1));
                quantidade.setEnabled(false);
                return;
            }

            // Mesma conta do LoteAnimal, para a lotação máxima mostrada ser idêntica à validada pelo modelo
            double area = piquete.getTamanhoZonaM2() * (pct / 100.0);
            rotuloArea.setText(String.format(PT_BR, "%,.2f m²", area));

            int capacidade = especie.calcularCapacidadeMaxima(area);
            if (area < especie.getAreaMinimaM2() || capacidade < 1) {
                valida = false;
                rotuloLotacao.setText(String.format(PT_BR, "Área insuficiente (mín. %,.1f m²)", especie.getAreaMinimaM2()));
                rotuloLotacao.setForeground(Color.RED);
                quantidade.setModel(new SpinnerNumberModel(0, 0, 0, 1));
                quantidade.setEnabled(false);
                return;
            }

            valida = true;
            int anterior = ((Number) quantidade.getValue()).intValue();
            int nova = anterior < 1 ? 1 : Math.min(anterior, capacidade);
            quantidade.setModel(new SpinnerNumberModel(nova, 1, capacidade, 1));
            quantidade.setEnabled(true);
            rotuloLotacao.setText("Máx. " + capacidade + " animais");
            rotuloLotacao.setForeground(corPadrao);
        }
    }
}