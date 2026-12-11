import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class LabOrderForm extends JFrame implements ActionListener {

    JTextField idField, resultField, remarksField, technicianField;
    JComboBox<String> patientBox, doctorBox, testBox, statusBox;
    JSpinner orderDateSpinner, resultDateSpinner;
    JButton orderBtn, resultBtn, deleteBtn, clearBtn;
    JTable table;
    DefaultTableModel model;
    String userRole;

    Map<String, Integer> patientMap = new HashMap<>();
    Map<String, Integer> doctorMap = new HashMap<>();
    Map<String, Integer> testMap = new HashMap<>();

    Color primaryColor = new Color(41, 128, 185);

    public LabOrderForm(String role) {
        this.userRole = role;

        setTitle("Laboratory Orders & Results");
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        JLabel header = new JLabel("Laboratory Orders & Results", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(primaryColor);
        header.setBorder(new EmptyBorder(15, 10, 15, 10));
        add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(primaryColor, 1), "Order Details",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), primaryColor));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(styledLabel("Order ID:", labelFont), gbc);
        idField = new JTextField(12);
        idField.setEditable(false);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Order Date:", labelFont), gbc);
        SpinnerDateModel odModel = new SpinnerDateModel();
        orderDateSpinner = new JSpinner(odModel);
        orderDateSpinner.setEditor(new JSpinner.DateEditor(orderDateSpinner, "yyyy-MM-dd"));
        orderDateSpinner.setValue(new Date());
        gbc.gridx = 3;
        formPanel.add(orderDateSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(styledLabel("Patient:", labelFont), gbc);
        patientBox = new JComboBox<>();
        gbc.gridx = 1;
        formPanel.add(patientBox, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Doctor:", labelFont), gbc);
        doctorBox = new JComboBox<>();
        gbc.gridx = 3;
        formPanel.add(doctorBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(styledLabel("Test:", labelFont), gbc);
        testBox = new JComboBox<>();
        gbc.gridx = 1;
        formPanel.add(testBox, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Status:", labelFont), gbc);
        statusBox = new JComboBox<>(new String[]{"Pending", "Completed"});
        gbc.gridx = 3;
        formPanel.add(statusBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(styledLabel("Result Value:", labelFont), gbc);
        resultField = new JTextField(12);
        gbc.gridx = 1;
        formPanel.add(resultField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Result Date:", labelFont), gbc);
        SpinnerDateModel rdModel = new SpinnerDateModel();
        resultDateSpinner = new JSpinner(rdModel);
        resultDateSpinner.setEditor(new JSpinner.DateEditor(resultDateSpinner, "yyyy-MM-dd"));
        resultDateSpinner.setValue(new Date());
        gbc.gridx = 3;
        formPanel.add(resultDateSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(styledLabel("Remarks:", labelFont), gbc);
        remarksField = new JTextField(12);
        gbc.gridx = 1;
        formPanel.add(remarksField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Technician:", labelFont), gbc);
        technicianField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(technicianField, gbc);

        model = new DefaultTableModel(new String[]{
                "ID", "Patient", "Doctor", "Test", "Order Date", "Status",
                "Result", "Remarks", "Result Date", "Technician"
        }, 0);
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
        scrollPane.setPreferredSize(new Dimension(1000, 220));

        JPanel centerWrap = new JPanel(new BorderLayout(10, 10));
        centerWrap.setBackground(Color.WHITE);
        centerWrap.add(formPanel, BorderLayout.NORTH);
        centerWrap.add(scrollPane, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    idField.setText(safe(model.getValueAt(row, 0)));
                    patientBox.setSelectedItem(safe(model.getValueAt(row, 1)));
                    doctorBox.setSelectedItem(safe(model.getValueAt(row, 2)));
                    testBox.setSelectedItem(safe(model.getValueAt(row, 3)));
                    setSpinnerFromString(orderDateSpinner, safe(model.getValueAt(row, 4)));
                    String status = safe(model.getValueAt(row, 5));
                    statusBox.setSelectedItem(status.isEmpty() ? "Pending" : status);
                    resultField.setText(safe(model.getValueAt(row, 6)));
                    remarksField.setText(safe(model.getValueAt(row, 7)));
                    setSpinnerFromString(resultDateSpinner, safe(model.getValueAt(row, 8)));
                    technicianField.setText(safe(model.getValueAt(row, 9)));
                }
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));
        btnPanel.setBackground(Color.WHITE);

        orderBtn = createStyledButton("Order Test", new Color(46, 204, 113));
        resultBtn = createStyledButton("Save Result", new Color(52, 152, 219));
        deleteBtn = createStyledButton("Delete Order", new Color(231, 76, 60));
        clearBtn = createStyledButton("Clear", new Color(149, 165, 166));

        btnPanel.add(orderBtn);
        btnPanel.add(resultBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        orderBtn.addActionListener(this);
        resultBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        add(btnPanel, BorderLayout.SOUTH);

        loadDropdowns();
        loadOrders();
        applyRolePermissions();
        setVisible(true);
    }

    public LabOrderForm() { this("Admin"); }

    // NEW: granular permissions - ordering vs result-entry are different rights
    void applyRolePermissions() {
        boolean canOrder = "Admin".equals(userRole) || "Doctor".equals(userRole);
        boolean canEnterResult = "Admin".equals(userRole) || "Lab Technician".equals(userRole);
        boolean canDelete = "Admin".equals(userRole);

        patientBox.setEnabled(canOrder);
        doctorBox.setEnabled(canOrder);
        testBox.setEnabled(canOrder);
        orderDateSpinner.setEnabled(canOrder);
        orderBtn.setEnabled(canOrder);

        resultField.setEnabled(canEnterResult);
        remarksField.setEnabled(canEnterResult);
        resultDateSpinner.setEnabled(canEnterResult);
        technicianField.setEnabled(canEnterResult);
        statusBox.setEnabled(canEnterResult);
        resultBtn.setEnabled(canEnterResult);

        deleteBtn.setEnabled(canDelete);

        if (!canOrder && !canEnterResult) {
            setTitle("Laboratory Orders & Results (View Only)");
        }
    }

    private String safe(Object o) { return o == null ? "" : o.toString(); }

    private void setSpinnerFromString(JSpinner spinner, String dateStr) {
        if (dateStr == null || dateStr.isEmpty() || dateStr.equals("null")) {
            spinner.setValue(new Date());
            return;
        }
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
            spinner.setValue(fmt.parse(dateStr));
        } catch (Exception e) { spinner.setValue(new Date()); }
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
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    void loadDropdowns() {
        patientBox.removeAllItems();
        doctorBox.removeAllItems();
        testBox.removeAllItems();
        patientMap.clear();
        doctorMap.clear();
        testMap.clear();

        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            ResultSet rs1 = st.executeQuery("SELECT patient_id, name FROM patients");
            while (rs1.next()) {
                String name = rs1.getString("name");
                patientMap.put(name, rs1.getInt("patient_id"));
                patientBox.addItem(name);
            }

            ResultSet rs2 = st.executeQuery("SELECT doctor_id, name FROM doctors");
            while (rs2.next()) {
                String name = rs2.getString("name");
                doctorMap.put(name, rs2.getInt("doctor_id"));
                doctorBox.addItem(name);
            }

            ResultSet rs3 = st.executeQuery("SELECT test_id, test_name FROM lab_tests");
            while (rs3.next()) {
                String name = rs3.getString("test_name");
                testMap.put(name, rs3.getInt("test_id"));
                testBox.addItem(name);
            }

            con.close();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    void loadOrders() {
        model.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT o.order_id, p.name AS pname, d.name AS dname, t.test_name, " +
                    "o.order_date, o.status, o.result_value, o.remarks, o.result_date, o.technician " +
                    "FROM lab_orders o " +
                    "JOIN patients p ON o.patient_id = p.patient_id " +
                    "JOIN doctors d ON o.doctor_id = d.doctor_id " +
                    "JOIN lab_tests t ON o.test_id = t.test_id " +
                    "ORDER BY o.order_date DESC";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("order_id"), rs.getString("pname"), rs.getString("dname"),
                        rs.getString("test_name"), rs.getDate("order_date"), rs.getString("status"),
                        rs.getString("result_value"), rs.getString("remarks"),
                        rs.getDate("result_date"), rs.getString("technician")
                });
            }
            con.close();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    void clearFields() {
        idField.setText("");
        resultField.setText("");
        remarksField.setText("");
        technicianField.setText("");
        orderDateSpinner.setValue(new Date());
        resultDateSpinner.setValue(new Date());
        statusBox.setSelectedIndex(0);
        if (patientBox.getItemCount() > 0) patientBox.setSelectedIndex(0);
        if (doctorBox.getItemCount() > 0) doctorBox.setSelectedIndex(0);
        if (testBox.getItemCount() > 0) testBox.setSelectedIndex(0);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            Connection con = DBConnection.getConnection();
            SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");

            if (e.getSource() == orderBtn) {
                String patientName = (String) patientBox.getSelectedItem();
                String doctorName = (String) doctorBox.getSelectedItem();
                String testName = (String) testBox.getSelectedItem();

                if (patientName == null || doctorName == null || testName == null) {
                    JOptionPane.showMessageDialog(this, "Please select patient, doctor, and test!");
                    return;
                }

                String query = "INSERT INTO lab_orders (patient_id, doctor_id, test_id, order_date, status) " +
                        "VALUES (?, ?, ?, ?, 'Pending')";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, patientMap.get(patientName));
                ps.setInt(2, doctorMap.get(doctorName));
                ps.setInt(3, testMap.get(testName));
                ps.setDate(4, java.sql.Date.valueOf(sqlDateFormat.format((Date) orderDateSpinner.getValue())));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Test Ordered!");
            }

            else if (e.getSource() == resultBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select an order first!");
                    return;
                }
                String query = "UPDATE lab_orders SET status=?, result_value=?, remarks=?, result_date=?, technician=? WHERE order_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, statusBox.getSelectedItem().toString());
                ps.setString(2, resultField.getText());
                ps.setString(3, remarksField.getText());
                ps.setDate(4, java.sql.Date.valueOf(sqlDateFormat.format((Date) resultDateSpinner.getValue())));
                ps.setString(5, technicianField.getText());
                ps.setInt(6, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Result Saved!");
            }

            else if (e.getSource() == deleteBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select an order first!");
                    return;
                }
                String query = "DELETE FROM lab_orders WHERE order_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Order Deleted!");
            }

            else if (e.getSource() == clearBtn) {
                clearFields(); con.close(); return;
            }

            con.close();
            clearFields();
            loadOrders();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) { new LabOrderForm("Admin"); }
}