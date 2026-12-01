package view;

import java.awt.*;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.*;
import model.Terreno;
import model.zonas.*;

/**
 * ETAPA 1.2: CONHECENDO E DEFININDO AS 5 ZONAS AGROECOLÓGICAS.
 * Mostra ao produtor, uma zona por aba, o percentual e a área sugeridos para o
 * terreno e a explicação educativa (o que é, para que serve e importância).
 * Ao clicar em "Continuar", fecha esta janela e abre a TelaHortaBiointensiva.
 */
public class TelaInfos extends JFrame {
    private static final Locale PT_BR = Locale.of("pt", "BR");

    private final Terreno terreno;
    private final Consumer<PlanejamentoEtapa1> aoConcluir;

    public TelaInfos(Terreno terreno) {
        this(terreno, null);
    }

    /** @param aoConcluir repassado à etapa da horta; chamado quando ela terminar (pode ser null). */
    public TelaInfos(Terreno terreno, Consumer<PlanejamentoEtapa1> aoConcluir) {
        super("Etapa 1.2 - Entenda as 5 Zonas Agroecológicas");
        this.terreno = terreno;
        this.aoConcluir = aoConcluir;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarAbas(), BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        setSize(720, 560);
        setLocationRelativeTo(null);
    }

    // -------------------  MONTAGEM DA TELA  -------------------
    private JPanel criarCabecalho() {
        JLabel titulo = new JLabel("ENTENDA AS 5 ZONAS AGROECOLÓGICAS DO SEU TERRENO");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
        JLabel subtitulo = new JLabel(terreno.getProdutor().getNomeCompleto() + " — " + terreno.getMunicipio());

        JPanel painel = new JPanel(new GridLayout(2, 1, 0, 2));
        painel.add(titulo);
        painel.add(subtitulo);
        return painel;
    }

    private JTabbedPane criarAbas() {
        ZonaAgroecologica[] zonas = {
                new ZonaHorta(terreno),
                new ZonaSAF(terreno),
                new ZonaPiqueteAnimal(terreno),
                new ZonaCiclagem(terreno),
                new ZonaPreservacao(terreno)
        };
        String[] abreviacoes = { "1. Horta", "2. SAF", "3. Animais", "4. Ciclagem", "5. Preservação" };

        JTabbedPane abas = new JTabbedPane();
        for (int i = 0; i < zonas.length; i++) {
            abas.addTab(abreviacoes[i], criarPainelZona(i + 1, zonas[i]));
        }
        return abas;
    }

    private JPanel criarPainelZona(int numero, ZonaAgroecologica zona) {
        JLabel titulo = new JLabel(numero + ". " + zona.getTituloZona());
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
        JLabel medidas = new JLabel(String.format(PT_BR, "%.1f%% do terreno (%,.1f m²)",
                zona.getTamanhoZonaPercentual(), zona.getTamanhoZonaM2()));

        JPanel cabecalho = new JPanel(new GridLayout(2, 1, 0, 2));
        cabecalho.add(titulo);
        cabecalho.add(medidas);

        StringBuilder texto = new StringBuilder();
        if (zona.getTamanhoZonaPercentual() <= 0) {
            texto.append("Zona não sugerida para o porte deste terreno (0%).\n\n");
        }
        for (String linha : zona.getDescricaoZona().split("\n")) {
            texto.append(linha.replace("• ", "")).append("\n\n");
        }

        JTextArea area = new JTextArea(texto.toString().trim());
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(area.getFont().deriveFont(14f));
        area.setMargin(new Insets(8, 8, 8, 8));
        area.setCaretPosition(0);

        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.add(cabecalho, BorderLayout.NORTH);
        painel.add(new JScrollPane(area), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton continuar = new JButton("Continuar");
        continuar.addActionListener(e -> {
            dispose();
            TelaHortaBiointensiva.abrir(terreno, aoConcluir);
        });
        painel.add(continuar);
        getRootPane().setDefaultButton(continuar);
        return painel;
    }
}