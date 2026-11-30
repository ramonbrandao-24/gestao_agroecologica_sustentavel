package view;

import java.awt.*;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.text.html.HTMLEditorKit;
import model.Terreno;
import model.zonas.*;

/**
 * ETAPA 1.2: CONHECENDO E DEFININDO AS 5 ZONAS AGROECOLÓGICAS.
 * Mostra ao produtor, para cada zona, o percentual e a área sugeridos para o
 * terreno e a explicação educativa (o que é, para que serve e importância).
 */
public class TelaInfos extends JFrame {
    private final Terreno terreno;
    private final Consumer<Terreno> aoContinuar;

    public TelaInfos(Terreno terreno) {
        this(terreno, null);
    }

    /** @param aoContinuar chamado ao clicar em "Continuar", com o mesmo Terreno (pode ser null). */
    public TelaInfos(Terreno terreno, Consumer<Terreno> aoContinuar) {
        super("Etapa 1.2 - Entenda as 5 Zonas Agroecológicas");
        this.terreno = terreno;
        this.aoContinuar = aoContinuar;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarConteudo(), BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        setSize(720, 640);
        setLocationRelativeTo(null);
    }

    // -------------------  MONTAGEM DA TELA  -------------------
    private JComponent criarCabecalho() {
        JLabel titulo = new JLabel("<html><b>ENTENDA AS 5 ZONAS AGROECOLÓGICAS DO SEU TERRENO</b><br>"
                + terreno.getProdutor().getNomeCompleto() + " — " + terreno.getMunicipio() + "</html>");
        titulo.setFont(titulo.getFont().deriveFont(14f));
        return titulo;
    }

    private JScrollPane criarConteudo() {
        JEditorPane painel = new JEditorPane();
        painel.setEditable(false);
        HTMLEditorKit kit = new HTMLEditorKit();
        painel.setEditorKit(kit);
        painel.setText(montarHtml());
        painel.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(painel);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel criarBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton continuar = new JButton("Continuar");
        continuar.addActionListener(e -> {
            dispose();
            if (aoContinuar != null) {
                aoContinuar.accept(terreno);
            }
        });
        painel.add(continuar);
        getRootPane().setDefaultButton(continuar);
        return painel;
    }

    // -------------------  CONTEÚDO DAS ZONAS  -------------------
    private String montarHtml() {
        Locale ptBR = Locale.of("pt", "BR");
        ZonaAgroecologica[] zonas = {
                new ZonaHorta(terreno),
                new ZonaSAF(terreno),
                new ZonaPiqueteAnimal(terreno),
                new ZonaCiclagem(terreno),
                new ZonaPreservacao(terreno)
        };

        Color cor = UIManager.getColor("Label.foreground");
        String corTexto = String.format("#%02x%02x%02x", cor.getRed(), cor.getGreen(), cor.getBlue());
        Font fonte = UIManager.getFont("Label.font");

        StringBuilder html = new StringBuilder();
        html.append("<html><body style=\"font-family:").append(fonte.getFamily())
                .append("; font-size:").append(fonte.getSize())
                .append("pt; color:").append(corTexto).append("; margin:8px;\">");

        for (int i = 0; i < zonas.length; i++) {
            ZonaAgroecologica z = zonas[i];
            html.append("<h3>").append(i + 1).append(". ").append(escapar(z.getTituloZona()))
                    .append(String.format(ptBR, " — %.1f%% (%,.1f m²)", z.getTamanhoZonaPercentual(), z.getTamanhoZonaM2()))
                    .append("</h3>");

            if (z.getTamanhoZonaPercentual() <= 0) {
                html.append("<p><i>Zona não sugerida para o porte deste terreno (0%).</i></p>");
            }

            html.append("<ul>");
            for (String linha : z.getDescricaoZona().split("\n")) {
                String limpa = linha.replace("• ", "");
                String[] partes = limpa.split(": ", 2);
                if (partes.length == 2) {
                    html.append("<li><b>").append(escapar(partes[0])).append(":</b> ")
                            .append(escapar(partes[1])).append("</li>");
                } else {
                    html.append("<li>").append(escapar(limpa)).append("</li>");
                }
            }
            html.append("</ul><hr>");
        }
        html.append("</body></html>");
        return html.toString();
    }

    private String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}