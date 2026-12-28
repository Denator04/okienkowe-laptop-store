package ui;

import exceptions.StoreException;
import facade.StoreFacade;
import model.Branch;
import model.Laptop;
import model.Rating;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class ClientPanel extends StorePanel {
    public ClientPanel(StoreFacade facade) {
        super(facade);
    }

    @Override
    protected void addBranchButtons(JPanel panel) {
        panel.add(button("Oceń oddział", this::showRatingForm));
    }

    @Override
    protected void addLaptopButtons(JPanel panel) {
        panel.add(button("Zarezerwuj", this::reserve));
        panel.add(button("Poproś o kontakt", this::showContactForm));
    }

    public boolean reserve() {
        Laptop laptop = selectedLaptop();
        if (laptop == null) {
            messages.error("Błąd", "Zaznacz laptop do rezerwacji");
            return false;
        }
        try {
            facade.reserveLaptop(selectedBranch(), laptop);
            refreshAll();
            messages.info("Zarezerwowano: " + laptop.getBrand() + " " + laptop.getModel());
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    private void showContactForm() {
        Laptop laptop = selectedLaptop();
        if (laptop == null) {
            messages.error("Błąd", "Zaznacz laptop, o który chcesz zapytać");
            return;
        }
        JTextField name = new JTextField();
        JTextField contact = new JTextField();
        JTextArea message = new JTextArea(4, 25);

        JPanel fields = new JPanel(new GridLayout(0, 2, 5, 5));
        fields.add(new JLabel("Imię:"));
        fields.add(name);
        fields.add(new JLabel("Telefon / e-mail:"));
        fields.add(contact);
        JPanel form = new JPanel(new BorderLayout(5, 5));
        form.add(fields, BorderLayout.NORTH);
        form.add(new JScrollPane(message), BorderLayout.CENTER);

        if (JOptionPane.showConfirmDialog(this, form,
                "Kontakt w sprawie: " + laptop.getBrand() + " " + laptop.getModel(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            requestContact(name.getText(), contact.getText(), message.getText());
        }
    }

    public boolean requestContact(String name, String contact, String message) {
        try {
            facade.requestContact(selectedBranch(), selectedLaptop(), name, contact, message);
            messages.info("Dziękujemy! Pracownik sklepu skontaktuje się z Tobą.");
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    private void showRatingForm() {
        Branch branch = selectedBranch();
        if (branch == null) {
            messages.error("Błąd", "Zaznacz oddział, który chcesz ocenić");
            return;
        }
        Integer[] scores = new Integer[Rating.MAX - Rating.MIN + 1];
        for (int i = 0; i < scores.length; i++) {
            scores[i] = Rating.MAX - i;
        }
        JComboBox<Integer> score = new JComboBox<>(scores);
        JTextArea comment = new JTextArea(4, 25);

        JPanel fields = new JPanel(new GridLayout(0, 2, 5, 5));
        fields.add(new JLabel("Ocena (0–5):"));
        fields.add(score);
        JPanel form = new JPanel(new BorderLayout(5, 5));
        form.add(fields, BorderLayout.NORTH);
        form.add(new JLabel("Komentarz (opcjonalnie):"), BorderLayout.CENTER);
        form.add(new JScrollPane(comment), BorderLayout.SOUTH);

        if (JOptionPane.showConfirmDialog(this, form, "Oceń oddział " + branch.getBranchName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            rateBranch((Integer) score.getSelectedItem(), comment.getText());
        }
    }

    public boolean rateBranch(int score, String comment) {
        try {
            facade.rateBranch(selectedBranch(), score, comment);
            refreshAll();
            messages.info("Dziękujemy za ocenę!");
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }
}
