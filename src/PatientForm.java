import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class PatientForm extends JFrame implements ActionListener {

    JTextField idField, uhidField, nameField, ageField, contactField, diseaseField;
    JTextField allergiesField, insuranceProviderField, insurancePolicyField;
    JTextField roomField, reasonField, surgeryDetailsField;
    JComboBox<String> genderBox, surgeryBox, statusBox;
    JSpinner admissionSpinner, dischargeSpinner;
    JButton addBtn, updateBtn, deleteBtn, clearBtn, historyBtn;
    JTextField searchField;
    JTable table;
    DefaultTableModel model;
    String userRole;

    Color primaryColor = new Color(44, 62, 80);
    Color secondaryColor = new Color(52, 73, 94);
    Color dangerColor = new Color(192, 57, 43);
    Color successColor = new Color(39, 174, 96);
    Color neutralColor = new Color(127, 140, 141);
    Color bgColor = new Color(245, 246, 250);
    Color textColor = new Color(44, 62, 80);

    public PatientForm(String role) {
        this.userRole = role;

        setTitle("Patient Management");
        setSize(1100, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(bgColor);

        JLabel header = new JLabel("Patient Management", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(primaryColor);
        header.setBorder(new EmptyBorder(15, 10, 15, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(bgColor);
        JLabel searchLabel = new JLabel("Search (Name, UHID or Contact):");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchLabel.setForeground(textColor);
        searchField = new JTextField(20);
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setBackground(bgColor);
        topWrap.add(header, BorderLayout.NORTH);
        topWrap.add(searchPanel, BorderLayout.SOUTH);
        add(topWrap, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(primaryColor, 1), "Patient Details",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), primaryColor));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(styledLabel("Patient ID:", labelFont), gbc);
        idField = new JTextField(12);
        idField.setEditable(false);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("UHID:", labelFont), gbc);
        uhidField = new JTextField(12);
        uhidField.setEditable(false);
        gbc.gridx = 3;
        formPanel.add(uhidField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(styledLabel("Name:", labelFont), gbc);
        nameField = new JTextField(12);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Age:", labelFont), gbc);
        ageField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(ageField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(styledLabel("Gender:", labelFont), gbc);
        genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        gbc.gridx = 1;
        formPanel.add(genderBox, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Contact:", labelFont), gbc);
        contactField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(contactField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(styledLabel("Disease (current visit):", labelFont), gbc);
        diseaseField = new JTextField(12);
        gbc.gridx = 1;
        formPanel.add(diseaseField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Allergies:", labelFont), gbc);
        allergiesField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(allergiesField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(styledLabel("Insurance Provider:", labelFont), gbc);
        insuranceProviderField = new JTextField(12);
        gbc.gridx = 1;
        formPanel.add(insuranceProviderField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Policy No:", labelFont), gbc);
        insurancePolicyField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(insurancePolicyField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(styledLabel("Room No:", labelFont), gbc);
        roomField = new JTextField(12);
        gbc.gridx = 1;
        formPanel.add(roomField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Status:", labelFont), gbc);
        statusBox = new JComboBox<>(new String[]{"Admitted", "Discharged"});
        gbc.gridx = 3;
        formPanel.add(statusBox, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(styledLabel("Admission Date:", labelFont), gbc);
        SpinnerDateModel admModel = new SpinnerDateModel();
        admissionSpinner = new JSpinner(admModel);
        admissionSpinner.setEditor(new JSpinner.DateEditor(admissionSpinner, "yyyy-MM-dd"));
        admissionSpinner.setValue(new Date());
        gbc.gridx = 1;
        formPanel.add(admissionSpinner, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Discharge Date:", labelFont), gbc);
        SpinnerDateModel disModel = new SpinnerDateModel();
        dischargeSpinner = new JSpinner(disModel);
        dischargeSpinner.setEditor(new JSpinner.DateEditor(dischargeSpinner, "yyyy-MM-dd"));
        dischargeSpinner.setValue(new Date());
        dischargeSpinner.setEnabled(false);
        gbc.gridx = 3;
        formPanel.add(dischargeSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        formPanel.add(styledLabel("Reason for Admission:", labelFont), gbc);
        reasonField = new JTextField(12);
        gbc.gridx = 1; gbc.gridwidth = 3;
        formPanel.add(reasonField, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 8;
        formPanel.add(styledLabel("Surgery Done?", labelFont), gbc);
        surgeryBox = new JComboBox<>(new String[]{"No", "Yes"});
        gbc.gridx = 1;
        formPanel.add(surgeryBox, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Surgery Details:", labelFont), gbc);
        surgeryDetailsField = new JTextField(12);
        surgeryDetailsField.setEnabled(false);
        gbc.gridx = 3;
        formPanel.add(surgeryDetailsField, gbc);

        statusBox.addActionListener(ev ->
                dischargeSpinner.setEnabled("Discharged".equals(statusBox.getSelectedItem()) && !"Receptionist".equals(userRole)));
        surgeryBox.addActionListener(ev ->
                surgeryDetailsField.setEnabled("Yes".equals(surgeryBox.getSelectedItem()) && !"Receptionist".equals(userRole)));

        model = new DefaultTableModel(new String[]{
                "ID", "UHID", "Name", "Age", "Gender", "Disease", "Contact",
                "Allergies", "Insurance Provider", "Policy No",
                "Room", "Admission", "Discharge", "Reason", "Surgery", "Surgery Details", "Status"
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
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(1050, 220));

        JPanel centerWrap = new JPanel(new BorderLayout(10, 10));
        centerWrap.setBackground(bgColor);
        centerWrap.add(formPanel, BorderLayout.NORTH);
        centerWrap.add(scrollPane, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    loadPatientDetails(Integer.parseInt(model.getValueAt(row, 0).toString()));
                }
                if (e.getClickCount() == 2 && row >= 0) {
                    showHistory(Integer.parseInt(model.getValueAt(row, 0).toString()), model.getValueAt(row, 2).toString());
                }
            }
        });

        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filterPatients(searchField.getText());
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));
        btnPanel.setBackground(bgColor);

        addBtn = createStyledButton("Add", successColor);
        updateBtn = createStyledButton("Update", secondaryColor);
        deleteBtn = createStyledButton("Delete", dangerColor);
        clearBtn = createStyledButton("Clear", neutralColor);
        historyBtn = createStyledButton("View History", primaryColor);

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(historyBtn);
        btnPanel.add(clearBtn);

        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        clearBtn.addActionListener(this);
        historyBtn.addActionListener(this);

        add(btnPanel, BorderLayout.SOUTH);

        loadPatients();
        applyRolePermissions();
        setVisible(true);
    }

    public PatientForm() {
        this("Admin");
    }

    void applyRolePermissions() {
        if ("Receptionist".equals(userRole)) {
            diseaseField.setEnabled(false);
            reasonField.setEnabled(false);
            surgeryBox.setEnabled(false);
            surgeryDetailsField.setEnabled(false);
            statusBox.setEnabled(false);
            admissionSpinner.setEnabled(false);
            dischargeSpinner.setEnabled(false);
            deleteBtn.setEnabled(false);
        } else if ("Doctor".equals(userRole)) {
            deleteBtn.setEnabled(false);
        }
    }

    private JLabel styledLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(textColor);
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

    String generateUHID(Connection con) throws SQLException {
        int year = Calendar.getInstance().get(Calendar.YEAR);
        String prefix = "HMS-" + year + "-";

        String query = "SELECT uhid FROM patients WHERE uhid LIKE ? ORDER BY patient_id DESC LIMIT 1";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, prefix + "%");
        ResultSet rs = ps.executeQuery();

        int nextNumber = 1;
        if (rs.next()) {
            String lastUhid = rs.getString("uhid");
            String numberPart = lastUhid.substring(lastUhid.lastIndexOf("-") + 1);
            nextNumber = Integer.parseInt(numberPart) + 1;
        }
        return prefix + String.format("%05d", nextNumber);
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

    void loadPatients() {
        model.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM patients");
            addRowsFromResultSet(rs);
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void filterPatients(String keyword) {
        model.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT * FROM patients WHERE name LIKE ? OR contact LIKE ? OR uhid LIKE ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            addRowsFromResultSet(rs);
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void addRowsFromResultSet(ResultSet rs) throws SQLException {
        while (rs.next()) {
            model.addRow(new Object[]{
                    rs.getInt("patient_id"),
                    rs.getString("uhid"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("disease"),
                    rs.getString("contact"),
                    rs.getString("allergies"),
                    rs.getString("insurance_provider"),
                    rs.getString("insurance_policy_no"),
                    rs.getString("room_no"),
                    rs.getDate("admission_date"),
                    rs.getDate("discharge_date"),
                    rs.getString("admission_reason"),
                    rs.getString("surgery_done"),
                    rs.getString("surgery_details"),
                    rs.getString("status")
            });
        }
    }

    void loadPatientDetails(int patientId) {
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT * FROM patients WHERE patient_id=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                idField.setText(String.valueOf(rs.getInt("patient_id")));
                uhidField.setText(rs.getString("uhid"));
                nameField.setText(rs.getString("name"));
                ageField.setText(String.valueOf(rs.getInt("age")));
                genderBox.setSelectedItem(rs.getString("gender"));
                diseaseField.setText(rs.getString("disease"));
                contactField.setText(rs.getString("contact"));
                allergiesField.setText(safe(rs.getString("allergies")));
                insuranceProviderField.setText(safe(rs.getString("insurance_provider")));
                insurancePolicyField.setText(safe(rs.getString("insurance_policy_no")));
                roomField.setText(safe(rs.getString("room_no")));
                setSpinnerFromString(admissionSpinner, safe(rs.getDate("admission_date")));
                setSpinnerFromString(dischargeSpinner, safe(rs.getDate("discharge_date")));
                reasonField.setText(safe(rs.getString("admission_reason")));
                String surgery = safe(rs.getString("surgery_done"));
                surgeryBox.setSelectedItem(surgery.isEmpty() ? "No" : surgery);
                surgeryDetailsField.setText(safe(rs.getString("surgery_details")));
                String status = safe(rs.getString("status"));
                statusBox.setSelectedItem(status.isEmpty() ? "Admitted" : status);

                if (!"Receptionist".equals(userRole)) {
                    dischargeSpinner.setEnabled("Discharged".equals(statusBox.getSelectedItem()));
                    surgeryDetailsField.setEnabled("Yes".equals(surgeryBox.getSelectedItem()));
                }
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void clearFields() {
        idField.setText("");
        uhidField.setText("");
        nameField.setText("");
        ageField.setText("");
        diseaseField.setText("");
        contactField.setText("");
        allergiesField.setText("");
        insuranceProviderField.setText("");
        insurancePolicyField.setText("");
        roomField.setText("");
        reasonField.setText("");
        surgeryDetailsField.setText("");
        genderBox.setSelectedIndex(0);
        surgeryBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        admissionSpinner.setValue(new Date());
        dischargeSpinner.setValue(new Date());
        if (!"Receptionist".equals(userRole)) {
            dischargeSpinner.setEnabled(false);
            surgeryDetailsField.setEnabled(false);
        }
    }

    void showHistory(int patientId, String patientName) {
        JDialog dialog = new JDialog(this, "Medical History - " + patientName, true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);

        DefaultTableModel histModel = new DefaultTableModel(new String[]{"Date", "Disease", "Doctor", "Notes"}, 0);
        JTable histTable = new JTable(histModel);
        histTable.setRowHeight(24);
        histTable.getTableHeader().setBackground(primaryColor);
        histTable.getTableHeader().setForeground(Color.WHITE);

        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT h.visit_date, h.disease, d.name AS doctor_name, h.notes " +
                           "FROM medical_history h " +
                           "LEFT JOIN doctors d ON h.doctor_id = d.doctor_id " +
                           "WHERE h.patient_id = ? ORDER BY h.visit_date DESC";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                histModel.addRow(new Object[]{
                        rs.getDate("visit_date"), rs.getString("disease"),
                        rs.getString("doctor_name") == null ? "-" : rs.getString("doctor_name"),
                        rs.getString("notes") == null ? "" : rs.getString("notes")
                });
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        if (histModel.getRowCount() == 0) {
            dialog.add(new JLabel("No visit history recorded yet.", SwingConstants.CENTER), BorderLayout.CENTER);
        } else {
            dialog.add(new JScrollPane(histTable), BorderLayout.CENTER);
        }
        dialog.setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            Connection con = DBConnection.getConnection();
            SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");

            if (e.getSource() == addBtn) {
                String contact = contactField.getText().trim();

                String checkQuery = "SELECT patient_id, name FROM patients WHERE contact = ?";
                PreparedStatement checkPs = con.prepareStatement(checkQuery);
                checkPs.setString(1, contact);
                ResultSet checkRs = checkPs.executeQuery();

                if (checkRs.next()) {
                    int existingId = checkRs.getInt("patient_id");
                    String existingName = checkRs.getString("name");

                    int choice = JOptionPane.showConfirmDialog(this,
                        "A patient with this contact already exists:\n" +
                        existingName + " (ID: " + existingId + ")\n\n" +
                        "Add this as a NEW VISIT for them instead?",
                        "Existing Patient Found", JOptionPane.YES_NO_OPTION);

                    if (choice == JOptionPane.YES_OPTION) {
                        String updateQuery = "UPDATE patients SET disease=?, room_no=?, admission_date=?, " +
                                "discharge_date=?, admission_reason=?, surgery_done=?, surgery_details=?, status=? " +
                                "WHERE patient_id=?";
                        PreparedStatement ups = con.prepareStatement(updateQuery);
                        ups.setString(1, diseaseField.getText());
                        ups.setString(2, roomField.getText());
                        ups.setDate(3, java.sql.Date.valueOf(sqlDateFormat.format((Date) admissionSpinner.getValue())));
                        if (dischargeSpinner.isEnabled()) {
                            ups.setDate(4, java.sql.Date.valueOf(sqlDateFormat.format((Date) dischargeSpinner.getValue())));
                        } else {
                            ups.setNull(4, Types.DATE);
                        }
                        ups.setString(5, reasonField.getText());
                        ups.setString(6, surgeryBox.getSelectedItem().toString());
                        ups.setString(7, surgeryDetailsField.getText());
                        ups.setString(8, statusBox.getSelectedItem().toString());
                        ups.setInt(9, existingId);
                        ups.executeUpdate();

                        String histQuery = "INSERT INTO medical_history (patient_id, visit_date, disease) VALUES (?, CURDATE(), ?)";
                        PreparedStatement hps = con.prepareStatement(histQuery);
                        hps.setInt(1, existingId);
                        hps.setString(2, diseaseField.getText());
                        hps.executeUpdate();

                        JOptionPane.showMessageDialog(this, "New visit added to " + existingName + "'s history!");
                    }
                    con.close();
                    clearFields();
                    loadPatients();
                    return;
                }

                String newUhid = generateUHID(con);

                String query = "INSERT INTO patients " +
                        "(uhid, name, age, gender, disease, contact, allergies, insurance_provider, insurance_policy_no, " +
                        "room_no, admission_date, discharge_date, admission_reason, surgery_done, surgery_details, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, newUhid);
                ps.setString(2, nameField.getText());
                ps.setInt(3, Integer.parseInt(ageField.getText()));
                ps.setString(4, genderBox.getSelectedItem().toString());
                ps.setString(5, diseaseField.getText());
                ps.setString(6, contact);
                ps.setString(7, allergiesField.getText());
                ps.setString(8, insuranceProviderField.getText());
                ps.setString(9, insurancePolicyField.getText());
                ps.setString(10, roomField.getText());
                ps.setDate(11, java.sql.Date.valueOf(sqlDateFormat.format((Date) admissionSpinner.getValue())));
                if (dischargeSpinner.isEnabled()) {
                    ps.setDate(12, java.sql.Date.valueOf(sqlDateFormat.format((Date) dischargeSpinner.getValue())));
                } else {
                    ps.setNull(12, Types.DATE);
                }
                ps.setString(13, reasonField.getText());
                ps.setString(14, surgeryBox.getSelectedItem().toString());
                ps.setString(15, surgeryDetailsField.getText());
                ps.setString(16, statusBox.getSelectedItem().toString());
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    int newId = keys.getInt(1);
                    String histQuery = "INSERT INTO medical_history (patient_id, visit_date, disease) VALUES (?, CURDATE(), ?)";
                    PreparedStatement hps = con.prepareStatement(histQuery);
                    hps.setInt(1, newId);
                    hps.setString(2, diseaseField.getText());
                    hps.executeUpdate();
                }
                JOptionPane.showMessageDialog(this, "Patient Added! UHID: " + newUhid);
            }

            else if (e.getSource() == updateBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a patient first!");
                    return;
                }
                String query = "UPDATE patients SET name=?, age=?, gender=?, disease=?, contact=?, " +
                        "allergies=?, insurance_provider=?, insurance_policy_no=?, room_no=?, admission_date=?, " +
                        "discharge_date=?, admission_reason=?, surgery_done=?, surgery_details=?, status=? WHERE patient_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, nameField.getText());
                ps.setInt(2, Integer.parseInt(ageField.getText()));
                ps.setString(3, genderBox.getSelectedItem().toString());
                ps.setString(4, diseaseField.getText());
                ps.setString(5, contactField.getText());
                ps.setString(6, allergiesField.getText());
                ps.setString(7, insuranceProviderField.getText());
                ps.setString(8, insurancePolicyField.getText());
                ps.setString(9, roomField.getText());
                ps.setDate(10, java.sql.Date.valueOf(sqlDateFormat.format((Date) admissionSpinner.getValue())));
                if (dischargeSpinner.isEnabled()) {
                    ps.setDate(11, java.sql.Date.valueOf(sqlDateFormat.format((Date) dischargeSpinner.getValue())));
                } else {
                    ps.setNull(11, Types.DATE);
                }
                ps.setString(12, reasonField.getText());
                ps.setString(13, surgeryBox.getSelectedItem().toString());
                ps.setString(14, surgeryDetailsField.getText());
                ps.setString(15, statusBox.getSelectedItem().toString());
                ps.setInt(16, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Patient Updated!");
            }

            else if (e.getSource() == deleteBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a patient first!");
                    return;
                }
                String query = "DELETE FROM patients WHERE patient_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Patient Deleted!");
            }

            else if (e.getSource() == historyBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a patient first!");
                    con.close();
                    return;
                }
                showHistory(Integer.parseInt(idField.getText()), nameField.getText());
                con.close();
                return;
            }

            else if (e.getSource() == clearBtn) {
                clearFields();
                con.close();
                return;
            }

            con.close();
            clearFields();
            loadPatients();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new PatientForm();
    }
}