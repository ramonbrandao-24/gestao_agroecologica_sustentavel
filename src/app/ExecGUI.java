package app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.TelaCadastro;

public class ExecGUI {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorada) { }

        SwingUtilities.invokeLater(() ->
                new TelaCadastro(terreno -> {
                    // próximas telas (Etapa 1.2 em diante)
                }).setVisible(true)
        );
    }
}