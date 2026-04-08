import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Vector;

public class Main {

    // Database config
    static final String DB_URL = "jdbc:mysql://localhost:3306/LIBRARY";
    static final String DB_USER = "root";
    static final String DB_PASS = "root@123";

    public static void main(String[] args) {
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Button.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("TextField.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("PasswordField.font", new Font("Segoe UI", Font.PLAIN, 13));

        SwingUtilities.invokeLater(Main::showAuthFrame);
    }

    // =================== DB CONNECTION ===================
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "MySQL Driver not found. Add mysql-connector-j to project.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // =================== AUTH FRAME (REGISTER + LOGIN) ===================
    public static void showAuthFrame() {
        JFrame frame = new JFrame("Library - Register / Login");
        frame.setSize(600, 420);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        frame.getContentPane().setBackground(new Color(0xECEFF1));
        frame.setLocationRelativeTo(null);

        JPanel card = new JPanel(null);
        card.setBounds(50, 60, 500, 280);
        card.setBackground(Color.WHITE);
        card.setBorder(new javax.swing.border.EmptyBorder(20, 20, 20, 20));
        frame.add(card);

        JPanel registerPanel = new JPanel(null);
        JPanel loginPanel = new JPanel(null);
        registerPanel.setBounds(0, 0, 460, 240);
        loginPanel.setBounds(0, 0, 460, 240);
        registerPanel.setOpaque(false);
        loginPanel.setOpaque(false);

        JLabel heading = new JLabel("Library Management System");
        heading.setBounds(50, 10, 400, 30);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(new Color(0x263238));
        frame.add(heading);

        // ===== Register panel (NAME + EMAIL + PASSWORD) =====
        JLabel regTitle = new JLabel("Register");
        regTitle.setBounds(20, 0, 200, 25);
        regTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JLabel regNameLbl = new JLabel("Name:");
        JLabel regEmailLbl = new JLabel("Email:");
        JLabel regPassLbl = new JLabel("Password:");
        JLabel regConfLbl = new JLabel("Confirm Password:");
        JTextField regNameTxt = new JTextField();
        JTextField regEmailTxt = new JTextField();
        JPasswordField regPassTxt = new JPasswordField();
        JPasswordField regConfTxt = new JPasswordField();
        JButton regBtn = new JButton("Register");
        JButton regToLoginBtn = new JButton("Already have an account? Login");

        regNameLbl.setBounds(20, 30, 120, 25);
        regNameTxt.setBounds(160, 30, 240, 25);
        regEmailLbl.setBounds(20, 65, 120, 25);
        regEmailTxt.setBounds(160, 65, 240, 25);
        regPassLbl.setBounds(20, 100, 120, 25);
        regPassTxt.setBounds(160, 100, 240, 25);
        regConfLbl.setBounds(20, 135, 140, 25);
        regConfTxt.setBounds(160, 135, 240, 25);
        regBtn.setBounds(160, 170, 100, 30);
        regToLoginBtn.setBounds(160, 205, 260, 25);
        stylePrimaryButton(regBtn);
        styleLinkButton(regToLoginBtn);

        registerPanel.add(regTitle);
        registerPanel.add(regNameLbl);
        registerPanel.add(regNameTxt);
        registerPanel.add(regEmailLbl);
        registerPanel.add(regEmailTxt);
        registerPanel.add(regPassLbl);
        registerPanel.add(regPassTxt);
        registerPanel.add(regConfLbl);
        registerPanel.add(regConfTxt);
        registerPanel.add(regBtn);
        registerPanel.add(regToLoginBtn);

        // ===== Login panel (EMAIL + PASSWORD) =====
        JLabel logTitle = new JLabel("Login");
        logTitle.setBounds(20, 0, 200, 25);
        logTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JLabel logEmailLbl = new JLabel("Email:");
        JLabel logPassLbl = new JLabel("Password:");
        JTextField logEmailTxt = new JTextField();
        JPasswordField logPassTxt = new JPasswordField();
        JButton logBtn = new JButton("Login");
        JButton logToRegBtn = new JButton("Don't have an account? Register");

        logEmailLbl.setBounds(20, 50, 120, 25);
        logEmailTxt.setBounds(160, 50, 240, 25);
        logPassLbl.setBounds(20, 90, 120, 25);
        logPassTxt.setBounds(160, 90, 240, 25);
        logBtn.setBounds(160, 130, 100, 30);
        logToRegBtn.setBounds(160, 165, 260, 25);
        stylePrimaryButton(logBtn);
        styleLinkButton(logToRegBtn);

        loginPanel.add(logTitle);
        loginPanel.add(logEmailLbl);
        loginPanel.add(logEmailTxt);
        loginPanel.add(logPassLbl);
        loginPanel.add(logPassTxt);
        loginPanel.add(logBtn);
        loginPanel.add(logToRegBtn);

        card.add(registerPanel);
        card.add(loginPanel);
        loginPanel.setVisible(false);

        // Register action
        regBtn.addActionListener(e -> {
            String name = regNameTxt.getText().trim();
            String email = regEmailTxt.getText().trim();
            String pass = new String(regPassTxt.getPassword());
            String conf = new String(regConfTxt.getPassword());

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || conf.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill all fields.");
                return;
            }
            if (!pass.equals(conf)) {
                JOptionPane.showMessageDialog(frame, "Passwords do not match.");
                return;
            }

            try (Connection con = getConnection()) {
                PreparedStatement check = con.prepareStatement(
                        "SELECT UID FROM USERS WHERE EMAIL=?");
                check.setString(1, email);
                ResultSet rs = check.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(frame, "Email already registered.");
                    return;
                }

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO USERS (NAME, EMAIL, PASSWORD, ADMIN) VALUES (?, ?, ?, 0)");
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, pass);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(frame, "Account created! Please login.");
                registerPanel.setVisible(false);
                loginPanel.setVisible(true);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        // Login action
        logBtn.addActionListener(e -> {
            String email = logEmailTxt.getText().trim();
            String pass = new String(logPassTxt.getPassword());

            if (email.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Enter email and password.");
                return;
            }

            try (Connection con = getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "SELECT UID, NAME, ADMIN FROM USERS WHERE EMAIL=? AND PASSWORD=?");
                ps.setString(1, email);
                ps.setString(2, pass);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int uid = rs.getInt("UID");
                    String name = rs.getString("NAME");
                    boolean isAdmin = rs.getBoolean("ADMIN");
                    frame.dispose();
                    if (isAdmin) {
                        showAdminFrame(uid, name);
                    } else {
                        showUserFrame(uid, name);
                    }
                } else {
                    JOptionPane.showMessageDialog(frame, "Invalid credentials.");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        regToLoginBtn.addActionListener(e -> {
            registerPanel.setVisible(false);
            loginPanel.setVisible(true);
        });
        logToRegBtn.addActionListener(e -> {
            loginPanel.setVisible(false);
            registerPanel.setVisible(true);
        });

        frame.setVisible(true);
    }

    // =================== STYLE HELPERS ===================
    private static void styleSideButton(JButton b, boolean danger) {
        Color normal = danger ? new Color(0xD32F2F) : new Color(0x37474F);
        Color hover = danger ? new Color(0xB71C1C) : new Color(0x455A64);
        addHoverEffect(b, normal, hover);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    }

    private static void stylePrimaryButton(JButton b) {
        Color normal = new Color(0x1976D2);
        Color hover = new Color(0x1565C0);
        addHoverEffect(b, normal, hover);
    }

    private static void styleLinkButton(JButton b) {
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setForeground(new Color(0x1976D2));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
    }

    private static void addHoverEffect(JButton b, Color normal, Color hover) {
        b.setBackground(normal);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                b.setBackground(hover);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                b.setBackground(normal);
            }
        });
    }

    // =================== ADMIN FRAME ===================
    public static void showAdminFrame(int adminUid, String name) {
        JFrame frame = new JFrame("Admin Panel");
        frame.setSize(1000, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(0xECEFF1));

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(new Color(0x263238));
        side.setBorder(new javax.swing.border.EmptyBorder(20, 10, 20, 10));
        side.setPreferredSize(new Dimension(200, 600));
        frame.add(side, BorderLayout.WEST);

        JLabel adminLabel = new JLabel("Hello, " + name + "!");
        adminLabel.setForeground(Color.WHITE);
        adminLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        adminLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        side.add(adminLabel);
        side.add(Box.createVerticalStrut(15));

        JButton btnUsers = new JButton("Manage Users");
        JButton btnBooks = new JButton("Manage Books");
        JButton btnIssue = new JButton("Issue / Return");
        JButton btnLogout = new JButton("Logout");

        styleSideButton(btnUsers, false);
        styleSideButton(btnBooks, false);
        styleSideButton(btnIssue, false);
        styleSideButton(btnLogout, true);

        side.add(btnUsers);
        side.add(Box.createVerticalStrut(10));
        side.add(btnBooks);
        side.add(Box.createVerticalStrut(10));
        side.add(btnIssue);
        side.add(Box.createVerticalGlue());
        side.add(btnLogout);

        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(new Color(0xECEFF1));
        frame.add(contentWrapper, BorderLayout.CENTER);

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new javax.swing.border.EmptyBorder(20, 20, 20, 20));
        contentWrapper.add(card, BorderLayout.CENTER);

        JLabel lblTitle = new JLabel("Admin Dashboard");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0x263238));
        card.add(lblTitle, BorderLayout.NORTH);

        JTable table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        card.add(scroll, BorderLayout.CENTER);

        JPanel bottomActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bottomActions.setOpaque(false);
        card.add(bottomActions, BorderLayout.SOUTH);

        JButton btnAddUser = new JButton("Add User");
        JButton btnViewUsers = new JButton("View Users");
        JButton btnDeleteUser = new JButton("Delete User");
        stylePrimaryButton(btnAddUser);
        stylePrimaryButton(btnViewUsers);
        stylePrimaryButton(btnDeleteUser);

        JButton btnAddBook = new JButton("Add Book");
        JButton btnViewBooks = new JButton("View Books");
        JButton btnDeleteBook = new JButton("Delete Book");
        stylePrimaryButton(btnAddBook);
        stylePrimaryButton(btnViewBooks);
        stylePrimaryButton(btnDeleteBook);

        JButton btnIssueBook = new JButton("Issue Book");
        JButton btnReturnBook = new JButton("Return Book");
        JButton btnViewIssued = new JButton("View Issued");
        stylePrimaryButton(btnIssueBook);
        stylePrimaryButton(btnReturnBook);
        stylePrimaryButton(btnViewIssued);

        Runnable showUserButtons = () -> {
            bottomActions.removeAll();
            bottomActions.add(btnAddUser);
            bottomActions.add(btnViewUsers);
            bottomActions.add(btnDeleteUser);
            bottomActions.revalidate();
            bottomActions.repaint();
        };
        Runnable showBookButtons = () -> {
            bottomActions.removeAll();
            bottomActions.add(btnAddBook);
            bottomActions.add(btnViewBooks);
            bottomActions.add(btnDeleteBook);
            bottomActions.revalidate();
            bottomActions.repaint();
        };
        Runnable showIssueButtons = () -> {
            bottomActions.removeAll();
            bottomActions.add(btnIssueBook);
            bottomActions.add(btnReturnBook);
            bottomActions.add(btnViewIssued);
            bottomActions.revalidate();
            bottomActions.repaint();
        };

        btnUsers.addActionListener(e -> {
            lblTitle.setText("Manage Users");
            showUserButtons.run();
            loadUsers(table);
        });

        btnAddUser.addActionListener(e -> addUserDialog(frame));
        btnViewUsers.addActionListener(e -> loadUsers(table));
        btnDeleteUser.addActionListener(e -> deleteUserDialog(frame, table));

        btnBooks.addActionListener(e -> {
            lblTitle.setText("Manage Books");
            showBookButtons.run();
            loadBooks(table);
        });

        btnAddBook.addActionListener(e -> addBookDialog(frame));
        btnViewBooks.addActionListener(e -> loadBooks(table));
        btnDeleteBook.addActionListener(e -> deleteBookDialog(frame, table));

        btnIssue.addActionListener(e -> {
            lblTitle.setText("Issue / Return");
            showIssueButtons.run();
            loadIssued(table);
        });

        btnIssueBook.addActionListener(e -> issueBookDialog(frame));
        btnReturnBook.addActionListener(e -> returnBookDialog(frame));
        btnViewIssued.addActionListener(e -> loadIssued(table));

        btnLogout.addActionListener(e -> {
            frame.dispose();
            showAuthFrame();
        });

        frame.setVisible(true);
    }

    // =================== USER FRAME ===================
    public static void showUserFrame(int userUid, String name) {
        JFrame frame = new JFrame("User Panel");
        frame.setSize(1000, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(0xECEFF1));

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(new Color(0x263238));
        side.setBorder(new javax.swing.border.EmptyBorder(20, 10, 20, 10));
        side.setPreferredSize(new Dimension(200, 600));
        frame.add(side, BorderLayout.WEST);

        JLabel userLabel = new JLabel("Hello, " + name + "!");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        side.add(userLabel);
        side.add(Box.createVerticalStrut(15));

        JButton btnViewBooks = new JButton("View Books");
        JButton btnMyIssued = new JButton("My Issued Books");
        JButton btnMyFines = new JButton("My Fines");
        JButton btnPayFine = new JButton("Pay Fine");
        JButton btnLogout = new JButton("Logout");

        styleSideButton(btnViewBooks, false);
        styleSideButton(btnMyIssued, false);
        styleSideButton(btnMyFines, false);
        styleSideButton(btnPayFine, false);
        styleSideButton(btnLogout, true);

        side.add(btnViewBooks);
        side.add(Box.createVerticalStrut(10));
        side.add(btnMyIssued);
        side.add(Box.createVerticalStrut(10));
        side.add(btnMyFines);
        side.add(Box.createVerticalStrut(10));
        side.add(btnPayFine);
        side.add(Box.createVerticalGlue());
        side.add(btnLogout);

        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(new Color(0xECEFF1));
        frame.add(contentWrapper, BorderLayout.CENTER);

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new javax.swing.border.EmptyBorder(20, 20, 20, 20));
        contentWrapper.add(card, BorderLayout.CENTER);

        JLabel lblTitle = new JLabel("User Dashboard");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0x263238));
        card.add(lblTitle, BorderLayout.NORTH);

        JTable table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        card.add(scroll, BorderLayout.CENTER);

        btnViewBooks.addActionListener(e -> {
            lblTitle.setText("All Books");
            loadBooks(table);
        });

        btnMyIssued.addActionListener(e -> {
            lblTitle.setText("My Issued Books");
            loadMyIssued(table, userUid);
        });

        btnMyFines.addActionListener(e -> {
            lblTitle.setText("My Fines (Unpaid)");
            loadMyFines(table, userUid);
        });

        btnPayFine.addActionListener(e -> payFineDialog(frame, userUid, table));

        btnLogout.addActionListener(e -> {
            frame.dispose();
            showAuthFrame();
        });

        frame.setVisible(true);
    }

    // =================== DIALOGS (ADMIN) ===================
    public static void addUserDialog(JFrame parent) {
        JTextField txtName = new JTextField();
        JTextField txtEmail = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JCheckBox chkAdmin = new JCheckBox("Admin");

        Object[] msg = {
                "Name:", txtName,
                "Email:", txtEmail,
                "Password:", txtPass,
                chkAdmin
        };

        int opt = JOptionPane.showConfirmDialog(parent, msg,
                "Add User", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String name = txtName.getText().trim();
            String email = txtEmail.getText().trim();
            String p = new String(txtPass.getPassword());
            boolean isAdmin = chkAdmin.isSelected();

            if (name.isEmpty() || email.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "All fields required.");
                return;
            }

            try (Connection con = getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO USERS (NAME, EMAIL, PASSWORD, ADMIN) VALUES (?, ?, ?, ?)");
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, p);
                ps.setBoolean(4, isAdmin);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(parent, "User added.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage());
            }
        }
    }

    public static void deleteUserDialog(JFrame parent, JTable table) {
        JTextField txtUid = new JTextField();

        Object[] msg = {
                "User ID (UID) to delete:", txtUid
        };

        int opt = JOptionPane.showConfirmDialog(parent, msg,
                "Delete User", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String uidStr = txtUid.getText().trim();
            if (uidStr.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "UID required.");
                return;
            }
            try {
                int uid = Integer.parseInt(uidStr);

                int confirm = JOptionPane.showConfirmDialog(parent,
                        "Are you sure you want to delete user UID " + uid + "?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                try (Connection con = getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                            "DELETE FROM USERS WHERE UID=?");
                    ps.setInt(1, uid);
                    int rows = ps.executeUpdate();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(parent, "User deleted.");
                        loadUsers(table);
                    } else {
                        JOptionPane.showMessageDialog(parent, "No user found with that UID.");
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent, "UID must be a number.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage());
            }
        }
    }

    public static void addBookDialog(JFrame parent) {
        JTextField txtName = new JTextField();
        JTextField txtGenre = new JTextField();
        JTextField txtPrice = new JTextField();
        JTextField txtQty = new JTextField("1");

        Object[] msg = {
                "Book Name:", txtName,
                "Genre:", txtGenre,
                "Price:", txtPrice,
                "Quantity:", txtQty
        };

        int opt = JOptionPane.showConfirmDialog(parent, msg,
                "Add Book", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String name = txtName.getText().trim();
            String genre = txtGenre.getText().trim();
            String priceStr = txtPrice.getText().trim();
            String qtyStr = txtQty.getText().trim();

            if (name.isEmpty() || genre.isEmpty() || priceStr.isEmpty() || qtyStr.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "All fields required.");
                return;
            }

            try {
                int price = Integer.parseInt(priceStr);
                int qty = Integer.parseInt(qtyStr);
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(parent, "Quantity must be positive.");
                    return;
                }
                try (Connection con = getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO BOOKS (BNAME, GENRE, PRICE, QUANTITY) VALUES (?, ?, ?, ?)");
                    ps.setString(1, name);
                    ps.setString(2, genre);
                    ps.setInt(3, price);
                    ps.setInt(4, qty);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(parent, "Book added.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent, "Price and Quantity must be numbers.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage());
            }
        }
    }

    public static void deleteBookDialog(JFrame parent, JTable table) {
        JTextField txtBid = new JTextField();

        Object[] msg = {
                "Book ID (BID) to delete:", txtBid
        };

        int opt = JOptionPane.showConfirmDialog(parent, msg,
                "Delete Book", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String bidStr = txtBid.getText().trim();
            if (bidStr.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "BID required.");
                return;
            }
            try {
                int bid = Integer.parseInt(bidStr);

                int confirm = JOptionPane.showConfirmDialog(parent,
                        "Are you sure you want to delete book BID " + bid + "?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                try (Connection con = getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                            "DELETE FROM BOOKS WHERE BID=?");
                    ps.setInt(1, bid);
                    int rows = ps.executeUpdate();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(parent, "Book deleted.");
                        loadBooks(table);
                    } else {
                        JOptionPane.showMessageDialog(parent, "No book found with that BID.");
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent, "BID must be a number.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage());
            }
        }
    }

    public static void issueBookDialog(JFrame parent) {
        JTextField txtUid = new JTextField();
        JTextField txtBid = new JTextField();
        JTextField txtIssued = new JTextField("2026-02-21");
        JTextField txtPeriod = new JTextField("7");

        Object[] msg = {
                "User ID (UID):", txtUid,
                "Book ID (BID):", txtBid,
                "Issued Date (yyyy-MM-dd):", txtIssued,
                "Period (days):", txtPeriod
        };

        int opt = JOptionPane.showConfirmDialog(parent, msg,
                "Issue Book", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String uidStr = txtUid.getText().trim();
            String bidStr = txtBid.getText().trim();
            String issued = txtIssued.getText().trim();
            String periodStr = txtPeriod.getText().trim();

            if (uidStr.isEmpty() || bidStr.isEmpty() || issued.isEmpty() || periodStr.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "All fields required.");
                return;
            }

            try {
                int uid = Integer.parseInt(uidStr);
                int bid = Integer.parseInt(bidStr);
                int period = Integer.parseInt(periodStr);

                try (Connection con = getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO ISSUED (UID, BID, ISSUED_DATE, RETURN_DATE, PERIOD, FINE, PAID) " +
                                    "VALUES (?, ?, ?, NULL, ?, 0, FALSE)");
                    ps.setInt(1, uid);
                    ps.setInt(2, bid);
                    ps.setString(3, issued);
                    ps.setInt(4, period);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(parent, "Book issued.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent, "UID, BID, Period must be numbers.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage());
            }
        }
    }

    public static void returnBookDialog(JFrame parent) {
        JTextField txtIid = new JTextField();
        JTextField txtReturn = new JTextField("2026-02-21");
        JTextField txtFinePerDay = new JTextField("10");

        Object[] msg = {
                "Issued ID (IID):", txtIid,
                "Return Date (yyyy-MM-dd):", txtReturn,
                "Fine per late day:", txtFinePerDay
        };

        int opt = JOptionPane.showConfirmDialog(parent, msg,
                "Return Book", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String iidStr = txtIid.getText().trim();
            String retDateStr = txtReturn.getText().trim();
            String fineStr = txtFinePerDay.getText().trim();

            if (iidStr.isEmpty() || retDateStr.isEmpty() || fineStr.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "All fields required.");
                return;
            }

            try {
                int iid = Integer.parseInt(iidStr);
                int finePerDay = Integer.parseInt(fineStr);

                try (Connection con = getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                            "SELECT ISSUED_DATE, PERIOD FROM ISSUED WHERE IID=?");
                    ps.setInt(1, iid);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(parent, "Invalid IID.");
                        return;
                    }

                    Date issuedDateSql = rs.getDate("ISSUED_DATE");
                    int period = rs.getInt("PERIOD");

                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    java.util.Date issuedDate = issuedDateSql;
                    java.util.Date returnDate;
                    try {
                        returnDate = sdf.parse(retDateStr);
                    } catch (ParseException ex) {
                        JOptionPane.showMessageDialog(parent, "Date format must be yyyy-MM-dd.");
                        return;
                    }

                    long diffMs = returnDate.getTime() - issuedDate.getTime();
                    long diffDays = diffMs / (1000 * 60 * 60 * 24);
                    long lateDays = diffDays - period;
                    int fine = 0;
                    if (lateDays > 0) {
                        fine = (int) (lateDays * finePerDay);
                    }

                    PreparedStatement upd = con.prepareStatement(
                            "UPDATE ISSUED SET RETURN_DATE=?, FINE=?, PAID=FALSE WHERE IID=?");
                    upd.setString(1, retDateStr);
                    upd.setInt(2, fine);
                    upd.setInt(3, iid);
                    upd.executeUpdate();
                    JOptionPane.showMessageDialog(parent, "Book returned. Fine: " + fine);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent, "IID and fine must be numbers.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage());
            }
        }
    }

    // =================== LOAD TABLE DATA ===================
    public static void loadUsers(JTable table) {
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT UID, NAME, EMAIL, ADMIN FROM USERS");
            ResultSet rs = ps.executeQuery();
            table.setModel(buildTableModel(rs));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    public static void loadBooks(JTable table) {
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM BOOKS");
            ResultSet rs = ps.executeQuery();
            table.setModel(buildTableModel(rs));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    public static void loadIssued(JTable table) {
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM ISSUED");
            ResultSet rs = ps.executeQuery();
            table.setModel(buildTableModel(rs));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    public static void loadMyIssued(JTable table, int uid) {
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM ISSUED WHERE UID=?");
            ps.setInt(1, uid);
            ResultSet rs = ps.executeQuery();
            table.setModel(buildTableModel(rs));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    public static void loadMyFines(JTable table, int uid) {
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT IID, BID, ISSUED_DATE, RETURN_DATE, PERIOD, FINE " +
                            "FROM ISSUED WHERE UID=? AND FINE > 0 AND PAID = FALSE");
            ps.setInt(1, uid);
            ResultSet rs = ps.executeQuery();
            table.setModel(buildTableModel(rs));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    // =================== PAY FINE VIA UPI QR ===================
    public static void payFineDialog(JFrame parent, int uid, JTable table) {
        JTextField txtIid = new JTextField();

        Object[] msg = {
                "Issued ID (IID) to pay:", txtIid
        };

        int opt = JOptionPane.showConfirmDialog(parent, msg,
                "Pay Fine", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String iidStr = txtIid.getText().trim();
            if (iidStr.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "IID required.");
                return;
            }
            try {
                int iid = Integer.parseInt(iidStr);
                try (Connection con = getConnection()) {
                    PreparedStatement check = con.prepareStatement(
                            "SELECT FINE FROM ISSUED WHERE IID=? AND UID=? AND FINE > 0 AND PAID = FALSE");
                    check.setInt(1, iid);
                    check.setInt(2, uid);
                    ResultSet rs = check.executeQuery();
                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(parent,
                                "No unpaid fine found for this IID and your account.");
                        return;
                    }
                    int fine = rs.getInt("FINE");

                    String upiId = "8309767846@naviaxis";
                    String payeeName = "Library";
                    String note = "Library Fine IID " + iid;

                    String pn = payeeName.replace(" ", "%20");
                    String tn = note.replace(" ", "%20");

                    String upiUrl = "upi://pay?pa=" + upiId +
                            "&pn=" + pn +
                            "&am=" + fine +
                            "&cu=INR" +
                            "&tn=" + tn;

                    String qrApi = "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data="
                            + java.net.URLEncoder.encode(upiUrl, "UTF-8");

                    BufferedImage qrImage;
                    try {
                        qrImage = ImageIO.read(new URL(qrApi));
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(parent,
                                "Could not load QR image.\n" + ex.getMessage());
                        return;
                    }

                    ImageIcon icon = new ImageIcon(qrImage);
                    JLabel qrLabel = new JLabel(icon);
                    JLabel info = new JLabel("Scan this QR with Google Pay/UPI app to pay " + fine + " INR.");
                    info.setHorizontalAlignment(SwingConstants.CENTER);

                    JPanel panel = new JPanel(new BorderLayout(5, 5));
                    panel.add(info, BorderLayout.NORTH);
                    panel.add(qrLabel, BorderLayout.CENTER);

                    Object[] options = {"Payment Done", "Cancel"};
                    int choice = JOptionPane.showOptionDialog(
                            parent,
                            panel,
                            "Pay Fine via UPI",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.PLAIN_MESSAGE,
                            null,
                            options,
                            options[0]
                    );

                    if (choice == JOptionPane.YES_OPTION) {
                        PreparedStatement ps = con.prepareStatement(
                                "UPDATE ISSUED SET PAID = TRUE WHERE IID=?");
                        ps.setInt(1, iid);
                        ps.executeUpdate();
                        JOptionPane.showMessageDialog(parent, "Fine marked as paid.");
                        loadMyFines(table, uid);
                    } else {
                        JOptionPane.showMessageDialog(parent,
                                "Payment not confirmed. Fine remains unpaid.");
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent, "IID must be a number.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage());
            }
        }
    }

    // ResultSet -> TableModel
    public static DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        var meta = rs.getMetaData();
        int colCount = meta.getColumnCount();

        Vector<String> colNames = new Vector<>();
        for (int i = 1; i <= colCount; i++) {
            colNames.add(meta.getColumnName(i));
        }

        Vector<Vector<Object>> data = new Vector<>();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i = 1; i <= colCount; i++) {
                row.add(rs.getObject(i));
            }
            data.add(row);
        }

        return new DefaultTableModel(data, colNames) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}