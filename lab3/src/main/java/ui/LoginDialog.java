package ui;

import exceptions.AuthenticationException;
import facade.Role;
import facade.StoreFacade;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginDialog extends JDialog {
    private final StoreFacade facade;
    private final JTextField userField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private Role role;

    public LoginDialog(StoreFacade facade) {
        super((java.awt.Frame) null, "Logowanie – sieć sklepów z laptopami", true);
        this.facade = facade;

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        panel.add(new JLabel("Login:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        panel.add(userField, c);

        c.gridx = 0; c.gridy = 1; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        panel.add(new JLabel("Hasło:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        panel.add(passwordField, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        panel.add(new JLabel("<html><i>admin / admin – pracownik, klient / klient – klient</i></html>"), c);

        JButton login = new JButton("Zaloguj");
        JButton cancel = new JButton("Anuluj");
        JPanel buttons = new JPanel();
        buttons.add(login);
        buttons.add(cancel);
        c.gridy = 3; c.anchor = GridBagConstraints.CENTER; c.fill = GridBagConstraints.NONE;
        panel.add(buttons, c);

        login.addActionListener(e -> tryLogin());
        passwordField.addActionListener(e -> tryLogin());
        cancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(login);

        setContentPane(panel);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void tryLogin() {
        try {
            role = facade.login(userField.getText().trim(), new String(passwordField.getPassword()));
            dispose();
        } catch (AuthenticationException e) {
            new SwingMessages(this).error(e);
            passwordField.setText("");
        }
    }

    public Role showDialog() {
        setVisible(true);
        return role;
    }
}
