import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class DoctorForm extends JFrame implements ActionListener {

    JTextField idField, nameField, specializationField, contactField;
    JButton addBtn, updateBtn, deleteBtn, clearBtn;
    JTable table;
    DefaultTableModel model;
    String userRole; // NEW

    Color primaryColor = new Color(28, 45, 65);
    Color accentColor = new Color(52, 152, 219);
    Color dangerColor = new Color(192, 57, 43);
    Color neutralColor = new Color(149, 165, 166);

    public DoctorForm(String role) {
        this.userRole = role;

        setTitle("Doctor Management");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        JLabel header = new JLabel("Doctor Management", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(primaryColor);
        header.setBorder(new EmptyBorder(15, 10, 15, 10));
        add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1), "Doctor Details",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), primaryColor));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(styledLabel("Doctor ID:", labelFont), gbc);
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
        formPanel.add(styledLabel("Specialization:", labelFont), gbc);
        specializationField = new JTextField(12);
        gbc.gridx = 1;
        formPanel.add(specializationField, gbc);

        gbc.gridx = 2;
        formPanel.add(styledLabel("Contact:", labelFont), gbc);
        contactField = new JTextField(12);
        gbc.gridx = 3;
        formPanel.add(contactField, gbc);

        model = new DefaultTableModel(new String[]{"ID", "Name", "Specialization", "Contact"}, 0);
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
        scrollPane.setPreferredSize(new Dimension(800, 220));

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
                    specializationField.setText(model.getValueAt(row, 2).toString());
                    contactField.setText(model.getValueAt(row, 3).toString());
                }
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));
        btnPanel.setBackground(Color.WHITE);

        addBtn = createStyledButton("Add", accentColor, false);
        updateBtn = createStyledButton("Update", accentColor, false);
        deleteBtn = createStyledButton("Delete", dangerColor, false);
        clearBtn = createStyledButton("Clear", neutralColor, true);

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        add(btnPanel, BorderLayout.SOUTH);

        loadDoctors();
        applyRolePermissions(); // NEW
        setVisible(true);
    }

    // NEW: fallback constructor
    public DoctorForm() {
        this("Admin");
    }

    // NEW: only Admin can add/edit/delete; Doctor & Receptionist = view-only
    void applyRolePermissions() {
        if (!"Admin".equals(userRole)) {
            nameField.setEnabled(false);
            specializationField.setEnabled(false);
            contactField.setEnabled(false);
            addBtn.setEnabled(false);
            updateBtn.setEnabled(false);
            deleteBtn.setEnabled(false);
            setTitle("Doctor Management (View Only)");
        }
    }

    private JLabel styledLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }

    private JButton createStyledButton(String text, Color color, boolean outlined) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 22, 10, 22));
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
        }
        return btn;
    }

    void loadDoctors() {
        model.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM doctors");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("doctor_id"),
                        rs.getString("name"),
                        rs.getString("specialization"),
                        rs.getString("contact")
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
        specializationField.setText("");
        contactField.setText("");
    }

    public void actionPerformed(ActionEvent e) {
        try {
            Connection con = DBConnection.getConnection();

            if (e.getSource() == addBtn) {
                String query = "INSERT INTO doctors (name, specialization, contact) VALUES (?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, nameField.getText());
                ps.setString(2, specializationField.getText());
                ps.setString(3, contactField.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Doctor Added!");
            }

            else if (e.getSource() == updateBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a doctor first!");
                    return;
                }
                String query = "UPDATE doctors SET name=?, specialization=?, contact=? WHERE doctor_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, nameField.getText());
                ps.setString(2, specializationField.getText());
                ps.setString(3, contactField.getText());
                ps.setInt(4, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Doctor Updated!");
            }

            else if (e.getSource() == deleteBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a doctor first!");
                    return;
                }
                String query = "DELETE FROM doctors WHERE doctor_id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Doctor Deleted!");
            }

            else if (e.getSource() == clearBtn) {
                clearFields();
                con.close();
                return;
            }

            con.close();
            clearFields();
            loadDoctors();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new DoctorForm("Admin");
    }
}