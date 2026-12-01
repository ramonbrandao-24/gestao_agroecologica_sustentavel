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
                new TelaCadastro((terreno, horta) -> {
                }).setVisible(true));
    }
}