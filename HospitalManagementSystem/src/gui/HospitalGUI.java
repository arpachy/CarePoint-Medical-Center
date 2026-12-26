package gui;

import exception.RecordNotFoundException;
import exception.SlotUnavailableException;
import exception.UnauthorizedRecordAccessException;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import model.*;
import service.AppointmentService;
import service.HospitalSystem;
import service.RecordSecurityService;
import util.EmergencyAlertThread;
import util.FileManager;

public class HospitalGUI extends JFrame {
    // Emerald & Mint template colors
    private static final Color EMERALD = new Color(34, 169, 134);
    private static final Color EMERALD_DARK = new Color(24, 130, 102);
    private static final Color MINT_SOFT = new Color(230, 249, 243);
    private static final Color BG_WHITE = Color.WHITE;
    private static final Color FOOTER_DARK = new Color(56, 76, 82);
    private static final Color TEXT_DARK = new Color(25, 42, 46);
    private static final Color TEXT_MUTED = new Color(102, 118, 122);
    private static final Color BORDER_LIGHT = new Color(214, 237, 230);

    private HospitalSystem system;
    private AppointmentService appointmentService;
    private RecordSecurityService securityService;

    private User currentUser;
    private JLabel statusUserLabel;
    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private JPanel doctorsGridPanel;

    public HospitalGUI() {
        system = FileManager.loadData();
        if (system == null || system.getDoctors().size() < 50) {
            system = new HospitalSystem();
            seedSampleData();
        }
        appointmentService = new AppointmentService(system);
        securityService = new RecordSecurityService(system);

        setTitle("CarePoint Medical Center - Hospital Management System");
        setSize(1080, 720);
        setMinimumSize(new Dimension(940, 620));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                FileManager.saveData(system);
                dispose();
                System.exit(0);
            }
        });

        setLayout(new BorderLayout());
        add(createNavbar(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(BG_WHITE);

        JScrollPane homeScroll = new JScrollPane(createTemplateHomePage());
        homeScroll.setBorder(null);
        homeScroll.getVerticalScrollBar().setUnitIncrement(16);

        mainContentPanel.add(homeScroll, "HOME");
        mainContentPanel.add(createDoctorsPanel(), "DOCTORS");

        add(mainContentPanel, BorderLayout.CENTER);
        cardLayout.show(mainContentPanel, "HOME");
    }

    // ==================== 50 DOCTORS GENERATOR ====================
    private void seedSampleData() {
        String[] firstNames = {
            "Sarah", "Karim", "Nadia", "Tariq", "Ayesha", "Rafiq", "Sadia", "Imran", "Farhana", "Mehedi",
            "Nusrat", "Sajid", "Tania", "Arif", "Jannat", "Kamrul", "Laila", "Mahmud", "Nasrin", "Omar",
            "Priya", "Rashed", "Salma", "Tanvir", "Zarin"
        };
        String[] lastNames = {
            "Rahman", "Ahmed", "Islam", "Hasan", "Chowdhury", "Hossain", "Siddique", "Khan", "Alam", "Uddin"
        };

        List<String> morningSlots = Arrays.asList("09:00 AM", "10:00 AM", "11:30 AM");
        List<String> eveningSlots = Arrays.asList("02:00 PM", "03:30 PM", "05:00 PM");

        for (int i = 1; i <= 50; i++) {
            String fullName = "Dr. " + firstNames[(i - 1) % firstNames.length] + " "
                    + lastNames[((i - 1) / firstNames.length + (i - 1)) % lastNames.length];
            String email = "doc" + i + "@carepoint.com";
            String phone = String.format("+880-1711-00%04d", i);
            List<String> slots = (i % 2 == 0) ? eveningSlots : morningSlots;

            int specialtyIndex = (i - 1) % 4;
            if (specialtyIndex == 0) {
                system.addDoctor(new Cardiologist(fullName, email, "123", phone, slots));
            } else if (specialtyIndex == 1) {
                system.addDoctor(new Neurologist(fullName, email, "123", phone, slots));
            } else if (specialtyIndex == 2) {
                system.addDoctor(new GeneralPhysician(fullName, email, "123", phone, slots));
            } else {
                system.addDoctor(new OrthopedicDoctor(fullName, email, "123", phone, slots));
            }
        }

        system.addLabWorker(new LabWorker("Rafi Lab", "lab@carepoint.com", "123", "Pathology & Blood Lab"));
        system.addPatient(new Patient("Tanvir Hossain", "patient@carepoint.com", "123", 24, "O+"));
    }

    // ==================== TOP NAVBAR ====================
    private JPanel createNavbar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(BG_WHITE);
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                new EmptyBorder(12, 32, 12, 32)
        ));

        JLabel logo = new JLabel("<html><font color='#22A986'>✚</font> <b>CarePoint</b> <font color='#66767A'>Medical Center</font></html>");
        logo.setFont(new Font("SansSerif", Font.PLAIN, 20));
        nav.add(logo, BorderLayout.WEST);

        JPanel links = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        links.setOpaque(false);
        links.add(createNavLink("Home", () -> cardLayout.show(mainContentPanel, "HOME")));
        links.add(createNavLink("Doctors (50)", () -> refreshAndShowDoctors(system.getDoctors())));
        links.add(createNavLink("Online Reports", this::openReportsAction));
        links.add(createNavLink("Register", this::openRegisterDialog));

        statusUserLabel = new JLabel("Guest");
        statusUserLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusUserLabel.setForeground(TEXT_MUTED);
        links.add(statusUserLabel);

        JButton signInBtn = createPrimaryButton("Sign In / Portal");
        signInBtn.addActionListener(e -> openLoginDialog());
        links.add(signInBtn);

        nav.add(links, BorderLayout.EAST);
        return nav;
    }

    // ==================== SCROLLABLE LANDING PAGE TEMPLATE ====================
    private JPanel createTemplateHomePage() {
        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(BG_WHITE);

        // 1. HERO SECTION ("Easily Find Your Ideal Doctor")
        JPanel hero = new JPanel(new GridBagLayout());
        hero.setBackground(MINT_SOFT);
        hero.setBorder(new EmptyBorder(36, 48, 36, 48));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        JPanel heroLeft = new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));

        JLabel heroTitle = new JLabel("<html>Easily Find Your<br><font color='#22A986'>Ideal Doctor</font></html>");
        heroTitle.setFont(new Font("SansSerif", Font.BOLD, 38));
        heroTitle.setForeground(TEXT_DARK);
        heroTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heroDesc = new JLabel("<html><p style='width:380px; color:#66767A;'>Connect with 50+ specialized doctors, book appointments online, view diagnostic lab reports, and reach your consultant in an emergency.</p></html>");
        heroDesc.setFont(new Font("SansSerif", Font.PLAIN, 14));
        heroDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heroBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        heroBtns.setOpaque(false);
        heroBtns.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton browseBtn = createPrimaryButton("Browse 50 Doctors");
        browseBtn.setPreferredSize(new Dimension(165, 38));
        browseBtn.addActionListener(e -> refreshAndShowDoctors(system.getDoctors()));
        JButton reportBtn = createOutlineButton("Online Reports");
        reportBtn.setPreferredSize(new Dimension(145, 38));
        reportBtn.addActionListener(e -> openReportsAction());
        heroBtns.add(browseBtn);
        heroBtns.add(reportBtn);

        JLabel trustLabel = new JLabel("50+ Doctors  •  4 Specialties  •  Instant Emergency Alerts");
        trustLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        trustLabel.setForeground(EMERALD_DARK);
        trustLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        heroLeft.add(heroTitle);
        heroLeft.add(Box.createVerticalStrut(14));
        heroLeft.add(heroDesc);
        heroLeft.add(Box.createVerticalStrut(22));
        heroLeft.add(heroBtns);
        heroLeft.add(Box.createVerticalStrut(18));
        heroLeft.add(trustLabel);

        gbc.gridx = 0;
        gbc.weightx = 0.54;
        hero.add(heroLeft, gbc);

        // Hero Right Photo (pic6.jpeg - Team of Doctors)
        JLabel heroPhoto = loadImageLabel("images/pic6.jpeg", 390, 260, "50+ Specialist Doctors");
        heroPhoto.setBorder(new LineBorder(EMERALD, 2, true));
        JPanel heroRightWrap = new JPanel(new GridBagLayout());
        heroRightWrap.setOpaque(false);
        heroRightWrap.add(heroPhoto);

        gbc.gridx = 1;
        gbc.weightx = 0.46;
        hero.add(heroRightWrap, gbc);
        page.add(hero);

        // 2. SOLID EMERALD STRIP
        JPanel strip = new JPanel(new GridLayout(1, 4, 10, 0));
        strip.setBackground(EMERALD);
        strip.setBorder(new EmptyBorder(14, 48, 14, 48));
        strip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        for (String item : new String[]{"24/7 EMERGENCY", "DIGITAL PRESCRIPTIONS", "LAB TEST REPORTS", "SECURE SHARING"}) {
            JLabel lbl = new JLabel(item, SwingConstants.CENTER);
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            strip.add(lbl);
        }
        page.add(strip);

        // 3. "FIND YOUR PERFECT DOCTOR" SEARCH BAR
        JPanel searchSection = new JPanel();
        searchSection.setLayout(new BoxLayout(searchSection, BoxLayout.Y_AXIS));
        searchSection.setBackground(BG_WHITE);
        searchSection.setBorder(new EmptyBorder(32, 48, 24, 48));
        searchSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel searchHeading = new JLabel("<html>Find Your <font color='#22A986'>Perfect Doctor</font></html>");
        searchHeading.setFont(new Font("SansSerif", Font.BOLD, 22));
        searchHeading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel searchCard = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        searchCard.setBackground(BG_WHITE);
        searchCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(6, 16, 6, 16)
        ));

        JTextField nameField = new JTextField(16);
        nameField.setToolTipText("Doctor name (optional)");
        String[] specs = {"All Specialties", "Cardiologist", "Neurologist", "General Physician", "Orthopedic"};
        JComboBox<String> specBox = new JComboBox<>(specs);
        JButton searchBtn = createPrimaryButton("Search Doctor");
        searchBtn.addActionListener(e -> filterDoctors(nameField.getText().trim(), (String) specBox.getSelectedItem()));

        searchCard.add(new JLabel("Name:"));
        searchCard.add(nameField);
        searchCard.add(new JLabel("Specialty:"));
        searchCard.add(specBox);
        searchCard.add(searchBtn);

        searchSection.add(searchHeading);
        searchSection.add(Box.createVerticalStrut(14));
        searchSection.add(searchCard);
        page.add(searchSection);
        page.add(Box.createVerticalStrut(20));

        // 4. COMPREHENSIVE HEALTHCARE SERVICES (pic1, pic4, pic2)
        JPanel services = new JPanel(new BorderLayout(0, 14));
        services.setBackground(BG_WHITE);
        services.setBorder(new EmptyBorder(10, 48, 25, 48));
        services.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));

        JLabel srvTitle = new JLabel("<html>Comprehensive <font color='#22A986'>Healthcare Services</font></html>", SwingConstants.CENTER);
        srvTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        services.add(srvTitle, BorderLayout.NORTH);

        JPanel srvGrid = new JPanel(new GridLayout(1, 3, 18, 0));
        srvGrid.setOpaque(false);
        srvGrid.add(createServiceBox("images/pic1.jpeg", "Emergency", "Instant urgent alerts sent straight to your assigned consultant doctor."));
        srvGrid.add(createServiceBox("images/pic4.jpeg", "Medical Center", "Centralized prescriptions and diagnostic lab reports in one record."));
        srvGrid.add(createServiceBox("images/pic2.jpeg", "Doctor Specialist", "50+ verified specialists across Cardiology, Neurology, GP, and Orthopedic."));
        services.add(srvGrid, BorderLayout.CENTER);
        page.add(services);
        page.add(Box.createVerticalStrut(24));

        // 5. DIAGNOSTIC LAB & CONSULTATION PHOTO ROW (pic3 & pic5)
        JPanel photoRow = new JPanel(new GridLayout(1, 2, 18, 0));
        photoRow.setBackground(BG_WHITE);
        photoRow.setBorder(new EmptyBorder(10, 48, 25, 48));
        photoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        photoRow.add(loadImageLabel("images/pic3.jpeg", 460, 210, "Diagnostic Laboratory"));
        photoRow.add(loadImageLabel("images/pic5.jpeg", 460, 210, "Patient Consultation"));
        page.add(photoRow);
        page.add(Box.createVerticalStrut(24));

        // 6. EASY ONLINE APPOINTMENT BOOKING BANNER
        JPanel bannerWrap = new JPanel(new BorderLayout());
        bannerWrap.setBackground(BG_WHITE);
        bannerWrap.setBorder(new EmptyBorder(10, 48, 35, 48));
        bannerWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        JPanel banner = new JPanel(new BorderLayout(20, 0));
        banner.setBackground(EMERALD);
        banner.setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel bannerText = new JLabel("<html><b style='font-size:18px; color:white;'>Easy Online Appointment Booking</b><br>"
                + "<span style='color:#E6F9F3;'>Pick your preferred specialist and book an open time slot in seconds.</span></html>");
        JButton bannerBtn = new JButton("Book Appointment Now");
        bannerBtn.setBackground(Color.WHITE);
        bannerBtn.setForeground(EMERALD_DARK);
        bannerBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        bannerBtn.setFocusPainted(false);
        bannerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bannerBtn.addActionListener(e -> refreshAndShowDoctors(system.getDoctors()));

        banner.add(bannerText, BorderLayout.CENTER);
        banner.add(bannerBtn, BorderLayout.EAST);
        bannerWrap.add(banner, BorderLayout.CENTER);
        page.add(bannerWrap);
        page.add(Box.createVerticalStrut(30));

        // 7. RICH MULTI-COLUMN FOOTER (Compact Height)
        JPanel footer = new JPanel(new BorderLayout(0, 12));
        footer.setBackground(FOOTER_DARK);
        footer.setBorder(new EmptyBorder(20, 48, 14, 48));
        footer.setPreferredSize(new Dimension(1000, 155));
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));
        footer.setMinimumSize(new Dimension(800, 155));

        JPanel cols = new JPanel(new GridLayout(1, 4, 24, 0));
        cols.setOpaque(false);

        cols.add(createFooterColumn("CarePoint Medical Center",
                "50+ specialized doctors,<br>modern diagnostics & 24/7<br>emergency care under one roof."));
        cols.add(createFooterColumn("Contact Info",
                "Hotline: 09610800111<br>Email: info@carepoint.com<br>Kotwali, Chattogram, BD"));
        cols.add(createFooterColumn("Departments",
                "• Cardiology<br>• Neurology<br>• General Physician & Ortho"));
        cols.add(createFooterColumn("Opening Hours",
                "Emergency: Open 24/7<br>OPD: 9:00 AM – 8:00 PM<br>Lab Reports: Instant Online"));

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);
        bottomBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(85, 108, 115)),
                new EmptyBorder(8, 0, 0, 0)
        ));
        JLabel copy = new JLabel("© 2026 CarePoint Medical Center. All rights reserved.");
        copy.setForeground(new Color(180, 198, 202));
        copy.setFont(new Font("SansSerif", Font.PLAIN, 11));
        bottomBar.add(copy, BorderLayout.WEST);

        JLabel tags = new JLabel("Privacy Policy   •   Patient Rights   •   Emergency Protocol");
        tags.setForeground(new Color(180, 198, 202));
        tags.setFont(new Font("SansSerif", Font.PLAIN, 11));
        bottomBar.add(tags, BorderLayout.EAST);

        footer.add(cols, BorderLayout.CENTER);
        footer.add(bottomBar, BorderLayout.SOUTH);
        page.add(footer);

        return page;
    }

    private JPanel createFooterColumn(String title, String htmlBody) {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setOpaque(false);

        JLabel heading = new JLabel(title);
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("SansSerif", Font.BOLD, 13));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel body = new JLabel("<html><div style='color:#C8D8DC; line-height:1.4;'>" + htmlBody + "</div></html>");
        body.setFont(new Font("SansSerif", Font.PLAIN, 11));
        body.setAlignmentX(Component.LEFT_ALIGNMENT);

        col.add(heading);
        col.add(Box.createVerticalStrut(6));
        col.add(body);
        return col;
    }

	private JPanel createServiceBox(String imgPath, String title, String desc) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(MINT_SOFT);
        box.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(14, 14, 16, 14)
        ));
        JLabel img = loadImageLabel(imgPath, 260, 145, title);
        img.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 15));
        t.setForeground(EMERALD_DARK);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel d = new JLabel("<html><p style='width:240px; color:#66767A;'>" + desc + "</p></html>");
        d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        d.setAlignmentX(Component.LEFT_ALIGNMENT);

        box.add(img);
        box.add(Box.createVerticalStrut(10));
        box.add(t);
        box.add(Box.createVerticalStrut(6));
        box.add(d);
        return box;
    }

    // ==================== DOCTORS DIRECTORY PANEL (ALL 50) ====================
    private JPanel createDoctorsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(10, 14));
        wrapper.setBackground(MINT_SOFT);
        wrapper.setBorder(new EmptyBorder(24, 34, 24, 34));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("CarePoint Medical Center — Specialist Doctors");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);
        JButton backBtn = createOutlineButton("← Back to Home");
        backBtn.addActionListener(e -> cardLayout.show(mainContentPanel, "HOME"));
        top.add(title, BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);
        wrapper.add(top, BorderLayout.NORTH);

        doctorsGridPanel = new JPanel(new GridLayout(0, 2, 16, 16));
        doctorsGridPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(doctorsGridPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(MINT_SOFT);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private void filterDoctors(String nameQuery, String specialty) {
        List<Doctor> filtered = new ArrayList<>();
        for (Doctor d : system.getDoctors()) {
            boolean matchesName = nameQuery.isEmpty() || d.getName().toLowerCase().contains(nameQuery.toLowerCase());
            boolean matchesSpec = specialty.equals("All Specialties") || d.getSpecialty().equalsIgnoreCase(specialty);
            if (matchesName && matchesSpec) {
                filtered.add(d);
            }
        }
        refreshAndShowDoctors(filtered);
    }

    private void refreshAndShowDoctors(List<Doctor> doctors) {
        doctorsGridPanel.removeAll();
        if (doctors.isEmpty()) {
            JLabel empty = new JLabel("No matching doctors found.");
            empty.setFont(new Font("SansSerif", Font.BOLD, 16));
            doctorsGridPanel.add(empty);
        } else {
            for (Doctor d : doctors) {
                JPanel card = new JPanel(new BorderLayout(8, 8));
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER_LIGHT, 1, true),
                        new EmptyBorder(14, 16, 14, 16)
                ));

                // Interactive hover highlight
                card.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        card.setBackground(new Color(242, 252, 248));
                        card.setBorder(BorderFactory.createCompoundBorder(
                                new LineBorder(EMERALD, 2, true),
                                new EmptyBorder(13, 15, 13, 15)
                        ));
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        card.setBackground(Color.WHITE);
                        card.setBorder(BorderFactory.createCompoundBorder(
                                new LineBorder(BORDER_LIGHT, 1, true),
                                new EmptyBorder(14, 16, 14, 16)
                        ));
                    }
                });

                String slots = d.getAvailableSlots().isEmpty() ? "Fully Booked" : String.join(", ", d.getAvailableSlots());
                JLabel info = new JLabel("<html><b style='font-size:13px; color:#192A2E;'>" + d.getName() + "</b><br>"
                        + "<span style='color:#22A986;'><b>" + d.getSpecialty() + "</b></span> | ID: " + d.getUserId() + "<br>"
                        + "<span style='color:#66767A;'>Email: " + d.getEmail() + " | Emergency: " + d.getEmergencyPhone() + "</span><br>"
                        + "<span style='color:#384C52;'><b>Slots:</b> " + slots + "</span></html>");
                card.add(info, BorderLayout.CENTER);

                JButton bookBtn = createPrimaryButton("Book Slot");
                bookBtn.addActionListener(e -> {
                    if (!(currentUser instanceof Patient)) {
                        JOptionPane.showMessageDialog(this, "Please sign in as a Patient first.");
                        openLoginDialog();
                        return;
                    }
                    bookSlotDialog((Patient) currentUser, d);
                });
                JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
                btnWrap.setOpaque(false);
                btnWrap.add(bookBtn);
                card.add(btnWrap, BorderLayout.SOUTH);
                doctorsGridPanel.add(card);
            }
        }
        doctorsGridPanel.revalidate();
        doctorsGridPanel.repaint();
        cardLayout.show(mainContentPanel, "DOCTORS");
    }

    // ==================== PORTAL & DIALOGS ====================
    private void openLoginDialog() {
        JTextField emailField = new JTextField("patient@carepoint.com");
        JPasswordField passField = new JPasswordField("123");
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Logins: patient@carepoint.com | doc1@carepoint.com..doc50 | lab@carepoint.com (pass: 123)"));
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Password:"));
        form.add(passField);

        if (JOptionPane.showConfirmDialog(this, form, "Sign In - CarePoint Medical Center", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            User user = system.login(emailField.getText().trim(), new String(passField.getPassword()));
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid email or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            currentUser = user;
            statusUserLabel.setText(user.getName() + " (" + user.getRole() + ")");
            openRolePortal(user);
        }
    }

    private void openRegisterDialog() {
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JPasswordField pass = new JPasswordField();
        JTextField age = new JTextField();
        JTextField blood = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Full Name:")); form.add(name);
        form.add(new JLabel("Email:")); form.add(email);
        form.add(new JLabel("Password:")); form.add(pass);
        form.add(new JLabel("Age:")); form.add(age);
        form.add(new JLabel("Blood Group:")); form.add(blood);

        if (JOptionPane.showConfirmDialog(this, form, "Patient Registration", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Patient p = new Patient(name.getText().trim(), email.getText().trim(),
                        new String(pass.getPassword()), Integer.parseInt(age.getText().trim()), blood.getText().trim());
                system.addPatient(p);
                JOptionPane.showMessageDialog(this, "Registered! Your Patient ID is: " + p.getUserId());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Age must be a valid number.");
            }
        }
    }

    private void openReportsAction() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "Please sign in first to view Online Reports & Prescriptions.");
            openLoginDialog();
        } else {
            showRecordsDialog(currentUser);
        }
    }

    private void openRolePortal(User user) {
        if (user instanceof Patient) {
            String[] options = {"Book Appointment", "View My Records", "Share Record", "Emergency Alert", "Close"};
            int choice = JOptionPane.showOptionDialog(this, "Welcome, " + user.getName() + " (Patient)",
                    "Patient Portal", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
            if (choice == 0) refreshAndShowDoctors(system.getDoctors());
            else if (choice == 1) showRecordsDialog(user);
            else if (choice == 2) shareRecordDialog((Patient) user);
            else if (choice == 3) triggerEmergencyDialog((Patient) user);
        } else if (user instanceof Doctor) {
            String[] options = {"Write Prescription", "View Patient Records", "Close"};
            int choice = JOptionPane.showOptionDialog(this, "Welcome, " + user.getName() + " (" + ((Doctor) user).getSpecialty() + ")",
                    "Doctor Portal", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
            if (choice == 0) writePrescriptionDialog((Doctor) user);
            else if (choice == 1) showRecordsDialog(user);
        } else if (user instanceof LabWorker) {
            uploadLabReportDialog((LabWorker) user);
        }
    }

    private void bookSlotDialog(Patient patient, Doctor doctor) {
        if (doctor.getAvailableSlots().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available slots for " + doctor.getName());
            return;
        }
        String[] slots = doctor.getAvailableSlots().toArray(new String[0]);
        String chosen = (String) JOptionPane.showInputDialog(this, "Select a time slot for " + doctor.getName() + ":",
                "Book Appointment", JOptionPane.PLAIN_MESSAGE, null, slots, slots[0]);
        if (chosen != null) {
            try {
                Appointment appt = appointmentService.bookAppointment(patient, doctor.getUserId(), chosen);
                refreshAndShowDoctors(system.getDoctors());
                JOptionPane.showMessageDialog(this, "Appointment Booked!\nID: " + appt.getAppointmentId() + "\nSlot: " + chosen);
            } catch (RecordNotFoundException | SlotUnavailableException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showRecordsDialog(User user) {
        List<MedicalRecord> recs = securityService.getAccessibleRecordsForUser(user);
        if (recs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accessible medical records found yet.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (MedicalRecord r : recs) {
            sb.append(r.getSummary()).append("\n-----------------------------------\n");
        }
        JTextArea area = new JTextArea(sb.toString(), 14, 48);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Online Medical Records", JOptionPane.INFORMATION_MESSAGE);
    }

    private void shareRecordDialog(Patient patient) {
        String recId = JOptionPane.showInputDialog(this, "Enter Record ID to share:");
        String docId = JOptionPane.showInputDialog(this, "Enter Target Doctor ID:");
        if (recId == null || docId == null) return;
        try {
            securityService.shareRecordWithDoctor(patient, recId.trim(), docId.trim());
            JOptionPane.showMessageDialog(this, "Record shared securely with Doctor " + docId + "!");
        } catch (RecordNotFoundException | UnauthorizedRecordAccessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void triggerEmergencyDialog(Patient patient) {
        if (patient.getAssignedDoctorId() == null) {
            JOptionPane.showMessageDialog(this, "Book an appointment first to have an assigned consultant doctor.");
            return;
        }
        String msg = JOptionPane.showInputDialog(this, "Describe your emergency:");
        if (msg == null || msg.trim().isEmpty()) return;
        try {
            Doctor doc = system.findDoctorById(patient.getAssignedDoctorId());
            new EmergencyAlertThread(doc, patient.getName(), msg).start();
            JOptionPane.showMessageDialog(this, "Emergency alert sent to " + doc.getName() + " (" + doc.getEmergencyPhone() + ")!");
        } catch (RecordNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void writePrescriptionDialog(Doctor doctor) {
        JTextField patId = new JTextField();
        JTextField diag = new JTextField();
        JTextField meds = new JTextField();
        JTextField tests = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Patient ID:")); form.add(patId);
        form.add(new JLabel("Diagnosis:")); form.add(diag);
        form.add(new JLabel("Medicines (comma-sep):")); form.add(meds);
        form.add(new JLabel("Lab Tests (optional):")); form.add(tests);

        if (JOptionPane.showConfirmDialog(this, form, "Write Prescription", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Patient p = system.findPatientById(patId.getText().trim());
                List<String> medList = Arrays.asList(meds.getText().split("\\s*,\\s*"));
                Prescription pr = tests.getText().trim().isEmpty()
                        ? new Prescription(p.getUserId(), doctor.getUserId(), LocalDate.now().toString(), diag.getText(), medList)
                        : new Prescription(p.getUserId(), doctor.getUserId(), LocalDate.now().toString(), diag.getText(), medList,
                                Arrays.asList(tests.getText().split("\\s*,\\s*")));
                system.addRecord(pr);
                p.addRecordId(pr.getRecordId());
                JOptionPane.showMessageDialog(this, "Prescription saved! Record ID: " + pr.getRecordId());
            } catch (RecordNotFoundException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void uploadLabReportDialog(LabWorker lw) {
        JTextField patId = new JTextField();
        JTextField docId = new JTextField();
        JTextField testName = new JTextField();
        JTextField result = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Patient ID:")); form.add(patId);
        form.add(new JLabel("Referring Doctor ID:")); form.add(docId);
        form.add(new JLabel("Test Name:")); form.add(testName);
        form.add(new JLabel("Result Summary:")); form.add(result);

        if (JOptionPane.showConfirmDialog(this, form, "Upload Lab Report", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Patient p = system.findPatientById(patId.getText().trim());
                system.findDoctorById(docId.getText().trim());
                LabReport lr = new LabReport(p.getUserId(), docId.getText().trim(), LocalDate.now().toString(),
                        testName.getText().trim(), result.getText().trim(), lw.getUserId());
                system.addRecord(lr);
                p.addRecordId(lr.getRecordId());
                JOptionPane.showMessageDialog(this, "Lab Report uploaded! Record ID: " + lr.getRecordId());
            } catch (RecordNotFoundException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    // ==================== UI & IMAGE HELPERS ====================
    private JLabel loadImageLabel(String path, int width, int height, String fallbackText) {
        File file = new File(path);
        if (file.exists()) {
            ImageIcon raw = new ImageIcon(path);
            Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new JLabel(new ImageIcon(scaled));
        }
        JLabel placeholder = new JLabel(fallbackText, SwingConstants.CENTER);
        placeholder.setPreferredSize(new Dimension(width, height));
        placeholder.setOpaque(true);
        placeholder.setBackground(EMERALD);
        placeholder.setForeground(Color.WHITE);
        placeholder.setFont(new Font("SansSerif", Font.BOLD, 16));
        placeholder.setBorder(new LineBorder(EMERALD_DARK, 2, true));
        return placeholder;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(EMERALD);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(EMERALD_DARK, 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(EMERALD_DARK);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(EMERALD);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                btn.setBackground(new Color(18, 102, 80));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                btn.setBackground(btn.contains(e.getPoint()) ? EMERALD_DARK : EMERALD);
            }
        });
        return btn;
    }

    private JButton createOutlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(Color.WHITE);
        btn.setForeground(EMERALD_DARK);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(EMERALD, 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(EMERALD);
                btn.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.WHITE);
                btn.setForeground(EMERALD_DARK);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                btn.setBackground(EMERALD_DARK);
                btn.setForeground(Color.WHITE);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (btn.contains(e.getPoint())) {
                    btn.setBackground(EMERALD);
                    btn.setForeground(Color.WHITE);
                } else {
                    btn.setBackground(Color.WHITE);
                    btn.setForeground(EMERALD_DARK);
                }
            }
        });
        return btn;
    }

    private JButton createNavLink(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(TEXT_DARK);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(EMERALD);
                btn.setFont(new Font("SansSerif", Font.BOLD, 13));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(TEXT_DARK);
                btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
            }
        });
        btn.addActionListener(e -> action.run());
        return btn;
    }
    
    
public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HospitalGUI().setVisible(true));
    }
}