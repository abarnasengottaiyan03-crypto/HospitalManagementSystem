import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class BedAllocationForm extends JFrame implements ActionListener {

    JTextField idField;
    JComboBox<String> patientBox, bedBox;
    JButton allocateBtn, releaseBtn, clearBtn;
    JTable table;
    DefaultTableModel model;
    String userRole;

    Map<String, Integer> patientMap = new HashMap<>();
    Map<String, Integer> bedMap = new HashMap<>();

    Color primaryColor = new Color(142, 68, 173);

    public BedAllocationForm(String role) {
        this.userRole = role;

        setTitle("Bed Allocation");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        JLabel header = new JLabel("Bed Allocation", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(primaryColor);
        header.setBorder(new EmptyBorder(15, 10, 15, 10));
        add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(primaryColor, 1), "Allocate / Release",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), primaryColor));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Allocation ID:"), gbc);
        idField = new JTextField(10);
        idField.setEditable(false);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Patient:"), gbc);
        patientBox = new JComboBox<>();
        gbc.gridx = 3;
        formPanel.add(patientBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Available Bed:"), gbc);
        bedBox = new JComboBox<>();
        gbc.gridx = 1;
        formPanel.add(bedBox, gbc);

        model = new DefaultTableModel(new String[]{
                "Allocation ID", "Patient", "Ward", "Bed No", "Allocated Date", "Released Date", "Status"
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
                }
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        btnPanel.setBackground(Color.WHITE);

        allocateBtn = new JButton("Allocate Bed");
        releaseBtn = new JButton("Release Bed");
        clearBtn = new JButton("Clear");

        btnPanel.add(allocateBtn);
        btnPanel.add(releaseBtn);
        btnPanel.add(clearBtn);

        allocateBtn.addActionListener(this);
        releaseBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        add(btnPanel, BorderLayout.SOUTH);

        loadDropdowns();
        loadAllocations();
        applyRolePermissions();
        setVisible(true);
    }

    public BedAllocationForm() { this("Admin"); }

    void applyRolePermissions() {
        boolean canAllocate = "Admin".equals(userRole) || "Receptionist".equals(userRole);
        patientBox.setEnabled(canAllocate);
        bedBox.setEnabled(canAllocate);
        allocateBtn.setEnabled(canAllocate);
        releaseBtn.setEnabled(canAllocate);
        if (!canAllocate) setTitle("Bed Allocation (View Only)");
    }

    void loadDropdowns() {
        patientBox.removeAllItems();
        bedBox.removeAllItems();
        patientMap.clear();
        bedMap.clear();
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            ResultSet rs1 = st.executeQuery("SELECT patient_id, name FROM patients");
            while (rs1.next()) {
                patientMap.put(rs1.getString("name"), rs1.getInt("patient_id"));
                patientBox.addItem(rs1.getString("name"));
            }

            String bedQuery = "SELECT b.bed_id, w.ward_name, b.bed_number FROM beds b " +
                    "JOIN wards w ON b.ward_id = w.ward_id WHERE b.status = 'Available'";
            ResultSet rs2 = st.executeQuery(bedQuery);
            while (rs2.next()) {
                String label = rs2.getString("ward_name") + " - Bed " + rs2.getString("bed_number");
                bedMap.put(label, rs2.getInt("bed_id"));
                bedBox.addItem(label);
            }

            con.close();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    void loadAllocations() {
        model.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT a.allocation_id, p.name, w.ward_name, b.bed_number, " +
                    "a.allocated_date, a.released_date, a.status " +
                    "FROM bed_allocations a " +
                    "JOIN patients p ON a.patient_id = p.patient_id " +
                    "JOIN beds b ON a.bed_id = b.bed_id " +
                    "JOIN wards w ON b.ward_id = w.ward_id " +
                    "ORDER BY a.allocated_date DESC";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("allocation_id"), rs.getString("name"), rs.getString("ward_name"),
                        rs.getString("bed_number"), rs.getDate("allocated_date"),
                        rs.getDate("released_date"), rs.getString("status")
                });
            }
            con.close();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    void clearFields() {
        idField.setText("");
        if (patientBox.getItemCount() > 0) patientBox.setSelectedIndex(0);
        if (bedBox.getItemCount() > 0) bedBox.setSelectedIndex(0);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            Connection con = DBConnection.getConnection();

            if (e.getSource() == allocateBtn) {
                String patientName = (String) patientBox.getSelectedItem();
                String bedLabel = (String) bedBox.getSelectedItem();

                if (patientName == null || bedLabel == null) {
                    JOptionPane.showMessageDialog(this, "Select a patient and an available bed!");
                    return;
                }

                int patientId = patientMap.get(patientName);
                int bedId = bedMap.get(bedLabel);

                // Insert allocation record
                String query = "INSERT INTO bed_allocations (bed_id, patient_id, allocated_date, status) VALUES (?, ?, CURDATE(), 'Active')";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, bedId);
                ps.setInt(2, patientId);
                ps.executeUpdate();

                // Mark bed as Occupied
                PreparedStatement bedPs = con.prepareStatement("UPDATE beds SET status='Occupied' WHERE bed_id=?");
                bedPs.setInt(1, bedId);
                bedPs.executeUpdate();

                // Auto-update patient's room_no with "Ward - Bed X"
                PreparedStatement patPs = con.prepareStatement("UPDATE patients SET room_no=?, status='Admitted' WHERE patient_id=?");
                patPs.setString(1, bedLabel);
                patPs.setInt(2, patientId);
                patPs.executeUpdate();

                JOptionPane.showMessageDialog(this, "Bed Allocated! Patient's Room No updated automatically.");
            }

            else if (e.getSource() == releaseBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select an active allocation first!");
                    return;
                }
                int allocationId = Integer.parseInt(idField.getText());

                // Find bed_id and patient_id for this allocation
                PreparedStatement findPs = con.prepareStatement(
                        "SELECT bed_id, patient_id FROM bed_allocations WHERE allocation_id=?");
                findPs.setInt(1, allocationId);
                ResultSet rs = findPs.executeQuery();
                if (rs.next()) {
                    int bedId = rs.getInt("bed_id");
                    int patientId = rs.getInt("patient_id");

                    // Mark allocation as released
                    PreparedStatement relPs = con.prepareStatement(
                            "UPDATE bed_allocations SET released_date=CURDATE(), status='Released' WHERE allocation_id=?");
                    relPs.setInt(1, allocationId);
                    relPs.executeUpdate();

                    // Free the bed
                    PreparedStatement bedPs = con.prepareStatement("UPDATE beds SET status='Available' WHERE bed_id=?");
                    bedPs.setInt(1, bedId);
                    bedPs.executeUpdate();

                    // Clear patient's room_no
                    PreparedStatement patPs = con.prepareStatement("UPDATE patients SET room_no=NULL WHERE patient_id=?");
                    patPs.setInt(1, patientId);
                    patPs.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Bed Released!");
                }
            }

            else if (e.getSource() == clearBtn) {
                clearFields();
                con.close();
                return;
            }

            con.close();
            clearFields();
            loadDropdowns();
            loadAllocations();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) { new BedAllocationForm("Admin"); }
}