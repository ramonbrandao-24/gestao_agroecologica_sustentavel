package view;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.SubZonaPlantio;
import model.Terreno;
import model.animais.LoteAnimal;
import model.zonas.*;
import persistence.GeradorCartilhaService;
import persistence.PersistenciaCSV;

/**
 * ETAPA 1.5 (conclusão) e janela principal (Home).
 * concluirEtapa1 grava o planejamento em CSV e abre esta janela, que resume as zonas,
 * as plantações (Horta e SAF) e os animais, e baixa o Plano Agroecológico.
 * Nos acessos seguintes, a Home é aberta direto com os dados carregados dos CSV.
 */
public class TelaHome extends JFrame {
    private static final Locale PT_BR = Locale.of("pt", "BR");

    private final PlanejamentoEtapa1 plano;
    private final JButton botaoPlano = new JButton("Baixar Plano Agroecológico");
    private final JLabel rotuloStatus = new JLabel(" ");

    // -------------------  ETAPA 1.5: CONCLUSÃO, CSV E DOWNLOAD  -------------------
    /** Grava o planejamento em CSV (repetindo se o produtor pedir), abre a Home e já baixa o plano. */
    public static void concluirEtapa1(PlanejamentoEtapa1 plano) {
        while (true) {
            try {
                PersistenciaCSV.salvarPlanejamentoCompleto(plano.getTerreno(), plano.getHorta(), plano.getSaf(), plano.getPiquete());
                break;
            } catch (IOException ex) {
                int resposta = JOptionPane.showConfirmDialog(null,
                        "Não foi possível salvar o planejamento:\n" + ex.getMessage()
                                + "\n\nTentar novamente? (Se cancelar, o planejamento será perdido.)",
                        "Erro ao salvar", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
                if (resposta != JOptionPane.YES_OPTION) {
                    return;
                }
            }
        }
        TelaHome home = new TelaHome(plano);
        home.setVisible(true);
        home.baixarPlano();
    }

    public TelaHome(PlanejamentoEtapa1 plano) {
        super("Gestão Agroecológica e Sustentável - Home");
        this.plano = plano;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarAbas(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        setSize(820, 580);
        setLocationRelativeTo(null);
    }

    // -------------------  MONTAGEM DA TELA  -------------------
    private JPanel criarCabecalho() {
        Terreno terreno = plano.getTerreno();
        JLabel titulo = new JLabel("Bem-vindo(a), " + terreno.getProdutor().getNomeCompleto() + "!");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        JLabel local = new JLabel(String.format(PT_BR, "%s | %,.1f m² | Objetivo: %s",
                terreno.getMunicipio(), terreno.getTamanhoTerreno(), terreno.getProdutor().getObjetivoTerreno()));
        JLabel clima = new JLabel("Clima: " + terreno.getClimaRegiao() + " | Solo: " + terreno.getTipoSolo());

        JPanel painel = new JPanel(new GridLayout(3, 1, 0, 2));
        painel.add(titulo);
        painel.add(local);
        painel.add(clima);
        return painel;
    }

    private JTabbedPane criarAbas() {
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Zonas", criarAbaZonas());
        abas.addTab("Plantações", criarAbaPlantacoes());
        abas.addTab("Animais", criarAbaAnimais());
        return abas;
    }

    private JComponent criarAbaZonas() {
        Terreno terreno = plano.getTerreno();
        ZonaAgroecologica[] zonas = {
                plano.getHorta(), plano.getSaf(), plano.getPiquete(),
                new ZonaCiclagem(terreno), new ZonaPreservacao(terreno)
        };
        List<Object[]> linhas = new ArrayList<>();
        for (int i = 0; i < zonas.length; i++) {
            ZonaAgroecologica zona = zonas[i];
            linhas.add(new Object[]{
                    (i + 1) + ". " + zona.getTituloZona(),
                    String.format(PT_BR, "%.1f%%", zona.getTamanhoZonaPercentual()),
                    String.format(PT_BR, "%,.1f", zona.getTamanhoZonaM2()),
                    zona.getTamanhoZonaPercentual() > 0 ? "Ativa" : "Inativa"
            });
        }
        return criarTabela("", new String[]{"Zona", "% do terreno", "Área (m²)", "Situação"}, linhas);
    }

    private JComponent criarAbaPlantacoes() {
        List<Object[]> linhas = new ArrayList<>();
        adicionarSubZonas(linhas, "Horta", plano.getHorta().getSubZonasHorta());
        adicionarSubZonas(linhas, "SAF", plano.getSaf().getSubZonasSAF());
        return criarTabela("Nenhuma plantação cadastrada.",
                new String[]{"Zona", "Cultura principal", "% da zona", "Área (m²)", "Plantas", "Consórcio"}, linhas);
    }

    private void adicionarSubZonas(List<Object[]> linhas, String zona, List<SubZonaPlantio> subZonas) {
        for (SubZonaPlantio sub : subZonas) {
            StringBuilder consorcio = new StringBuilder();
            for (int i = 0; i < sub.getCulturasConsorciadasCanteiro().size(); i++) {
                if (i > 0) consorcio.append(", ");
                consorcio.append(sub.getCulturasConsorciadasCanteiro().get(i).getNomePlanta())
                        .append(" (").append(sub.getQuantidadesConsorciadas().get(i)).append(")");
            }
            linhas.add(new Object[]{
                    zona,
                    sub.getCulturaPrincipalCanteiro().getNomePlanta(),
                    String.format(PT_BR, "%.1f%%", sub.getSubPercentualZonaPlantasCanteiro()),
                    String.format(PT_BR, "%,.1f", sub.getAreaDestinadaZonaPlantasCanteiroM2()),
                    sub.getQuantidadeAtualPlantasCanteiro() + " de " + sub.getQuantidadeMaximaPlantasCanteiro(),
                    consorcio.length() == 0 ? "—" : consorcio.toString()
            });
        }
    }

    private JComponent criarAbaAnimais() {
        List<Object[]> linhas = new ArrayList<>();
        for (LoteAnimal lote : plano.getPiquete().getTamanhoSubLotesFinais()) {
            if (lote.getSubPercentualZona() <= 0) continue;
            linhas.add(new Object[]{
                    lote.getEspecie().getNomeEspecie(),
                    String.format(PT_BR, "%.1f%%", lote.getSubPercentualZona()),
                    String.format(PT_BR, "%,.1f", lote.getAreaDestinadaM2()),
                    lote.getQuantidadeAtual() + " de " + lote.getCapacidadeMaxima()
            });
        }
        return criarTabela("Nenhuma criação animal cadastrada.",
                new String[]{"Espécie", "% da zona", "Área (m²)", "Animais"}, linhas);
    }

    /** Tabela somente leitura; sem linhas, mostra a mensagem em seu lugar. */
    private JComponent criarTabela(String mensagemVazia, String[] colunas, List<Object[]> linhas) {
        if (linhas.isEmpty() && !mensagemVazia.isEmpty()) {
            return new JLabel(mensagemVazia, SwingConstants.CENTER);
        }
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        linhas.forEach(modelo::addRow);

        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(26);
        tabela.setFillsViewportHeight(true);
        return new JScrollPane(tabela);
    }

    private JPanel criarRodape() {
        botaoPlano.addActionListener(e -> baixarPlano());
        JPanel painel = new JPanel(new BorderLayout(10, 0));
        painel.add(rotuloStatus, BorderLayout.CENTER);
        painel.add(botaoPlano, BorderLayout.EAST);
        return painel;
    }

    // -------------------  DOWNLOAD DO PLANO  -------------------
    /** Gera o Plano Agroecológico em segundo plano (pode chamar o navegador) e o abre ao terminar. */
    private void baixarPlano() {
        Terreno terreno = plano.getTerreno();
        ZonaCiclagem ciclagem = new ZonaCiclagem(terreno);
        ZonaPreservacao preservacao = new ZonaPreservacao(terreno);

        botaoPlano.setEnabled(false);
        rotuloStatus.setText("Gerando seu Plano Agroecológico...");

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return GeradorCartilhaService.gerarCartilhaPersonalizada(
                        terreno, plano.getHorta(), plano.getSaf(), plano.getPiquete(), ciclagem, preservacao);
            }

            @Override
            protected void done() {
                botaoPlano.setEnabled(true);
                try {
                    File arquivo = new File(get());
                    rotuloStatus.setText("Plano salvo em: " + arquivo.getAbsolutePath());
                    if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                        Desktop.getDesktop().open(arquivo);
                    }
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    if (rotuloStatus.getText().startsWith("Plano salvo")) {
                        rotuloStatus.setText(rotuloStatus.getText() + " (abra o arquivo manualmente)");
                    } else {
                        rotuloStatus.setText("Não foi possível gerar o plano: " + causa.getMessage());
                    }
                }
            }
        }.execute();
    }
}
