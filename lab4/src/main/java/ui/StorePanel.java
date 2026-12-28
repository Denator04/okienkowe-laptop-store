package ui;

import exceptions.StoreException;
import facade.StoreFacade;
import model.Branch;
import model.ConditionStat;
import model.Laptop;
import model.LaptopCondition;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.nio.file.Path;
import java.util.List;

public abstract class StorePanel extends JPanel {
    public static final String ALL_CONDITIONS = "Wszystkie";

    protected final StoreFacade facade;
    protected final GenericTable<Branch> branchTable;
    protected final GenericTable<Laptop> laptopTable;

    protected final GenericTable<ConditionStat> statsTable;

    protected final JLabel statsLabel = new JLabel(" ");
    protected final JTextField filterField = new JTextField(15);
    protected final JComboBox<Object> conditionCombo = new JComboBox<>();
    protected final JCheckBox sortByPriceBox = new JCheckBox("Sortuj wg ceny");
    protected UserMessages messages = new SwingMessages(this);

    protected StorePanel(StoreFacade facade) {
        super(new BorderLayout(5, 5));
        this.facade = facade;
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        branchTable = new GenericTable<>(TableColumns.branches(), loadBranches());
        laptopTable = new GenericTable<>(TableColumns.laptops(), List.of());
        statsTable = new GenericTable<>(TableColumns.conditionStats(), List.of());

        add(createFilterBar(), BorderLayout.NORTH);
        add(createTablesArea(), BorderLayout.CENTER);

        branchTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshLaptops();
            }
        });
        filterField.addActionListener(e -> refreshLaptops());
        conditionCombo.addActionListener(e -> refreshLaptops());
        sortByPriceBox.addActionListener(e -> refreshLaptops());

        if (branchTable.getRowCount() > 0) {
            branchTable.setRowSelectionInterval(0, 0);
        }
    }

    private List<Branch> loadBranches() {
        try {
            return facade.getBranches();
        } catch (StoreException e) {
            messages.error(e);
            return List.of();
        }
    }

    private JPanel createFilterBar() {
        JPanel bar = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 4);
        c.gridy = 0;

        c.gridx = 0;
        bar.add(new JLabel("Filtr (model/marka, Enter):"), c);

        c.gridx = 1;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        bar.add(filterField, c);

        c.gridx = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        bar.add(new JLabel("Stan:"), c);

        conditionCombo.addItem(ALL_CONDITIONS);
        for (LaptopCondition condition : LaptopCondition.values()) {
            conditionCombo.addItem(condition);
        }
        c.gridx = 3;
        bar.add(conditionCombo, c);

        c.gridx = 4;
        bar.add(sortByPriceBox, c);
        return bar;
    }

    private JSplitPane createTablesArea() {
        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder("Oddziały"));
        left.add(new JScrollPane(branchTable), BorderLayout.CENTER);
        JPanel branchButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        branchButtons.add(button("Sortuj wg zapełnienia", this::sortBranches));
        addBranchButtons(branchButtons);
        left.add(branchButtons, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(BorderFactory.createTitledBorder("Laptopy w wybranym oddziale"));
        right.add(new JScrollPane(laptopTable), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        JPanel laptopButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        laptopButtons.add(button("Najdroższy", this::showMostExpensive));
        addLaptopButtons(laptopButtons);
        south.add(laptopButtons, BorderLayout.NORTH);
        south.add(createStatsPanel(), BorderLayout.CENTER);
        right.add(south, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.4);
        return split;
    }

    private JPanel createStatsPanel() {
        JPanel stats = new JPanel(new BorderLayout(5, 5));
        stats.setBorder(BorderFactory.createTitledBorder("Statystyka oddziału (Criteria API, GROUP BY stan)"));
        JScrollPane scroll = new JScrollPane(statsTable);
        scroll.setPreferredSize(new Dimension(300, 110));
        stats.add(scroll, BorderLayout.CENTER);
        stats.add(statsLabel, BorderLayout.SOUTH);
        return stats;
    }

    protected static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    protected static JMenuItem menuItem(String text, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.addActionListener(e -> action.run());
        return item;
    }

    protected abstract void addBranchButtons(JPanel panel);

    protected abstract void addLaptopButtons(JPanel panel);

    protected void addFileMenuItems(JMenu menu) {
    }

    public JMenu createFileMenu() {
        JMenu menu = new JMenu("Plik");
        menu.add(menuItem("Eksport CSV wybranego oddziału…", this::showExportCsv));
        addFileMenuItems(menu);
        return menu;
    }

    public void sortBranches() {
        facade.sortBranchesByLoad();
        refreshBranches();
    }

    public void refreshBranches() {
        Branch selected = selectedBranch();
        try {
            branchTable.setItems(facade.getBranches());
        } catch (StoreException e) {
            messages.error(e);
        }
        if (selected != null) {
            branchTable.selectItem(selected);
        }
    }

    public void refreshLaptops() {
        Object selected = conditionCombo.getSelectedItem();
        LaptopCondition condition = selected instanceof LaptopCondition lc ? lc : null;
        Laptop previouslySelected = laptopTable.getSelectedItem();
        try {
            laptopTable.setItems(facade.filterLaptops(selectedBranch(), filterField.getText(), condition,
                    sortByPriceBox.isSelected()));
            refreshStats();
        } catch (StoreException e) {
            messages.error(e);
        }
        if (previouslySelected != null) {
            laptopTable.selectItem(previouslySelected);
        }
    }

    private void refreshStats() throws StoreException {
        Branch branch = selectedBranch();
        List<ConditionStat> stats = facade.conditionStats(branch);
        statsTable.setItems(stats);
        if (branch == null) {
            statsLabel.setText("Wybierz oddział");
            return;
        }
        long total = 0;
        long working = 0;
        for (ConditionStat s : stats) {
            total += s.count();
            if (s.condition() == LaptopCondition.WORKING) {
                working = s.count();
            }
        }
        statsLabel.setText(String.format("%s: sprawnych %d z %d, średnia ocen: %s (%d ocen)",
                branch.getBranchName(), working, total,
                TableColumns.formatAverage(branch.getRatingAverage()), branch.getRatingCount()));
    }

    public boolean showMostExpensive() {
        try {
            Laptop max = facade.mostExpensive(selectedBranch());
            filterField.setText("");
            conditionCombo.setSelectedItem(ALL_CONDITIONS);
            refreshLaptops();
            laptopTable.selectItem(max);
            messages.info(String.format("Najdroższy laptop: %s %s – %.2f zł",
                    max.getBrand(), max.getModel(), max.getPrice()));
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    public void refreshAll() {
        Laptop laptop = selectedLaptop();
        refreshBranches();
        refreshLaptops();
        if (laptop != null) {
            laptopTable.selectItem(laptop);
        }
    }

    private void showExportCsv() {
        Branch branch = selectedBranch();
        if (branch == null) {
            messages.error("Błąd", "Najpierw zaznacz oddział");
            return;
        }
        Path file = chooseFile(true, branch.getBranchName() + ".csv", "Pliki CSV", "csv");
        if (file != null) {
            exportCsv(file);
        }
    }

    public boolean exportCsv(Path file) {
        try {
            int count = facade.exportCsv(selectedBranch(), file);
            messages.info("Zapisano " + count + " laptopów do pliku " + file.getFileName());
            return true;
        } catch (StoreException e) {
            messages.error(e);
            return false;
        }
    }

    protected Path chooseFile(boolean save, String suggestedName, String description, String extension) {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setFileFilter(new FileNameExtensionFilter(description, extension));
        if (suggestedName != null) {
            chooser.setSelectedFile(new File(suggestedName));
        }
        int result = save ? chooser.showSaveDialog(this) : chooser.showOpenDialog(this);
        return result == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile().toPath() : null;
    }

    public Branch selectedBranch() {
        return branchTable.getSelectedItem();
    }

    public Laptop selectedLaptop() {
        return laptopTable.getSelectedItem();
    }

    public void setMessages(UserMessages messages) {
        this.messages = messages;
    }

    public GenericTable<Branch> getBranchTable() { return branchTable; }
    public GenericTable<Laptop> getLaptopTable() { return laptopTable; }
    public GenericTable<ConditionStat> getStatsTable() { return statsTable; }
    public JLabel getStatsLabel() { return statsLabel; }
    public JTextField getFilterField() { return filterField; }
    public JComboBox<Object> getConditionCombo() { return conditionCombo; }
    public JCheckBox getSortByPriceBox() { return sortByPriceBox; }
}
