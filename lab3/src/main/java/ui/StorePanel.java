package ui;

import exceptions.StoreException;
import facade.StoreFacade;
import model.Branch;
import model.Laptop;
import model.LaptopCondition;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public abstract class StorePanel extends JPanel {
    public static final String ALL_CONDITIONS = "Wszystkie";

    protected final StoreFacade facade;
    protected final GenericTable<Branch> branchTable;
    protected final GenericTable<Laptop> laptopTable;
    protected final JTextField filterField = new JTextField(15);
    protected final JComboBox<Object> conditionCombo = new JComboBox<>();
    protected final JCheckBox sortByPriceBox = new JCheckBox("Sortuj wg ceny");
    protected UserMessages messages = new SwingMessages(this);

    protected StorePanel(StoreFacade facade) {
        super(new BorderLayout(5, 5));
        this.facade = facade;
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        branchTable = new GenericTable<>(TableColumns.branches(), facade.getBranches());
        laptopTable = new GenericTable<>(TableColumns.laptops(), List.of());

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
        JPanel laptopButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        laptopButtons.add(button("Najdroższy", this::showMostExpensive));
        addLaptopButtons(laptopButtons);
        right.add(laptopButtons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.35);
        return split;
    }

    protected static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    protected abstract void addBranchButtons(JPanel panel);

    protected abstract void addLaptopButtons(JPanel panel);

    public void sortBranches() {
        Branch selected = selectedBranch();
        facade.sortBranchesByLoad();
        branchTable.refreshAndSelect(selected);
    }

    public void refreshLaptops() {
        Object selected = conditionCombo.getSelectedItem();
        LaptopCondition condition = selected instanceof LaptopCondition lc ? lc : null;
        Laptop previouslySelected = laptopTable.getSelectedItem();
        laptopTable.setItems(facade.filterLaptops(selectedBranch(), filterField.getText(), condition,
                sortByPriceBox.isSelected()));
        if (previouslySelected != null) {
            laptopTable.selectItem(previouslySelected);
        }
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
        Branch branch = selectedBranch();
        Laptop laptop = selectedLaptop();
        branchTable.refreshAndSelect(branch);
        refreshLaptops();
        if (laptop != null) {
            laptopTable.selectItem(laptop);
        }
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
    public JTextField getFilterField() { return filterField; }
    public JComboBox<Object> getConditionCombo() { return conditionCombo; }
    public JCheckBox getSortByPriceBox() { return sortByPriceBox; }
}
