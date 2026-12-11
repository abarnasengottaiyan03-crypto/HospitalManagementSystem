import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Dashboard extends JFrame implements ActionListener {

    JButton patientBtn, doctorBtn, appointmentBtn, pharmacyBtn,
            labCatalogBtn, labOrderBtn, wardBedBtn, bedAllocBtn, logoutBtn;
    String userRole;

    // ---- Classic clinical color palette ----
    Color sidebarColor = UITheme.PRIMARY_DARK;
    Color sidebarHover = UITheme.PRIMARY;
    Color sidebarActive = UITheme.PRIMARY_LIGHT;
    Color accentColor = UITheme.PRIMARY;
    Color contentBg = UITheme.BACKGROUND;
    Color cardBorder = UITheme.BORDER;
    public Dashboard(String role) {
        this.userRole = role;

        setTitle("Hospital Management System - Dashboard");
        setSize(1150, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);

        setVisible(true);
    }

    // ================= SIDEBAR =================
    JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(sidebarColor);
        sidebar.setPreferredSize(new Dimension(250, getHeight()));

        // Logo / branding block
        JPanel logoPanel = new JPanel();
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setBackground(sidebarColor);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(28, 20, 20, 20));
        logoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoIcon = new JLabel("⚕ HMS");
        logoIcon.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logoIcon.setForeground(Color.WHITE);
        logoIcon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoSub = new JLabel("Hospital Management System");
        logoSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        logoSub.setForeground(new Color(160, 180, 200));
        logoSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoSub.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        logoPanel.add(logoIcon);
        logoPanel.add(logoSub);
        sidebar.add(logoPanel);

        sidebar.add(sectionDivider());
        sidebar.add(sectionLabel("PATIENT CARE"));
        patientBtn = createSidebarButton("👤  Manage Patients");
        appointmentBtn = createSidebarButton("📅  Appointments");
        wardBedBtn = createSidebarButton("🛏  Ward & Bed Setup");
        bedAllocBtn = createSidebarButton("🏥  Bed Allocation");
        sidebar.add(patientBtn);
        sidebar.add(appointmentBtn);
        sidebar.add(wardBedBtn);
        sidebar.add(bedAllocBtn);

        sidebar.add(sectionDivider());
        sidebar.add(sectionLabel("CLINICAL STAFF"));
        doctorBtn = createSidebarButton("🩺  Manage Doctors");
        sidebar.add(doctorBtn);

        sidebar.add(sectionDivider());
        sidebar.add(sectionLabel("PHARMACY & LAB"));
        pharmacyBtn = createSidebarButton("💊  Pharmacy Stock");
        labCatalogBtn = createSidebarButton("🧪  Lab Test Catalog");
        labOrderBtn = createSidebarButton("📋  Lab Orders & Results");
        sidebar.add(pharmacyBtn);
        sidebar.add(labCatalogBtn);
        sidebar.add(labOrderBtn);

        sidebar.add(Box.createVerticalGlue());

        sidebar.add(sectionDivider());
        logoutBtn = createSidebarButton("⏻  Logout");
        logoutBtn.setForeground(new Color(231, 130, 120));
        sidebar.add(logoutBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        return sidebar;
    }

    JLabel sectionLabel(String text) {
        JLabel label = new JLabel("  " + text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(new Color(120, 145, 170));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(14, 6, 6, 0));
        return label;
    }

    JPanel sectionDivider() {
        JPanel divider = new JPanel();
        divider.setBackground(sidebarColor);
        divider.setMaximumSize(new Dimension(250, 1));
        divider.setPreferredSize(new Dimension(250, 1));
        return divider;
    }

    JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(sidebarColor);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(250, 46));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 10));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(sidebarHover); }
            public void mouseExited(MouseEvent e) { btn.setBackground(sidebarColor); }
        });

        btn.addActionListener(this);
        return btn;
    }

    // ================= MAIN CONTENT =================
    JPanel buildContent() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(contentBg);

        // ---- Top bar ----
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, cardBorder),
                BorderFactory.createEmptyBorder(0, 25, 0, 25)
        ));
        topBar.setPreferredSize(new Dimension(100, 64));

        JLabel pageTitle = new JLabel("Dashboard Overview");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        pageTitle.setForeground(new Color(30, 40, 50));
        topBar.add(pageTitle, BorderLayout.WEST);

        JPanel userBadge = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        userBadge.setBackground(Color.WHITE);
        JLabel roleTag = new JLabel(userRole + "  ");
        roleTag.setFont(new Font("Segoe UI", Font.BOLD, 13));
        roleTag.setForeground(accentColor);
        roleTag.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        roleTag.setOpaque(true);
        roleTag.setBackground(new Color(224, 238, 250));
        userBadge.add(roleTag);
        topBar.add(userBadge, BorderLayout.EAST);

        contentPanel.add(topBar, BorderLayout.NORTH);

        // ---- Body: stat cards + welcome message ----
        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setBackground(contentBg);
        body.setBorder(new EmptyBorder(25, 30, 30, 30));

        body.add(buildStatCards(), BorderLayout.NORTH);
        body.add(buildWelcomeCard(), BorderLayout.CENTER);

        contentPanel.add(body, BorderLayout.CENTER);
        return contentPanel;
    }

    JPanel buildStatCards() {
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 18, 0));
        statsRow.setBackground(contentBg);

        statsRow.add(statCard("Total Patients", getCount("SELECT COUNT(*) FROM patients"), new Color(41, 128, 185)));
        statsRow.add(statCard("Total Doctors", getCount("SELECT COUNT(*) FROM doctors"), new Color(39, 174, 96)));
        statsRow.add(statCard("Today's Appointments",
                getCount("SELECT COUNT(*) FROM appointments WHERE appointment_date = CURDATE()"),
                new Color(230, 126, 34)));
        statsRow.add(statCard("Available Beds",
                getCount("SELECT COUNT(*) FROM beds WHERE status='Available'"),
                new Color(142, 68, 173)));

        return statsRow;
    }

    JPanel statCard(String label, String value, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cardBorder, 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JPanel stripe = new JPanel();
        stripe.setBackground(accent);
        stripe.setMaximumSize(new Dimension(40, 4));
        stripe.setPreferredSize(new Dimension(40, 4));
        stripe.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueLabel.setForeground(new Color(30, 40, 50));
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 4, 0));

        JLabel textLabel = new JLabel(label);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textLabel.setForeground(new Color(110, 125, 140));
        textLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(stripe);
        card.add(valueLabel);
        card.add(textLabel);
        return card;
    }

    String getCount(String query) {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);
            if (rs.next()) {
                int val = rs.getInt(1);
                con.close();
                return String.valueOf(val);
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return "-";
    }

    JPanel buildWelcomeCard() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(contentBg);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cardBorder, 1),
                BorderFactory.createEmptyBorder(45, 60, 45, 60)
        ));

        JLabel icon = new JLabel("⚕");
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        icon.setForeground(accentColor);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Welcome to Hospital Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setForeground(new Color(30, 40, 50));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(14, 0, 6, 0));

        JLabel sub = new JLabel("Use the menu on the left to manage patients, staff, pharmacy, and records.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(120, 135, 150));
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(icon);
        card.add(title);
        card.add(sub);

        wrap.add(card);
        return wrap;
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == patientBtn) {
            new PatientForm(userRole);
        } else if (e.getSource() == doctorBtn) {
            new DoctorForm(userRole);
        } else if (e.getSource() == appointmentBtn) {
            new AppointmentForm(userRole);
        } else if (e.getSource() == pharmacyBtn) {
            new PharmacyForm(userRole);
        } else if (e.getSource() == labCatalogBtn) {
            new LabTestCatalogForm(userRole);
        } else if (e.getSource() == labOrderBtn) {
            new LabOrderForm(userRole);
        } else if (e.getSource() == wardBedBtn) {
            new WardBedForm(userRole);
        } else if (e.getSource() == bedAllocBtn) {
            new BedAllocationForm(userRole);
        } else if (e.getSource() == logoutBtn) {
            dispose();
            new LoginForm();
        }
    }

    public static void main(String[] args) {
        new Dashboard("Admin");
    }
}