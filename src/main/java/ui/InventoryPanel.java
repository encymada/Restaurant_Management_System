package ui;

import exception.ValidationException;
import model.FoodWaste;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class InventoryPanel extends JPanel implements ActionListener {

    private JLabel header, subHeader;
    private JLabel lblSection, lblTotalWaste;

    private JLabel[] itemLabels;
    private JButton[] btnAdd, btnMinus;
    private JLabel[] qtyLabels;

    private JTable table;
    private DefaultTableModel model;

    private JButton btnSave, btnReset, btnDelete;
    private JComboBox<String> categoryBox;

    private int[] quantities;

    private String[] items = {
        "Chicken", "Nuggets", "Fish Fillet",
        "McCafe", "CokeFloat", "Sundae", "McFlurry"
    };

    private Map<String, String[]> categoryItems = new HashMap<>() {{
        put("Meat",     new String[]{"Chicken", "Nuggets", "Fish Fillet"});
        put("Beverage", new String[]{"McCafe", "CokeFloat"});
        put("Dessert",  new String[]{"Sundae", "McFlurry"});
    }};

    public InventoryPanel() {
        setLayout(null);
        setBackground(Color.WHITE);

        quantities = new int[items.length];

        initHeader();
        initLeftPanel();
        initRightPanel();
        initButtons();

        filterItems("Meat");
    }

    // ── Header ───────────────────────────────────────────────────────────────
    private void initHeader() {
        header = new JLabel("Inventory");
        header.setFont(new Font("Arial", Font.BOLD, 20));
        header.setBounds(20, 15, 200, 28);
        add(header);

        subHeader = new JLabel("Manage your stock items");
        subHeader.setFont(new Font("Arial", Font.PLAIN, 12));
        subHeader.setForeground(Color.GRAY);
        subHeader.setBounds(20, 42, 250, 18);
        add(subHeader);

        JSeparator sep = new JSeparator();
        sep.setBounds(20, 65, 860, 2);
        add(sep);
    }

    // ── Left: item input controls ─────────────────────────────────────────────
    private void initLeftPanel() {
        lblSection = new JLabel("Inventory Input");
        lblSection.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSection.setForeground(Color.DARK_GRAY);
        lblSection.setBounds(20, 80, 200, 20);
        add(lblSection);

        itemLabels = new JLabel[items.length];
        btnAdd     = new JButton[items.length];
        btnMinus   = new JButton[items.length];
        qtyLabels  = new JLabel[items.length];

        int y = 110;
        for (int i = 0; i < items.length; i++) {
            itemLabels[i] = new JLabel(items[i]);
            itemLabels[i].setFont(new Font("Arial", Font.PLAIN, 13));
            itemLabels[i].setBounds(20, y, 110, 28);
            add(itemLabels[i]);

            btnAdd[i] = new JButton("+");
            btnAdd[i].setBounds(135, y, 45, 28);
            btnAdd[i].setBackground(Color.WHITE);
            btnAdd[i].addActionListener(this);
            add(btnAdd[i]);

            qtyLabels[i] = new JLabel("0", SwingConstants.CENTER);
            qtyLabels[i].setFont(new Font("Arial", Font.PLAIN, 13));
            qtyLabels[i].setBounds(185, y, 30, 28);
            add(qtyLabels[i]);

            btnMinus[i] = new JButton("-");
            btnMinus[i].setBounds(220, y, 45, 28);
            btnMinus[i].setBackground(Color.WHITE);
            btnMinus[i].addActionListener(this);
            add(btnMinus[i]);

            y += 38;
        }

        // Total Waste label at the bottom of left side
        lblTotalWaste = new JLabel("Total Stock: 0");
        lblTotalWaste.setFont(new Font("Arial", Font.PLAIN, 12));
        lblTotalWaste.setBounds(20, y + 10, 200, 20);
        add(lblTotalWaste);
    }

    // ── Right: summary labels + table ─────────────────────────────────────────
    private void initRightPanel() {
        JLabel lblSummary = new JLabel("Inventory Summary");
        lblSummary.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSummary.setBounds(310, 80, 180, 20);
        add(lblSummary);

        String[] columns = {"ID", "Item", "Quantity", "Category"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane pane = new JScrollPane(table);
        pane.setBounds(310, 110, 570, 490);
        add(pane);
    }

    // ── Bottom-right: combo boxes + buttons ───────────────────────────────────
    private void initButtons() {
        // Category combo (right side, below table)
        categoryBox = new JComboBox<>(new String[]{"Meat", "Beverage", "Dessert"});
        categoryBox.setBounds(660, 615, 150, 30);
        add(categoryBox);

        categoryBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                filterItems(e.getItem().toString());
            }
        });

        // Buttons aligned like the reference image
        btnSave = new JButton("Add Item");
        btnSave.setBounds(310, 615, 120, 30);
        btnSave.setBackground(new Color(34, 139, 34));
        btnSave.setForeground(Color.WHITE);
        btnSave.addActionListener(this);
        add(btnSave);

        btnReset = new JButton("Reset");
        btnReset.setBounds(440, 615, 100, 30);
        btnReset.addActionListener(this);
        add(btnReset);

        btnDelete = new JButton("Delete Row");
        btnDelete.setBounds(550, 615, 100, 30);
        btnDelete.setBackground(new Color(178, 34, 34));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(this);
        add(btnDelete);
    }

    // ── Filter visible items by category ─────────────────────────────────────
    private void filterItems(String category) {
        String[] allowed = categoryItems.getOrDefault(category, new String[0]);

        int y = 110;
        for (int i = 0; i < items.length; i++) {
            boolean visible = false;
            for (String a : allowed) {
                if (a.equals(items[i])) { visible = true; break; }
            }
            itemLabels[i].setVisible(visible);
            btnAdd[i].setVisible(visible);
            qtyLabels[i].setVisible(visible);
            btnMinus[i].setVisible(visible);

            if (visible) {
                itemLabels[i].setLocation(20,  y);
                btnAdd[i]    .setLocation(135, y);
                qtyLabels[i] .setLocation(185, y);
                btnMinus[i]  .setLocation(220, y);
                y += 38;
            }
        }
        repaint();
    }

    // ── Update total label ────────────────────────────────────────────────────
    private void updateTotal() {
        int total = 0;
        for (int q : quantities) total += q;
        lblTotalWaste.setText("Total Stock: " + total);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        for (int i = 0; i < items.length; i++) {
            if (e.getSource() == btnAdd[i]) {
                quantities[i]++;
                qtyLabels[i].setText(String.valueOf(quantities[i]));
                updateTotal();
            }
            if (e.getSource() == btnMinus[i]) {
                if (quantities[i] > 0) {
                    quantities[i]--;
                    qtyLabels[i].setText(String.valueOf(quantities[i]));
                    updateTotal();
                }
            }
        }

        if (e.getSource() == btnSave) {
            String category = categoryBox.getSelectedItem().toString();
            for (int i = 0; i < items.length; i++) {
                if (quantities[i] > 0) {
                    model.addRow(new Object[]{
                        model.getRowCount() + 1,
                        items[i],
                        quantities[i],
                        category
                    });
                }
            }
        }

        if (e.getSource() == btnReset) {
            for (int i = 0; i < quantities.length; i++) {
                quantities[i] = 0;
                qtyLabels[i].setText("0");
            }
            updateTotal();
        }

        if (e.getSource() == btnDelete) {
            int row = table.getSelectedRow();
            if (row != -1) {
                model.removeRow(row);
            } else {
                JOptionPane.showMessageDialog(this, "Select a row first!");
            }
        }
    }
}