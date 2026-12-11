import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CalendarView extends JFrame implements ActionListener {

    JSpinner dateSpinner;
    JButton viewBtn, todayBtn;
    JTable table;
    DefaultTableModel model;

    Color primaryColor = new Color(41, 128, 185);

    public CalendarView() {
        setTitle("Appointment Calendar View");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        JLabel header = new JLabel("Appointment Calendar", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(primaryColor);
        header.setBorder(new EmptyBorder(15, 10, 15, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        topPanel.setBackground(Color.WHITE);

        JLabel dateLabel = new JLabel("Select Date:");
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setValue(new Date());

        todayBtn = createStyledButton("Today", new Color(149, 165, 166));
        viewBtn = createStyledButton("View Appointments", primaryColor);

        topPanel.add(dateLabel);
        topPanel.add(dateSpinner);
        topPanel.add(todayBtn);
        topPanel.add(viewBtn);

        JPanel headerWrap = new JPanel(new BorderLayout());
        headerWrap.setBackground(Color.WHITE);
        headerWrap.add(header, BorderLayout.NORTH);
        headerWrap.add(topPanel, BorderLayout.SOUTH);
        add(headerWrap, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Time", "Token#", "Patient", "Doctor", "Type"}, 0);
        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(primaryColor);
        table.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        viewBtn.addActionListener(this);
        todayBtn.addActionListener(this);

        loadAppointmentsForDate(new Date());
        setVisible(true);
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

    void loadAppointmentsForDate(Date date) {
        model.setRowCount(0);
        try {
            SimpleDateFormat sqlFormat = new SimpleDateFormat("yyyy-MM-dd");
            String dateStr = sqlFormat.format(date);

            Connection con = DBConnection.getConnection();
            String query = "SELECT a.appointment_time, a.token_number, p.name AS pname, d.name AS dname, a.visit_type " +
                            "FROM appointments a " +
                            "JOIN patients p ON a.patient_id = p.patient_id " +
                            "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                            "WHERE a.appointment_date = ? " +
                            "ORDER BY a.appointment_time";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setDate(1, java.sql.Date.valueOf(dateStr));
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getTime("appointment_time"),
                        rs.getInt("token_number"),
                        rs.getString("pname"),
                        rs.getString("dname"),
                        rs.getString("visit_type")
                });
            }
            con.close();

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No appointments found for " + dateStr, "No Appointments", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == viewBtn) {
            loadAppointmentsForDate((Date) dateSpinner.getValue());
        } else if (e.getSource() == todayBtn) {
            dateSpinner.setValue(new Date());
            loadAppointmentsForDate(new Date());
        }
    }

    public static void main(String[] args) {
        new CalendarView();
    }
}