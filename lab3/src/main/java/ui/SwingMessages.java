package ui;

import javax.swing.JOptionPane;
import java.awt.Component;

public class SwingMessages implements UserMessages {
    private final Component parent;

    public SwingMessages(Component parent) {
        this.parent = parent;
    }

    @Override
    public void error(String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void info(String message) {
        JOptionPane.showMessageDialog(parent, message, "Informacja", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(parent, question, "Potwierdź",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
