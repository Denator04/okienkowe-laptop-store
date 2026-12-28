package ui;

import exceptions.StoreException;
import facade.StoreFacade;
import model.Branch;
import model.ContactRequest;
import model.Laptop;
import model.LaptopCondition;
import model.Rating;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.List;

public class AdminPanel extends StorePanel {
    private JButton contactButton;

    public AdminPanel(StoreFacade facade) {
        super(facade);
    }

    @Override
    protected void addBranchButtons(JPanel panel) {
        panel.add(button("Dodaj oddział", this::showAddBranchForm));
        panel.add(button("Usuń oddział", this::removeBranch));
        panel.add(button("Oceny oddziału", this::showRatings));
    }

    @Override
    protected void addFileMenuItems(JMenu menu) {
        menu.add(menuItem("Import CSV do wybranego oddziału…", this::showImportCsv));
        menu.addSeparator();
        menu.add(menuItem("Zapisz stan do pliku binarnego…", this::showSaveBinary));
        menu.add(menuItem("Wczytaj stan z pliku binarnego…", this::showLoadBinary));
    }

    @Override
    protected void addLaptopButtons(JPanel panel) {
        panel.add(button("Dodaj laptop", this::showAddLaptopForm));
        panel.add(button("Usuń laptop", this::removeLaptop));
        panel.add(button("Zmień stan", this::showChangeConditionForm));
        panel.add(button("Zmień cenę", this::showChangePriceForm));
        contactButton = button("", this::showContactRequests);
        updateContactButton();
        panel.add(contactButton);
    }

    public void updateContactButton() {
        try {
            contactButton.setText("Prośby o kontakt (" + facade.countContactRequests() + ")");
        } catch (StoreException e) {
            contactButton.setText("Prośby o kontakt (?)");
        }
    }

    public JButton getContactButton() {
        return contactButton;
    }

    private void showAddBranchForm() {
        JTextField name = new JTextField();
        JTextField capacity = new JTextField("5");
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Nazwa:"));
        form.add(name);
        form.add(new JLabel("Pojemność:"));
        form.add(capacity);

        if (JOptionPane.showConfirmDialog(this, form, "Dodaj oddział",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            addBranch(name.getText(), capacity.getText());
        }
    }

    public boolean addBranch(String name, String capacity) {
        try {
            Branch branch = facade.addBranch(name, InputParser.parseInt(capacity, "Pojemność"));
            refreshBranches();
            branchTable.selectItem(branch);
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    public boolean removeBranch() {
        Branch branch = selectedBranch();
        if (branch == null) {
            messages.error("Błąd", "Zaznacz oddział do usunięcia");
            return false;
        }
        if (!messages.confirm("Usunąć oddział " + branch.getBranchName()
                + " razem z " + branch.getLaptopCount() + " laptopami?")) {
            return false;
        }
        try {
            facade.removeBranch(branch);
            branchTable.clearSelection();
            refreshBranches();
            refreshLaptops();
            updateContactButton();
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    private void showAddLaptopForm() {
        Branch branch = selectedBranch();
        if (branch == null) {
            messages.error("Błąd", "Najpierw zaznacz oddział");
            return;
        }
        JTextField brand = new JTextField();
        JTextField model = new JTextField();
        JComboBox<LaptopCondition> condition = new JComboBox<>(LaptopCondition.values());
        JTextField year = new JTextField("2020");
        JTextField price = new JTextField();
        JTextField ram = new JTextField("8");
        JTextField cpu = new JTextField();
        JTextField battery = new JTextField("80");
        JTextField serial = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Marka:"));       form.add(brand);
        form.add(new JLabel("Model:"));       form.add(model);
        form.add(new JLabel("Stan:"));        form.add(condition);
        form.add(new JLabel("Rok:"));         form.add(year);
        form.add(new JLabel("Cena [zł]:"));   form.add(price);
        form.add(new JLabel("RAM [GB]:"));    form.add(ram);
        form.add(new JLabel("Procesor:"));    form.add(cpu);
        form.add(new JLabel("Bateria [%]:")); form.add(battery);
        form.add(new JLabel("Nr seryjny:"));  form.add(serial);

        if (JOptionPane.showConfirmDialog(this, form, "Dodaj laptop do: " + branch.getBranchName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            addLaptop(brand.getText(), model.getText(), (LaptopCondition) condition.getSelectedItem(),
                    year.getText(), price.getText(), ram.getText(), cpu.getText(),
                    battery.getText(), serial.getText());
        }
    }

    public boolean addLaptop(String brand, String model, LaptopCondition condition, String year,
                             String price, String ram, String cpu, String battery, String serial) {
        try {
            Laptop laptop = facade.addLaptop(selectedBranch(), model, brand, condition,
                    InputParser.parseInt(year, "Rok"),
                    InputParser.parsePrice(price),
                    InputParser.parseInt(ram, "RAM"),
                    cpu,
                    InputParser.parseInt(battery, "Bateria"),
                    serial);
            refreshAll();
            laptopTable.selectItem(laptop);
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    public boolean removeLaptop() {
        Laptop laptop = selectedLaptop();
        if (laptop == null) {
            messages.error("Błąd", "Zaznacz laptop do usunięcia");
            return false;
        }
        try {
            facade.removeLaptop(selectedBranch(), laptop);
            laptopTable.clearSelection();
            refreshAll();
            updateContactButton();
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    private void showChangeConditionForm() {
        Laptop laptop = selectedLaptop();
        if (laptop == null) {
            messages.error("Błąd", "Zaznacz laptop");
            return;
        }
        Object choice = JOptionPane.showInputDialog(this, "Nowy stan dla " + laptop.getModel() + ":",
                "Zmień stan", JOptionPane.QUESTION_MESSAGE, null,
                LaptopCondition.values(), laptop.getCondition());
        if (choice != null) {
            changeCondition((LaptopCondition) choice);
        }
    }

    public boolean changeCondition(LaptopCondition condition) {
        try {
            facade.changeCondition(selectedBranch(), selectedLaptop(), condition);
            refreshAll();
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    private void showChangePriceForm() {
        Laptop laptop = selectedLaptop();
        if (laptop == null) {
            messages.error("Błąd", "Zaznacz laptop");
            return;
        }
        String text = JOptionPane.showInputDialog(this, "Nowa cena dla " + laptop.getModel() + " [zł]:",
                String.valueOf(laptop.getPrice()));
        if (text != null) {
            changePrice(text);
        }
    }

    public boolean changePrice(String price) {
        try {
            facade.changePrice(selectedBranch(), selectedLaptop(), InputParser.parsePrice(price));
            refreshAll();
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    private void showContactRequests() {
        List<ContactRequest> requests;
        try {
            requests = facade.getContactRequests();
        } catch (StoreException e) {
            messages.error(e);
            return;
        }
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Prośby o kontakt od klientów");
        dialog.setModal(true);

        GenericTable<ContactRequest> table = new GenericTable<>(TableColumns.contactRequests(), requests);

        JButton close = new JButton("Oznacz jako załatwioną");
        close.addActionListener(e -> {
            ContactRequest request = table.getSelectedItem();
            if (request != null) {
                try {
                    facade.closeContactRequest(request);
                    table.setItems(facade.getContactRequests());
                } catch (StoreException ex) {
                    messages.error(ex);
                }
                updateContactButton();
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(close);

        dialog.setLayout(new BorderLayout());
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setSize(800, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showRatings() {
        Branch branch = selectedBranch();
        if (branch == null) {
            messages.error("Błąd", "Najpierw zaznacz oddział");
            return;
        }
        List<Rating> ratings;
        try {
            ratings = facade.getRatings(branch);
        } catch (StoreException e) {
            messages.error(e);
            return;
        }
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Oceny oddziału " + branch.getBranchName() + " – średnia: "
                        + TableColumns.formatAverage(branch.getRatingAverage()));
        dialog.setModal(true);
        dialog.add(new JScrollPane(new GenericTable<>(TableColumns.ratings(), ratings)));
        dialog.setSize(600, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showImportCsv() {
        Branch branch = selectedBranch();
        if (branch == null) {
            messages.error("Błąd", "Najpierw zaznacz oddział");
            return;
        }
        Path file = chooseFile(false, null, "Pliki CSV", "csv");
        if (file != null && messages.confirm("Laptopy z pliku zastąpią wszystkie laptopy oddziału "
                + branch.getBranchName() + ". Kontynuować?")) {
            importCsv(file);
        }
    }

    public boolean importCsv(Path file) {
        try {
            int count = facade.importCsv(selectedBranch(), file);
            refreshAll();
            updateContactButton();
            messages.info("Wczytano " + count + " laptopów z pliku " + file.getFileName());
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    private void showSaveBinary() {
        Path file = chooseFile(true, "sklep.bin", "Zapis stanu (*.bin)", "bin");
        if (file != null) {
            saveBinary(file);
        }
    }

    public boolean saveBinary(Path file) {
        try {
            int count = facade.saveBinary(file);
            messages.info("Zapisano " + count + " oddziałów do pliku " + file.getFileName());
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    private void showLoadBinary() {
        Path file = chooseFile(false, null, "Zapis stanu (*.bin)", "bin");
        if (file != null && messages.confirm("Wczytanie zastąpi WSZYSTKIE dane w bazie "
                + "(oceny i prośby o kontakt zostaną usunięte). Kontynuować?")) {
            loadBinary(file);
        }
    }

    public boolean loadBinary(Path file) {
        try {
            int count = facade.loadBinary(file);
            branchTable.clearSelection();
            refreshBranches();
            if (branchTable.getRowCount() > 0) {
                branchTable.setRowSelectionInterval(0, 0);
            }
            refreshLaptops();
            updateContactButton();
            messages.info("Wczytano " + count + " oddziałów z pliku " + file.getFileName());
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }
}
