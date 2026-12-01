package app;

import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import model.Terreno;
import persistence.PersistenciaCSV;
import view.PlanejamentoEtapa1;
import view.TelaCadastro;
import view.TelaHome;

public class ExecGUI {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorada) { }

        SwingUtilities.invokeLater(ExecGUI::iniciar);
    }

    /** Conta já cadastrada (CSV em "dados/") vai direto à Home; senão, inicia o Primeiro Acesso. */
    private static void iniciar() {
        if (!PersistenciaCSV.existeCadastroSalvo()) {
            abrirCadastro();
            return;
        }
        try {
            TelaHome home = new TelaHome(carregarPlanejamento());
            home.setVisible(true);
        } catch (IOException ex) {
            int resposta = JOptionPane.showConfirmDialog(null,
                    "Não foi possível ler o cadastro salvo:\n" + ex.getMessage()
                            + "\n\nIniciar um novo cadastro? Ele substituirá os dados salvos ao ser concluído.",
                    "Cadastro ilegível", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
            if (resposta == JOptionPane.YES_OPTION) {
                abrirCadastro();
            }
        }
    }

    private static void abrirCadastro() {
        new TelaCadastro(TelaHome::concluirEtapa1).setVisible(true);
    }

    private static PlanejamentoEtapa1 carregarPlanejamento() throws IOException {
        Terreno terreno = PersistenciaCSV.carregarTerreno();
        if (terreno == null) {
            throw new IOException("O arquivo propriedade.csv está vazio.");
        }
        PlanejamentoEtapa1 plano = new PlanejamentoEtapa1(terreno);
        plano.setHorta(PersistenciaCSV.carregarHorta(terreno));
        plano.setSaf(PersistenciaCSV.carregarSAF(terreno));
        plano.setPiquete(PersistenciaCSV.carregarPiquete(terreno));
        return plano;
    }
}
