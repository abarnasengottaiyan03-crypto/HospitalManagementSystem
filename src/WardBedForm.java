import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class WardBedForm extends JFrame implements ActionListener {

    JTextField wardIdField, wardNameField, wardTypeField;
    JButton addWardBtn, deleteWardBtn, clearWardBtn;
    JTable wardTable;
    DefaultTableModel wardModel;

    JTextField bedIdField, bedNumberField;
    JComboBox<String> wardBox;
    JButton addBedBtn, deleteBedBtn, clearBedBtn;
    JTable bedTable;
    DefaultTableModel bedModel;

    Map<String, Integer> wardMap = new HashMap<>();
    String userRole;

    Color primaryColor = new Color(211, 84, 0);

    public WardBedForm(String role) {
        this.userRole = role;

        setTitle("Ward & Bed Management");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(2, 1, 5, 5));
        getContentPane().setBackground(Color.WHITE);

        add(buildWardPanel());
        add(buildBedPanel());

        loadWards();
        loadBeds();
        applyRolePermissions();
        setVisible(true);
    }

    public WardBedForm() { this("Admin"); }

    void applyRolePermissions() {
        boolean canEdit = "Admin".equals(userRole) || "Receptionist".equals(userRole);
        addWardBtn.setEnabled(canEdit);
        deleteWardBtn.setEnabled("Admin".equals(userRole)); // delete stays Admin-only
        addBedBtn.setEnabled(canEdit);
        deleteBedBtn.setEnabled("Admin".equals(userRole));
        if (!canEdit) setTitle("Ward & Bed Management (View Only)");
    }

    JPanel buildWardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(primaryColor, 1), "Wards",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), primaryColor));
        panel.setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Ward ID:"), gbc);
        wardIdField = new JTextField(8);
        wardIdField.setEditable(false);
        gbc.gridx = 1;
        form.add(wardIdField, gbc);

        gbc.gridx = 2;
        form.add(new JLabel("Ward Name:"), gbc);
        wardNameField = new JTextField(12);
        gbc.gridx = 3;
        form.add(wardNameField, gbc);

        gbc.gridx = 4;
        form.add(new JLabel("Type:"), gbc);
        wardTypeField = new JTextField(12);
        gbc.gridx = 5;
        form.add(wardTypeField, gbc);

        addWardBtn = new JButton("Add Ward");
        deleteWardBtn = new JButton("Delete Ward");
        clearWardBtn = new JButton("Clear");
        gbc.gridx = 6;
        form.add(addWardBtn, gbc);
        gbc.gridx = 7;
        form.add(deleteWardBtn, gbc);
        gbc.gridx = 8;
        form.add(clearWardBtn, gbc);

        addWardBtn.addActionListener(this);
        deleteWardBtn.addActionListener(this);
        clearWardBtn.addActionListener(this);

        wardModel = new DefaultTableModel(new String[]{"ID", "Ward Name", "Type"}, 0);
        wardTable = new JTable(wardModel) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        wardTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = wardTable.getSelectedRow();
                if (row >= 0) {
                    wardIdField.setText(wardModel.getValueAt(row, 0).toString());
                    wardNameField.setText(wardModel.getValueAt(row, 1).toString());
                    wardTypeField.setText(wardModel.getValueAt(row, 2) == null ? "" : wardModel.getValueAt(row, 2).toString());
                }
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(wardTable), BorderLayout.CENTER);
        return panel;
    }

    JPanel buildBedPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(primaryColor, 1), "Beds",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), primaryColor));
        panel.setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Bed ID:"), gbc);
        bedIdField = new JTextField(8);
        bedIdField.setEditable(false);
        gbc.gridx = 1;
        form.add(bedIdField, gbc);

        gbc.gridx = 2;
        form.add(new JLabel("Ward:"), gbc);
        wardBox = new JComboBox<>();
        gbc.gridx = 3;
        form.add(wardBox, gbc);

        gbc.gridx = 4;
        form.add(new JLabel("Bed Number:"), gbc);
        bedNumberField = new JTextField(10);
        gbc.gridx = 5;
        form.add(bedNumberField, gbc);

        addBedBtn = new JButton("Add Bed");
        deleteBedBtn = new JButton("Delete Bed");
        clearBedBtn = new JButton("Clear");
        gbc.gridx = 6;
        form.add(addBedBtn, gbc);
        gbc.gridx = 7;
        form.add(deleteBedBtn, gbc);
        gbc.gridx = 8;
        form.add(clearBedBtn, gbc);

        addBedBtn.addActionListener(this);
        deleteBedBtn.addActionListener(this);
        clearBedBtn.addActionListener(this);

        bedModel = new DefaultTableModel(new String[]{"ID", "Ward", "Bed Number", "Status"}, 0);
        bedTable = new JTable(bedModel) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        bedTable.setDefaultRenderer(Object.class, new BedStatusRenderer());
        bedTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = bedTable.getSelectedRow();
                if (row >= 0) {
                    bedIdField.setText(bedModel.getValueAt(row, 0).toString());
                    wardBox.setSelectedItem(bedModel.getValueAt(row, 1).toString());
                    bedNumberField.setText(bedModel.getValueAt(row, 2).toString());
                }
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(bedTable), BorderLayout.CENTER);
        return panel;
    }

    // Green = Available, Red = Occupied, Gray = Maintenance
    class BedStatusRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                         boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                String status = bedModel.getValueAt(row, 3) == null ? "" : bedModel.getValueAt(row, 3).toString();
                if ("Occupied".equals(status)) c.setBackground(new Color(255, 205, 205));
                else if ("Maintenance".equals(status)) c.setBackground(new Color(220, 220, 220));
                else c.setBackground(new Color(205, 255, 210));
            } else {
                c.setBackground(tbl.getSelectionBackground());
            }
            return c;
        }
    }

    void loadWards() {
        wardModel.setRowCount(0);
        wardMap.clear();
        wardBox.removeAllItems();
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM wards");
            while (rs.next()) {
                wardModel.addRow(new Object[]{rs.getInt("ward_id"), rs.getString("ward_name"), rs.getString("ward_type")});
                wardMap.put(rs.getString("ward_name"), rs.getInt("ward_id"));
                wardBox.addItem(rs.getString("ward_name"));
            }
            con.close();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    void loadBeds() {
        bedModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT b.bed_id, w.ward_name, b.bed_number, b.status FROM beds b " +
                    "JOIN wards w ON b.ward_id = w.ward_id ORDER BY w.ward_name, b.bed_number";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);
            while (rs.next()) {
                bedModel.addRow(new Object[]{
                        rs.getInt("bed_id"), rs.getString("ward_name"), rs.getString("bed_number"), rs.getString("status")
                });
            }
            con.close();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    void clearWardFields() { wardIdField.setText(""); wardNameField.setText(""); wardTypeField.setText(""); }
    void clearBedFields() { bedIdField.setText(""); bedNumberField.setText(""); }

    public void actionPerformed(ActionEvent e) {
        try {
            Connection con = DBConnection.getConnection();

            if (e.getSource() == addWardBtn) {
                String query = "INSERT INTO wards (ward_name, ward_type) VALUES (?, ?)";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, wardNameField.getText());
                ps.setString(2, wardTypeField.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Ward Added!");
                clearWardFields();
                loadWards();
            }

            else if (e.getSource() == deleteWardBtn) {
                if (wardIdField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a ward first!");
                    return;
                }
                String query = "DELETE FROM wards WHERE ward_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, Integer.parseInt(wardIdField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Ward Deleted!");
                clearWardFields();
                loadWards();
            }

            else if (e.getSource() == clearWardBtn) {
                clearWardFields();
            }

            else if (e.getSource() == addBedBtn) {
                String wardName = (String) wardBox.getSelectedItem();
                if (wardName == null) {
                    JOptionPane.showMessageDialog(this, "Add a ward first!");
                    return;
                }
                String query = "INSERT INTO beds (ward_id, bed_number, status) VALUES (?, ?, 'Available')";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, wardMap.get(wardName));
                ps.setString(2, bedNumberField.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Bed Added!");
                clearBedFields();
                loadBeds();
            }

            else if (e.getSource() == deleteBedBtn) {
                if (bedIdField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a bed first!");
                    return;
                }
                String query = "DELETE FROM beds WHERE bed_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, Integer.parseInt(bedIdField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Bed Deleted!");
                clearBedFields();
                loadBeds();
            }

            else if (e.getSource() == clearBedBtn) {
                clearBedFields();
            }

            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) { new WardBedForm("Admin"); }
}