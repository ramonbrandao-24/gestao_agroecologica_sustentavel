package view;

import java.awt.*;
import java.io.IOException;
import java.text.ParseException;
import java.util.function.Consumer;
import javax.swing.*;
import model.Produtor;
import model.Terreno;
import model.zonas.ZonaHorta;
import model.zonas.ZonaPiqueteAnimal;
import model.zonas.ZonaSAF;
import persistence.PersistenciaCSV;

/**
 * Tela de cadastro (Etapa 1.1 do Exec): coleta os dados do produtor e da
 * propriedade, grava tudo em CSV e fecha a janela.
 * Os dados não se perdem: ficam salvos na pasta "dados/" e o Terreno criado
 * é devolvido por getTerrenoCadastrado() e pelo callback aoConcluir.
 */
public class TelaCadastro extends JFrame {
    private final JTextField campoNome = new JTextField(22);
    private final JTextField campoDocumento = new JTextField(22);
    private final JTextField campoMunicipio = new JTextField(22);
    private final JSpinner campoTamanho = new JSpinner(new SpinnerNumberModel(100.0, 1.0, 100_000_000.0, 10.0));

    private final JComboBox<String> comboObjetivo = new JComboBox<>(new String[]{
            Produtor.CONSUMO_FAMILIAR, Produtor.VENDA_REGULAR, Produtor.VENDA_ENTRESSAFRA});
    private final JComboBox<String> comboClima = new JComboBox<>(new String[]{
            Terreno.EQUATORIAL, Terreno.SEMIARIDO, Terreno.TROPICAL,
            Terreno.TROPICAL_ALTITUDE, Terreno.TROPICAL_LITORANEO, Terreno.SUBTROPICAL});
    private final JComboBox<String> comboSolo = new JComboBox<>(new String[]{
            Terreno.ARENOSO, Terreno.ARGILOSO, Terreno.PEDREGOSO, Terreno.HUMIFERO});

    private final JButton botaoSalvar = new JButton("Salvar e fechar");

    private final Consumer<PlanejamentoEtapa1> aoConcluir;
    private Terreno terrenoCadastrado;

    public TelaCadastro() {
        this(null);
    }

    /** @param aoConcluir chamado ao final da etapa da horta, com o PlanejamentoEtapa1 (terreno, horta, SAF e piquetes) preenchido (pode ser null). */
    public TelaCadastro(Consumer<PlanejamentoEtapa1> aoConcluir) {
        super("Primeiro Acesso - Cadastro do Produtor");
        this.aoConcluir = aoConcluir;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(criarFormulario(), BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        botaoSalvar.addActionListener(e -> salvar());
        getRootPane().setDefaultButton(botaoSalvar);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    // -------------------  MONTAGEM DA TELA  -------------------
    private JPanel criarFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        int linha = 0;
        linha = secao(painel, c, linha, "Dados Pessoais");
        linha = campo(painel, c, linha, "Nome Produtor(a):", campoNome);
        linha = campo(painel, c, linha, "Documento:", campoDocumento);
        linha = campo(painel, c, linha, "Objetivo da produção:", comboObjetivo);
        linha = secao(painel, c, linha, "Dados da Propriedade");
        linha = campo(painel, c, linha, "Localidade (opcional):", campoMunicipio);
        linha = campo(painel, c, linha, "Área Total (m²):", campoTamanho);
        linha = campo(painel, c, linha, "Clima predominante:", comboClima);
        campo(painel, c, linha, "Solo predominante:", comboSolo);
        return painel;
    }

    private int secao(JPanel painel, GridBagConstraints c, int linha, String titulo) {
        JLabel rotulo = new JLabel(titulo);
        rotulo.setFont(rotulo.getFont().deriveFont(Font.BOLD, 14f));
        c.gridy = linha; c.gridx = 0; c.gridwidth = 2; c.weightx = 1;
        painel.add(rotulo, c);
        c.gridwidth = 1;
        return linha + 1;
    }

    private int campo(JPanel painel, GridBagConstraints c, int linha, String rotulo, JComponent campo) {
        c.gridy = linha;
        c.gridx = 0; c.weightx = 0;
        painel.add(new JLabel(rotulo), c);
        c.gridx = 1; c.weightx = 1;
        painel.add(campo, c);
        return linha + 1;
    }

    private JPanel criarBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> dispose());
        painel.add(cancelar);
        painel.add(botaoSalvar);
        return painel;
    }

    // -------------------  SALVAR  -------------------
    private void salvar() {
        // Garante que o valor digitado no spinner seja lido (mesmo sem pressionar Enter)
        try {
            campoTamanho.commitEdit();
        } catch (ParseException ex) {
            erro("Informe um valor numérico válido para a área total.");
            return;
        }

        String nome = limpar(campoNome.getText());
        String documento = limpar(campoDocumento.getText());
        double tamanho = ((Number) campoTamanho.getValue()).doubleValue();

        if (nome.isEmpty() || documento.isEmpty()) {
            erro("Preencha o nome e o documento do produtor.");
            return;
        }
        if (tamanho <= 0) {
            erro("A área total deve ser maior que zero.");
            return;
        }

        Produtor produtor = new Produtor(nome, documento, (String) comboObjetivo.getSelectedItem());
        Terreno terreno = new Terreno(
                produtor,
                limpar(campoMunicipio.getText()),
                tamanho,
                (String) comboClima.getSelectedItem(),
                (String) comboSolo.getSelectedItem()
        );

        try {
            // As zonas são criadas a partir do Terreno; os sub-planos (horta, SAF, animais) ainda estão vazios
            PersistenciaCSV.salvarPlanejamentoCompleto(
                    terreno,
                    new ZonaHorta(terreno),
                    new ZonaSAF(terreno),
                    new ZonaPiqueteAnimal(terreno)
            );
        } catch (IOException ex) {
            erro("Erro ao salvar os dados: " + ex.getMessage());
            return; // mantém a janela aberta para não perder o que foi digitado
        }

        this.terrenoCadastrado = terreno;
        dispose();
        // Etapa 1.2: abre a tela com as informações das 5 zonas; o callback roda ao clicar em "Continuar"
        new TelaInfos(terreno, aoConcluir).setVisible(true);
    }

    /** Remove espaços extras e o separador ';' / quebras de linha, que corromperiam o CSV. */
    private String limpar(String texto) {
        return texto == null ? "" : texto.replace(";", " ").replaceAll("[\\r\\n]+", " ").trim();
    }

    private void erro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    /** Terreno criado após salvar com sucesso; null se a janela foi cancelada. */
    public Terreno getTerrenoCadastrado() {
        return terrenoCadastrado;
    }
}