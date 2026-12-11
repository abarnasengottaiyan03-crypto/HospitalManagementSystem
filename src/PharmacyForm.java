import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class PharmacyForm extends JFrame implements ActionListener {

    JTextField idField, nameField, categoryField, batchField, quantityField,
               unitPriceField, supplierField, reorderField;
    JSpinner expirySpinner;
    JButton addBtn, updateBtn, deleteBtn, clearBtn;
    JTable table;
    DefaultTableModel model;
    String userRole;

    Color primaryColor = new Color(155, 89, 182);

    public PharmacyForm(String role) {
        this.userRole = role;

        setTitle("Pharmacy Management");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        JLabel header = new JLabel("Pharmacy Management", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(primaryColor);
        header.setBorder(new EmptyBorder(15, 10, 15, 10));
        add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(primaryColor, 1), "Medicine Details",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), primaryColor));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(styledLabel("Medicine ID:", labelFont), gbc);
        idField = new JTextField(12);
        idField.setEditable(false);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Name:", labelFont), gbc);
        nameField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(styledLabel("Category:", labelFont), gbc);
        categoryField = new JTextField(12);
        gbc.gridx = 1;
        formPanel.add(categoryField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Batch No:", labelFont), gbc);
        batchField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(batchField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(styledLabel("Quantity:", labelFont), gbc);
        quantityField = new JTextField(12);
        gbc.gridx = 1;
        formPanel.add(quantityField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Unit Price:", labelFont), gbc);
        unitPriceField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(unitPriceField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(styledLabel("Expiry Date:", labelFont), gbc);
        SpinnerDateModel expModel = new SpinnerDateModel();
        expirySpinner = new JSpinner(expModel);
        expirySpinner.setEditor(new JSpinner.DateEditor(expirySpinner, "yyyy-MM-dd"));
        expirySpinner.setValue(new Date());
        gbc.gridx = 1;
        formPanel.add(expirySpinner, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Supplier:", labelFont), gbc);
        supplierField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(supplierField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(styledLabel("Reorder Level:", labelFont), gbc);
        reorderField = new JTextField(12);
        reorderField.setText("10");
        gbc.gridx = 1;
        formPanel.add(reorderField, gbc);

        model = new DefaultTableModel(new String[]{
                "ID", "Name", "Category", "Batch No", "Quantity",
                "Unit Price", "Expiry", "Supplier", "Reorder Level"
        }, 0);
        table = new JTable(model) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(primaryColor);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setDefaultRenderer(Object.class, new StockAlertRenderer());
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(1000, 220));

        JPanel centerWrap = new JPanel(new BorderLayout(10, 10));
        centerWrap.setBackground(Color.WHITE);
        centerWrap.add(formPanel, BorderLayout.NORTH);
        centerWrap.add(scrollPane, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        JLabel legend = new JLabel("  🟧 Low stock (at/below reorder level)     🟥 Expiring within 30 days");
        legend.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        legend.setForeground(new Color(90, 90, 90));
        centerWrap.add(legend, BorderLayout.SOUTH);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    idField.setText(safe(model.getValueAt(row, 0)));
                    nameField.setText(safe(model.getValueAt(row, 1)));
                    categoryField.setText(safe(model.getValueAt(row, 2)));
                    batchField.setText(safe(model.getValueAt(row, 3)));
                    quantityField.setText(safe(model.getValueAt(row, 4)));
                    unitPriceField.setText(safe(model.getValueAt(row, 5)));
                    setSpinnerFromString(expirySpinner, safe(model.getValueAt(row, 6)));
                    supplierField.setText(safe(model.getValueAt(row, 7)));
                    reorderField.setText(safe(model.getValueAt(row, 8)));
                }
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        btnPanel.setBackground(Color.WHITE);

        addBtn = createStyledButton("Add", new Color(46, 204, 113));
        updateBtn = createStyledButton("Update", new Color(52, 152, 219));
        deleteBtn = createStyledButton("Delete", new Color(231, 76, 60));
        clearBtn = createStyledButton("Clear", new Color(149, 165, 166));

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        add(btnPanel, BorderLayout.SOUTH);

        loadMedicines();
        applyRolePermissions();
        setVisible(true);
    }

    public PharmacyForm() {
        this("Admin");
    }

    void applyRolePermissions() {
        if (!"Admin".equals(userRole) && !"Pharmacist".equals(userRole)) {
            nameField.setEnabled(false);
            categoryField.setEnabled(false);
            batchField.setEnabled(false);
            quantityField.setEnabled(false);
            unitPriceField.setEnabled(false);
            expirySpinner.setEnabled(false);
            supplierField.setEnabled(false);
            reorderField.setEnabled(false);
            addBtn.setEnabled(false);
            updateBtn.setEnabled(false);
            deleteBtn.setEnabled(false);
            setTitle("Pharmacy Management (View Only)");
        }
    }

    class StockAlertRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                         boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
            c.setBackground(isSelected ? tbl.getSelectionBackground() : Color.WHITE);
            c.setForeground(Color.BLACK);

            try {
                int qty = Integer.parseInt(safe(model.getValueAt(row, 4)));
                int reorder = Integer.parseInt(safe(model.getValueAt(row, 8)));
                Object expiryObj = model.getValueAt(row, 6);

                boolean lowStock = qty <= reorder;
                boolean expiringSoon = false;

                if (expiryObj != null) {
                    java.sql.Date expiry = (java.sql.Date) expiryObj;
                    Calendar soon = Calendar.getInstance();
                    soon.add(Calendar.DAY_OF_MONTH, 30);
                    expiringSoon = expiry.before(new java.sql.Date(soon.getTimeInMillis()));
                }

                if (!isSelected) {
                    if (expiringSoon) {
                        c.setBackground(new Color(255, 205, 205));
                    } else if (lowStock) {
                        c.setBackground(new Color(255, 224, 178));
                    }
                }
            } catch (Exception ignored) {
            }

            return c;
        }
    }

    private String safe(Object o) {
        return o == null ? "" : o.toString();
    }

    private void setSpinnerFromString(JSpinner spinner, String dateStr) {
        if (dateStr == null || dateStr.isEmpty() || dateStr.equals("null")) {
            spinner.setValue(new Date());
            return;
        }
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
            spinner.setValue(fmt.parse(dateStr));
        } catch (Exception e) {
            spinner.setValue(new Date());
        }
    }

    private JLabel styledLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    void loadMedicines() {
        model.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM medicines ORDER BY name");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("medicine_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("batch_no"),
                        rs.getInt("quantity"),
                        rs.getBigDecimal("unit_price"),
                        rs.getDate("expiry_date"),
                        rs.getString("supplier"),
                        rs.getInt("reorder_level")
                });
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void clearFields() {
        idField.setText("");
        nameField.setText("");
        categoryField.setText("");
        batchField.setText("");
        quantityField.setText("");
        unitPriceField.setText("");
        supplierField.setText("");
        reorderField.setText("10");
        expirySpinner.setValue(new Date());
    }

    public void actionPerformed(ActionEvent e) {
        try {
            Connection con = DBConnection.getConnection();
            SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");

            if (e.getSource() == addBtn) {
                String query = "INSERT INTO medicines (name, category, batch_no, quantity, unit_price, " +
                        "expiry_date, supplier, reorder_level) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, nameField.getText());
                ps.setString(2, categoryField.getText());
                ps.setString(3, batchField.getText());
                ps.setInt(4, Integer.parseInt(quantityField.getText()));
                ps.setBigDecimal(5, new java.math.BigDecimal(unitPriceField.getText()));
                ps.setDate(6, java.sql.Date.valueOf(sqlDateFormat.format((Date) expirySpinner.getValue())));
                ps.setString(7, supplierField.getText());
                ps.setInt(8, Integer.parseInt(reorderField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Medicine Added!");
            }

            else if (e.getSource() == updateBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a medicine first!");
                    return;
                }
                String query = "UPDATE medicines SET name=?, category=?, batch_no=?, quantity=?, " +
                        "unit_price=?, expiry_date=?, supplier=?, reorder_level=? WHERE medicine_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, nameField.getText());
                ps.setString(2, categoryField.getText());
                ps.setString(3, batchField.getText());
                ps.setInt(4, Integer.parseInt(quantityField.getText()));
                ps.setBigDecimal(5, new java.math.BigDecimal(unitPriceField.getText()));
                ps.setDate(6, java.sql.Date.valueOf(sqlDateFormat.format((Date) expirySpinner.getValue())));
                ps.setString(7, supplierField.getText());
                ps.setInt(8, Integer.parseInt(reorderField.getText()));
                ps.setInt(9, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Medicine Updated!");
            }

            else if (e.getSource() == deleteBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a medicine first!");
                    return;
                }
                String query = "DELETE FROM medicines WHERE medicine_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Medicine Deleted!");
            }

            else if (e.getSource() == clearBtn) {
                clearFields();
                con.close();
                return;
            }

            con.close();
            clearFields();
            loadMedicines();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new PharmacyForm("Admin");
    }
}