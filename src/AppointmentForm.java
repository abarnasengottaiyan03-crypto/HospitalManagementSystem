import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class AppointmentForm extends JFrame implements ActionListener {

    JTextField idField;
    JSpinner dateSpinner, timeSpinner;
    JComboBox<String> patientBox, doctorBox, visitTypeBox;
    JButton addBtn, deleteBtn, clearBtn;
    JTable table;
    DefaultTableModel model;

    Map<String, Integer> patientMap = new HashMap<>();
    Map<String, Integer> doctorMap = new HashMap<>();

    final String NEW_PATIENT_OPTION = "+ New Patient";

    // ---- Professional clinical palette (matches Patient/Doctor forms) ----
    Color primaryColor = new Color(28, 45, 65);       // Deep navy
    Color accentColor = new Color(41, 128, 185);       // Clinical blue
    Color successColor = new Color(39, 174, 96);       // Muted green
    Color dangerColor = new Color(192, 57, 43);        // Muted red
    Color neutralColor = new Color(127, 140, 141);     // Gray
    Color bgColor = new Color(245, 246, 250);          // Light background
    Color textColor = new Color(44, 62, 80);

    String userRole;

    public AppointmentForm(String role) {
        userRole = role;

        setTitle("Appointment Management");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(bgColor);

        JLabel header = new JLabel("Appointment Management", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(primaryColor);
        header.setBorder(new EmptyBorder(15, 10, 15, 10));
        add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                "Appointment Details",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), primaryColor));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(styledLabel("Appointment ID:", labelFont), gbc);
        idField = new JTextField(10);
        idField.setEditable(false);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Date:", labelFont), gbc);
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        dateSpinner.setValue(new Date());
        gbc.gridx = 3;
        formPanel.add(dateSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(styledLabel("Patient:", labelFont), gbc);
        patientBox = new JComboBox<>();
        gbc.gridx = 1;
        formPanel.add(patientBox, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Time:", labelFont), gbc);
        SpinnerDateModel timeModel = new SpinnerDateModel();
        timeSpinner = new JSpinner(timeModel);
        timeSpinner.setEditor(new JSpinner.DateEditor(timeSpinner, "hh:mm a"));
        timeSpinner.setValue(new Date());
        gbc.gridx = 3;
        formPanel.add(timeSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(styledLabel("Doctor:", labelFont), gbc);
        doctorBox = new JComboBox<>();
        gbc.gridx = 1;
        formPanel.add(doctorBox, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Visit Type:", labelFont), gbc);
        visitTypeBox = new JComboBox<>(new String[]{"Pre-booked", "Walk-in"});
        gbc.gridx = 3;
        formPanel.add(visitTypeBox, gbc);

        model = new DefaultTableModel(
                new String[]{"ID", "Token#", "Patient", "Doctor", "Date", "Time", "Type"}, 0);
        table = new JTable(model) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(new Color(230, 230, 230));
        table.setSelectionBackground(new Color(214, 234, 248));
        table.setSelectionForeground(textColor);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(primaryColor);
        table.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(950, 220));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));

        JPanel centerWrap = new JPanel(new BorderLayout(10, 10));
        centerWrap.setBackground(bgColor);
        centerWrap.add(formPanel, BorderLayout.NORTH);
        centerWrap.add(scrollPane, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    idField.setText(model.getValueAt(row, 0).toString());
                    patientBox.setSelectedItem(model.getValueAt(row, 2).toString());
                    doctorBox.setSelectedItem(model.getValueAt(row, 3).toString());
                    visitTypeBox.setSelectedItem(model.getValueAt(row, 6).toString());
                }
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));
        btnPanel.setBackground(bgColor);

        addBtn = createStyledButton("Book Appointment", successColor, false);
        deleteBtn = createStyledButton("Cancel Appointment", dangerColor, false);
        clearBtn = createStyledButton("Clear", neutralColor, true);

        btnPanel.add(addBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        addBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        add(btnPanel, BorderLayout.SOUTH);

        loadPatientsAndDoctors();
        loadAppointments();

        patientBox.addActionListener(ev -> {
            if (NEW_PATIENT_OPTION.equals(patientBox.getSelectedItem())) {
                openNewPatientDialog();
            }
        });

        applyRolePermissions();
        setVisible(true);
    }

    public AppointmentForm() {
        this("Admin");
    }

    private void applyRolePermissions() {
        if ("Receptionist".equals(userRole)) {
            deleteBtn.setEnabled(false);
        } else if ("Doctor".equals(userRole)) {
            deleteBtn.setEnabled(false);
        }
        // Admin: full access
    }

    private JLabel styledLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(textColor);
        return label;
    }

    private JButton createStyledButton(String text, Color color, boolean outlined) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (outlined) {
            btn.setForeground(new Color(80, 80, 80));
            btn.setBackground(Color.WHITE);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    new EmptyBorder(9, 21, 9, 21)));
        } else {
            btn.setForeground(Color.WHITE);
            btn.setBackground(color);
            btn.setBorder(new EmptyBorder(10, 22, 10, 22));
        }
        return btn;
    }

    void loadPatientsAndDoctors() {
        patientBox.removeAllItems();
        doctorBox.removeAllItems();
        patientMap.clear();
        doctorMap.clear();
        patientBox.addItem(NEW_PATIENT_OPTION);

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

            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading patients/doctors: " + ex.getMessage());
        }
    }

    void openNewPatientDialog() {
        JTextField nameF = new JTextField();
        JTextField ageF = new JTextField();
        JComboBox<String> genderF = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JTextField diseaseF = new JTextField();
        JTextField contactF = new JTextField();

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));
        panel.add(new JLabel("Name:")); panel.add(nameF);
        panel.add(new JLabel("Age:")); panel.add(ageF);
        panel.add(new JLabel("Gender:")); panel.add(genderF);
        panel.add(new JLabel("Disease:")); panel.add(diseaseF);
        panel.add(new JLabel("Contact:")); panel.add(contactF);

        int result = JOptionPane.showConfirmDialog(this, panel, "Register New Patient",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameF.getText().trim();
            String ageText = ageF.getText().trim();
            String contact = contactF.getText().trim();

            if (name.isEmpty() || ageText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and Age are required!");
                patientBox.setSelectedIndex(0);
                return;
            }

            try {
                Connection con = DBConnection.getConnection();

                String checkQuery = "SELECT patient_id, name FROM patients WHERE contact = ?";
                PreparedStatement checkPs = con.prepareStatement(checkQuery);
                checkPs.setString(1, contact);
                ResultSet checkRs = checkPs.executeQuery();

                if (checkRs.next()) {
                    JOptionPane.showMessageDialog(this,
                            "A patient with this contact already exists!\nPatient: " +
                            checkRs.getString("name") + " (ID: " + checkRs.getInt("patient_id") + ")\n" +
                            "Please select them from the dropdown instead.",
                            "Duplicate Patient", JOptionPane.WARNING_MESSAGE);
                    con.close();
                    patientBox.setSelectedIndex(0);
                    return;
                }

                String query = "INSERT INTO patients (name, age, gender, disease, contact) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, name);
                ps.setInt(2, Integer.parseInt(ageText));
                ps.setString(3, genderF.getSelectedItem().toString());
                ps.setString(4, diseaseF.getText());
                ps.setString(5, contact);
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                int newId = -1;
                if (keys.next()) {
                    newId = keys.getInt(1);
                }
                con.close();

                JOptionPane.showMessageDialog(this, "New Patient Registered!");
                loadPatientsAndDoctors();
                patientMap.put(name, newId);
                patientBox.setSelectedItem(name);

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error registering patient: " + ex.getMessage());
                patientBox.setSelectedIndex(0);
            }
        } else {
            patientBox.setSelectedIndex(0);
        }
    }

    void loadAppointments() {
        model.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT a.appointment_id, a.token_number, p.name AS pname, d.name AS dname, " +
                    "a.appointment_date, a.appointment_time, a.visit_type " +
                    "FROM appointments a " +
                    "JOIN patients p ON a.patient_id = p.patient_id " +
                    "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                    "ORDER BY a.appointment_date, a.appointment_time";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("appointment_id"),
                        rs.getInt("token_number"),
                        rs.getString("pname"),
                        rs.getString("dname"),
                        rs.getDate("appointment_date"),
                        rs.getTime("appointment_time"),
                        rs.getString("visit_type")
                });
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading appointments: " + ex.getMessage());
        }
    }

    void clearFields() {
        idField.setText("");
        dateSpinner.setValue(new Date());
        timeSpinner.setValue(new Date());
        visitTypeBox.setSelectedIndex(0);
        if (patientBox.getItemCount() > 0) patientBox.setSelectedIndex(0);
        if (doctorBox.getItemCount() > 0) doctorBox.setSelectedIndex(0);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            Connection con = DBConnection.getConnection();

            if (e.getSource() == addBtn) {
                String patientName = (String) patientBox.getSelectedItem();
                String doctorName = (String) doctorBox.getSelectedItem();
                String visitType = (String) visitTypeBox.getSelectedItem();

                if (patientName == null || NEW_PATIENT_OPTION.equals(patientName) || doctorName == null) {
                    JOptionPane.showMessageDialog(this, "Please select a patient and doctor!");
                    con.close();
                    return;
                }

                Date selectedDate = (Date) dateSpinner.getValue();
                Date selectedTime = (Date) timeSpinner.getValue();

                Calendar today = Calendar.getInstance();
                today.set(Calendar.HOUR_OF_DAY, 0);
                today.set(Calendar.MINUTE, 0);
                today.set(Calendar.SECOND, 0);
                today.set(Calendar.MILLISECOND, 0);

                Calendar chosen = Calendar.getInstance();
                chosen.setTime(selectedDate);
                chosen.set(Calendar.HOUR_OF_DAY, 0);
                chosen.set(Calendar.MINUTE, 0);
                chosen.set(Calendar.SECOND, 0);
                chosen.set(Calendar.MILLISECOND, 0);

                if (chosen.before(today)) {
                    JOptionPane.showMessageDialog(this, "You cannot book an appointment in the past!",
                            "Invalid Date", JOptionPane.ERROR_MESSAGE);
                    con.close();
                    return;
                }

                SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat sqlTimeFormat = new SimpleDateFormat("HH:mm:ss");
                String checkDateStr = sqlDateFormat.format(selectedDate);
                String checkTimeStr = sqlTimeFormat.format(selectedTime);

                String conflictQuery = "SELECT COUNT(*) FROM appointments " +
                        "WHERE doctor_id=? AND appointment_date=? AND appointment_time=?";
                PreparedStatement checkPs = con.prepareStatement(conflictQuery);
                checkPs.setInt(1, doctorMap.get(doctorName));
                checkPs.setDate(2, java.sql.Date.valueOf(checkDateStr));
                checkPs.setTime(3, java.sql.Time.valueOf(checkTimeStr));
                ResultSet checkRs = checkPs.executeQuery();
                checkRs.next();

                if (checkRs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this,
                            "This doctor already has an appointment at that exact date & time!\n" +
                            "Please choose a different time.",
                            "Booking Conflict", JOptionPane.WARNING_MESSAGE);
                    con.close();
                    return;
                }

                String tokenQuery = "SELECT COUNT(*) FROM appointments WHERE doctor_id=? AND appointment_date=?";
                PreparedStatement tokenPs = con.prepareStatement(tokenQuery);
                tokenPs.setInt(1, doctorMap.get(doctorName));
                tokenPs.setDate(2, java.sql.Date.valueOf(checkDateStr));
                ResultSet tokenRs = tokenPs.executeQuery();
                tokenRs.next();
                int tokenNumber = tokenRs.getInt(1) + 1;

                String query = "INSERT INTO appointments " +
                        "(patient_id, doctor_id, appointment_date, appointment_time, visit_type, token_number) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, patientMap.get(patientName));
                ps.setInt(2, doctorMap.get(doctorName));
                ps.setDate(3, java.sql.Date.valueOf(checkDateStr));
                ps.setTime(4, java.sql.Time.valueOf(checkTimeStr));
                ps.setString(5, visitType);
                ps.setInt(6, tokenNumber);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Appointment Booked!\nToken Number: " + tokenNumber);
            }

            else if (e.getSource() == deleteBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select an appointment first!");
                    con.close();
                    return;
                }
                String query = "DELETE FROM appointments WHERE appointment_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Appointment Cancelled!");
            }

            else if (e.getSource() == clearBtn) {
                clearFields();
                con.close();
                return;
            }

            con.close();
            clearFields();
            loadAppointments();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new AppointmentForm("Admin");
    }
}