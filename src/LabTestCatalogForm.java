import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LabTestCatalogForm extends JFrame implements ActionListener {

    JTextField idField, nameField, categoryField, priceField, rangeField;
    JButton addBtn, updateBtn, deleteBtn, clearBtn;
    JTable table;
    DefaultTableModel model;
    String userRole;

    Color primaryColor = new Color(26, 188, 156);

    public LabTestCatalogForm(String role) {
        this.userRole = role;

        setTitle("Lab Test Catalog");
        setSize(800, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        JLabel header = new JLabel("Lab Test Catalog", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(primaryColor);
        header.setBorder(new EmptyBorder(15, 10, 15, 10));
        add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(primaryColor, 1), "Test Details",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), primaryColor));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(styledLabel("Test ID:", labelFont), gbc);
        idField = new JTextField(12);
        idField.setEditable(false);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Test Name:", labelFont), gbc);
        nameField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(styledLabel("Category:", labelFont), gbc);
        categoryField = new JTextField(12);
        gbc.gridx = 1;
        formPanel.add(categoryField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Price:", labelFont), gbc);
        priceField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(priceField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(styledLabel("Normal Range:", labelFont), gbc);
        rangeField = new JTextField(12);
        gbc.gridx = 1; gbc.gridwidth = 3;
        formPanel.add(rangeField, gbc);
        gbc.gridwidth = 1;

        model = new DefaultTableModel(new String[]{"ID", "Test Name", "Category", "Price", "Normal Range"}, 0);
        table = new JTable(model) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(primaryColor);
        table.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(750, 220));

        JPanel centerWrap = new JPanel(new BorderLayout(10, 10));
        centerWrap.setBackground(Color.WHITE);
        centerWrap.add(formPanel, BorderLayout.NORTH);
        centerWrap.add(scrollPane, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    idField.setText(model.getValueAt(row, 0).toString());
                    nameField.setText(model.getValueAt(row, 1).toString());
                    categoryField.setText(model.getValueAt(row, 2).toString());
                    priceField.setText(model.getValueAt(row, 3).toString());
                    rangeField.setText(model.getValueAt(row, 4) == null ? "" : model.getValueAt(row, 4).toString());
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

        loadTests();
        applyRolePermissions();
        setVisible(true);
    }

    public LabTestCatalogForm() { this("Admin"); }

    void applyRolePermissions() {
        if (!"Admin".equals(userRole) && !"Lab Technician".equals(userRole)) {
            nameField.setEnabled(false);
            categoryField.setEnabled(false);
            priceField.setEnabled(false);
            rangeField.setEnabled(false);
            addBtn.setEnabled(false);
            updateBtn.setEnabled(false);
            deleteBtn.setEnabled(false);
            setTitle("Lab Test Catalog (View Only)");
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

    void loadTests() {
        model.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM lab_tests ORDER BY test_name");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("test_id"), rs.getString("test_name"), rs.getString("category"),
                        rs.getBigDecimal("price"), rs.getString("normal_range")
                });
            }
            con.close();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    void clearFields() {
        idField.setText(""); nameField.setText(""); categoryField.setText("");
        priceField.setText(""); rangeField.setText("");
    }

    public void actionPerformed(ActionEvent e) {
        try {
            Connection con = DBConnection.getConnection();

            if (e.getSource() == addBtn) {
                String query = "INSERT INTO lab_tests (test_name, category, price, normal_range) VALUES (?, ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, nameField.getText());
                ps.setString(2, categoryField.getText());
                ps.setBigDecimal(3, new java.math.BigDecimal(priceField.getText()));
                ps.setString(4, rangeField.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Test Added!");
            } else if (e.getSource() == updateBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a test first!");
                    return;
                }
                String query = "UPDATE lab_tests SET test_name=?, category=?, price=?, normal_range=? WHERE test_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, nameField.getText());
                ps.setString(2, categoryField.getText());
                ps.setBigDecimal(3, new java.math.BigDecimal(priceField.getText()));
                ps.setString(4, rangeField.getText());
                ps.setInt(5, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Test Updated!");
            } else if (e.getSource() == deleteBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a test first!");
                    return;
                }
                String query = "DELETE FROM lab_tests WHERE test_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Test Deleted!");
            } else if (e.getSource() == clearBtn) {
                clearFields(); con.close(); return;
            }

            con.close();
            clearFields();
            loadTests();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) { new LabTestCatalogForm("Admin"); }
}