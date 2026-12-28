package ui;

import facade.Role;
import facade.StoreFacade;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;

public class MainFrame extends JFrame {
    public MainFrame(StoreFacade facade, Role role) {
        super("Sieć sklepów z laptopami – " + role);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        StorePanel panel = role == Role.ADMIN ? new AdminPanel(facade) : new ClientPanel(facade);
        setContentPane(panel);

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(panel.createFileMenu());
        JMenu menu = new JMenu("Konto");
        JMenuItem logout = new JMenuItem("Wyloguj");
        logout.addActionListener(e -> {
            dispose();
            showLogin(facade);
        });
        menu.add(logout);
        menuBar.add(menu);
        setJMenuBar(menuBar);

        setSize(1300, 700);
        setLocationRelativeTo(null);
    }

    public static void showLogin(StoreFacade facade) {
        Role role = new LoginDialog(facade).showDialog();
        if (role == null) {
            System.exit(0);
        }
        new MainFrame(facade, role).setVisible(true);
    }
}
