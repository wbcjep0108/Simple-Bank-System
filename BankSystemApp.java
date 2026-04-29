import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;

public class BankSystemApp {

    // ─── DESIGN TOKENS ────────────────────────────────────────────────────────
    static final Color BG_DARK      = new Color (28, 14, 19); //main bg color
    static final Color BG_CARD      = new Color (45, 22, 30); 
    static final Color BG_INPUT     = new Color(0x252840);
    static final Color ACCENT       = new Color(212, 175, 55);
    static final Color ACCENT_HOVER = new Color(0x857DF5);
    static final Color ACCENT_PRESS = new Color(0x5449D6);
    static final Color DANGER       = new Color(0xFF4757);
    static final Color DANGER_HOVER = new Color(0xFF6B81);
    static final Color SECONDARY    = new Color(0x2E3250);
    static final Color SEC_HOVER    = new Color(0x3A3F6B);
    static final Color TEXT_PRIMARY = new Color(245, 245, 245);
    static final Color TEXT_MUTED   = new Color(0x8892A4);
    static final Color BORDER_COL   = new Color(0x2E3250);
    static final Color ROW_ALT      = new Color(0x1E2235);
    static final Color ROW_SEL      = new Color(0x3D3880);

    static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 20);
            static final Font FONT_LABEL   = new Font("Segoe UI", Font.PLAIN, 12);
    static final Font FONT_INPUT   = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FONT_BTN     = new Font("Segoe UI", Font.BOLD, 12);
    static final Font FONT_TABLE_H = new Font("Segoe UI", Font.BOLD, 12);
    static final Font FONT_TABLE   = new Font("Segoe UI", Font.PLAIN, 13);

    // ─── DATABASE ─────────────────────────────────────────────────────────────
    static final String DB_URL  = "jdbc:postgresql://localhost:5432/bank_system_db";
    static final String DB_USER = "postgres";
    static final String DB_PASS = "010825";

   public static Connection getConnection() {
    try {
        System.out.println("Loading PostgreSQL driver...");
        Class.forName("org.postgresql.Driver");

        System.out.println("Connecting to database...");
        Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

        System.out.println("CONNECTED SUCCESSFULLY!");
        return conn;

    } catch (ClassNotFoundException e) {
        JOptionPane.showMessageDialog(null,
            "Driver not found!\nCheck your JAR in /lib folder.");
        e.printStackTrace();
        return null;

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null,
            "DB connection failed:\n" + e.getMessage());
        e.printStackTrace();
        return null;
    }
}

    /** Runs a DB operation only if connection succeeded; shows error otherwise */
    static boolean runSQL(JFrame owner, SQLAction action) {
        try (Connection c = getConnection()) {
            if (c == null) return false;
            action.run(c);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(owner,
                "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    @FunctionalInterface
    interface SQLAction { void run(Connection c) throws Exception; }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(Dashboard::new);
    }

    // =========================================================================
    //  SHARED UI HELPERS
    // =========================================================================

    static class ModernButton extends JButton {
        private final Color base, hover, press;
        private Color cur;
        ModernButton(String text, Color base, Color hover, Color press) {
            super(text);
            this.base = base; this.hover = hover; this.press = press; this.cur = base;
            setFont(FONT_BTN);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(120, 36));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e)  { cur = hover; repaint(); }
                public void mouseExited(MouseEvent e)   { cur = base;  repaint(); }
                public void mousePressed(MouseEvent e)  { cur = press; repaint(); }
                public void mouseReleased(MouseEvent e) { cur = hover; repaint(); }
            });
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(cur);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    static ModernButton primaryBtn(String t)   { return new ModernButton(t, ACCENT,    ACCENT_HOVER,     ACCENT_PRESS); }
    static ModernButton dangerBtn(String t)    { return new ModernButton(t, DANGER,    DANGER_HOVER,     new Color(0xCC2C3C)); }
    static ModernButton secondaryBtn(String t) { return new ModernButton(t, SECONDARY, SEC_HOVER,        new Color(0x252840)); }

    // KEY FIX: opaque=true so text renders and user can type
    static JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(FONT_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setBackground(BG_INPUT);
        f.setCaretColor(ACCENT);
        f.setOpaque(true);
        f.setEditable(true);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT, 2),
                    BorderFactory.createEmptyBorder(5, 9, 5, 9)));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COL, 1),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            }
        });
        return f;
    }

    static JComboBox<String> styledCombo() {
        JComboBox<String> c = new JComboBox<>();
        c.setFont(FONT_INPUT);
        c.setForeground(TEXT_PRIMARY);
        c.setBackground(BG_INPUT);
        c.setOpaque(true);
        c.setBorder(BorderFactory.createLineBorder(BORDER_COL, 1));
        c.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                super.getListCellRendererComponent(l, v, i, sel, foc);
                setBackground(sel ? ACCENT : BG_INPUT);
                setForeground(TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return this;
            }
        });
        return c;
    }

    // Stacks a label above a component
    static JPanel fieldBlock(String labelText, JComponent field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        p.add(field);
        return p;
    }

    static JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        t.setFont(FONT_TABLE);
        t.setForeground(TEXT_PRIMARY);
        t.setBackground(BG_CARD);
        t.setSelectionBackground(ROW_SEL);
        t.setSelectionForeground(Color.WHITE);
        t.setGridColor(BORDER_COL);
        t.setRowHeight(34);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                setBackground(sel ? ROW_SEL : (row % 2 == 0 ? BG_CARD : ROW_ALT));
                setForeground(sel ? Color.WHITE : TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setFont(FONT_TABLE);
                return this;
            }
        });
        JTableHeader h = t.getTableHeader();
        h.setFont(FONT_TABLE_H);
        h.setForeground(TEXT_MUTED);
        h.setBackground(new Color(0x12142A));
        h.setOpaque(true);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
        h.setPreferredSize(new Dimension(0, 38));
        ((DefaultTableCellRenderer) h.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
        return t;
    }

    static JScrollPane styledScroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COL, 1));
        sp.setBackground(BG_CARD);
        sp.getViewport().setBackground(BG_CARD);
        sp.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            protected void configureScrollBarColors() { thumbColor = ACCENT; trackColor = BG_DARK; }
            protected JButton createDecreaseButton(int o) { JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
            protected JButton createIncreaseButton(int o) { JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
        });
        return sp;
    }

    static JPanel darkPanel(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(BG_DARK);
        return p;
    }

    static JPanel cardPanel(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));
        return p;
    }

    static void toast(JFrame owner, String msg, boolean success) {
        JOptionPane.showMessageDialog(owner, msg,
            success ? "Success" : "Error",
            success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    // =========================================================================
    //  DASHBOARD
    // =========================================================================
    static class Dashboard extends JFrame {
        Dashboard() {
            setTitle("Nationa Bank · Dashboard");
            setSize(500, 360);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            JPanel root = darkPanel(new BorderLayout(0, 20));
            root.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
            setContentPane(root);

            JPanel hdr = darkPanel(new BorderLayout());
            JLabel title = new JLabel("National Bank");
            title.setFont(FONT_TITLE);
            title.setForeground(TEXT_PRIMARY);
            JLabel sub = new JLabel("Management System  ●");
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            sub.setForeground(ACCENT);
            hdr.add(title, BorderLayout.WEST);
            hdr.add(sub, BorderLayout.EAST);
            root.add(hdr, BorderLayout.NORTH);

            JPanel grid = darkPanel(new GridLayout(2, 2, 14, 14));
            String[][] items = {
                {"🏦", "Bank Info",   "Add, edit & delete banks"},
                {"🏢", "Branches",    "Manage branch locations"},
                {"👤", "Customers",   "Customer profiles & data"},
                {"💳", "Accounts",    "View & manage accounts"}
            };

            for (int i = 0; i < 4; i++) {
                final int idx = i;
                JPanel card = new JPanel(new BorderLayout(10, 0));
                card.setBackground(BG_CARD);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COL, 1),
                    BorderFactory.createEmptyBorder(16, 16, 16, 16)
                ));
                card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                JLabel icon = new JLabel(items[i][0]);
                icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));

                JLabel name = new JLabel(items[i][1]);
                name.setFont(new Font("Segoe UI", Font.BOLD, 13));
                name.setForeground(TEXT_PRIMARY);

                JLabel desc = new JLabel(items[i][2]);
                desc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                desc.setForeground(TEXT_MUTED);

                JPanel txt = new JPanel(new BorderLayout(0, 3));
                txt.setBackground(BG_CARD);
                txt.add(name, BorderLayout.NORTH);
                txt.add(desc, BorderLayout.CENTER);

                card.add(icon, BorderLayout.WEST);
                card.add(txt, BorderLayout.CENTER);

                card.addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) {
                        card.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(ACCENT, 1),
                            BorderFactory.createEmptyBorder(16, 16, 16, 16)));
                    }
                    public void mouseExited(MouseEvent e) {
                        card.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(BORDER_COL, 1),
                            BorderFactory.createEmptyBorder(16, 16, 16, 16)));
                    }
                    public void mouseClicked(MouseEvent e) {
                        switch (idx) {
                            case 0 -> new BankForm();
                            case 1 -> new BranchForm();
                            case 2 -> new CustomerForm();
                            case 3 -> new AccountForm();
                        }
                    }
                });
                grid.add(card);
            }
            root.add(grid, BorderLayout.CENTER);
            setVisible(true);
        }
    }

    // =========================================================================
    //  BANK FORM — full CRUD
    // =========================================================================
    static class BankForm extends JFrame {
        JTextField txtName, txtAddress, txtContact;
        JTable table;
        DefaultTableModel model;

        BankForm() {
            setTitle("Bank Information");
            setSize(760, 600);
            setLocationRelativeTo(null);

            JPanel root = darkPanel(new BorderLayout(0, 14));
            root.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
            setContentPane(root);

            JLabel hdr = new JLabel("Bank Information");
            hdr.setFont(FONT_TITLE); hdr.setForeground(TEXT_PRIMARY);
            hdr.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
            root.add(hdr, BorderLayout.NORTH);

            JPanel card = cardPanel(new BorderLayout(0, 14));

            JLabel cardTitle = new JLabel("Add / Edit Record");
            cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
            cardTitle.setForeground(TEXT_MUTED);
            card.add(cardTitle, BorderLayout.NORTH);

            // Fields — initialise BEFORE adding to card
            txtName    = styledField();
            txtAddress = styledField();
            txtContact = styledField();

            JPanel fields = new JPanel(new GridLayout(1, 3, 12, 0));
            fields.setOpaque(false);
            fields.add(fieldBlock("Bank Name",      txtName));
            fields.add(fieldBlock("Address",        txtAddress));
            fields.add(fieldBlock("Contact Number", txtContact));
            card.add(fields, BorderLayout.CENTER);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            btnRow.setOpaque(false);
            ModernButton btnAdd    = primaryBtn("+ Add");
            ModernButton btnUpdate = secondaryBtn("Edit");
            ModernButton btnDelete = dangerBtn("Delete");
            ModernButton btnClear  = secondaryBtn("Clear");
            btnRow.add(btnAdd); btnRow.add(btnUpdate); btnRow.add(btnDelete); btnRow.add(btnClear);
            card.add(btnRow, BorderLayout.SOUTH);
            root.add(card, BorderLayout.CENTER);

            model = new DefaultTableModel(new String[]{"ID","Name","Address","Contact"}, 0);
            table = styledTable(model);
            JScrollPane scroll = styledScroll(table);
            scroll.setPreferredSize(new Dimension(0, 230));
            root.add(scroll, BorderLayout.SOUTH);

            btnAdd.addActionListener(e -> insertRecord());
            btnUpdate.addActionListener(e -> updateRecord());
            btnDelete.addActionListener(e -> deleteRecord());
            btnClear.addActionListener(e -> clearFields());

            table.getSelectionModel().addListSelectionListener(e -> {
                if (e.getValueIsAdjusting()) return;
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtName.setText(model.getValueAt(row, 1).toString());
                    txtAddress.setText(model.getValueAt(row, 2).toString());
                    txtContact.setText(model.getValueAt(row, 3).toString());
                }
            });

            loadTable();
            setVisible(true);
        }

        void loadTable() {
            model.setRowCount(0);
            runSQL(this, c -> {
                ResultSet rs = c.createStatement().executeQuery("SELECT * FROM bank_information ORDER BY bank_id");
                while (rs.next())
                    model.addRow(new Object[]{
                        rs.getInt("bank_id"), rs.getString("bank_name"),
                        rs.getString("address"), rs.getString("contact_number")
                    });
            });
        }

        void insertRecord() {
            if (txtName.getText().trim().isEmpty()) { toast(this, "Bank name is required.", false); return; }
            boolean ok = runSQL(this, c -> {
                PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO bank_information(bank_name,address,contact_number) VALUES(?,?,?)");
                ps.setString(1, txtName.getText().trim());
                ps.setString(2, txtAddress.getText().trim());
                ps.setString(3, txtContact.getText().trim());
                ps.executeUpdate();
            });
            if (ok) { toast(this, "Bank added!", true); clearFields(); loadTable(); }
        }

        void updateRecord() {
            int row = table.getSelectedRow();
            if (row == -1) { toast(this, "Select a record first.", false); return; }
            int id = (int) model.getValueAt(row, 0);
            boolean ok = runSQL(this, c -> {
                PreparedStatement ps = c.prepareStatement(
                    "UPDATE bank_information SET bank_name=?,address=?,contact_number=? WHERE bank_id=?");
                ps.setString(1, txtName.getText().trim());
                ps.setString(2, txtAddress.getText().trim());
                ps.setString(3, txtContact.getText().trim());
                ps.setInt(4, id);
                ps.executeUpdate();
            });
            if (ok) { toast(this, "Updated!", true); loadTable(); }
        }

        void deleteRecord() {
            int row = table.getSelectedRow();
            if (row == -1) { toast(this, "Select a record first.", false); return; }
            if (JOptionPane.showConfirmDialog(this, "Delete this bank?", "Confirm Delete",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != 0) return;
            int id = (int) model.getValueAt(row, 0);
            boolean ok = runSQL(this, c -> {
                PreparedStatement ps = c.prepareStatement("DELETE FROM bank_information WHERE bank_id=?");
                ps.setInt(1, id); ps.executeUpdate();
            });
            if (ok) { toast(this, "Deleted!", true); clearFields(); loadTable(); }
        }

        void clearFields() {
            txtName.setText(""); txtAddress.setText(""); txtContact.setText("");
            table.clearSelection();
        }
    }

    // =========================================================================
    //  BRANCH FORM
    // =========================================================================
    static class BranchForm extends JFrame {
        JComboBox<String> bankCombo;
        JTextField txtBranch, txtLocation;
        JTable table;
        DefaultTableModel model;

        BranchForm() {
            setTitle("Branch Information");
            setSize(760, 580);
            setLocationRelativeTo(null);

            JPanel root = darkPanel(new BorderLayout(0, 14));
            root.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
            setContentPane(root);

            JLabel hdr = new JLabel("Branch Information");
            hdr.setFont(FONT_TITLE); hdr.setForeground(TEXT_PRIMARY);
            hdr.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
            root.add(hdr, BorderLayout.NORTH);

            JPanel card = cardPanel(new BorderLayout(0, 14));
            JLabel cardTitle = new JLabel("Add New Branch");
            cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
            cardTitle.setForeground(TEXT_MUTED);
            card.add(cardTitle, BorderLayout.NORTH);

            bankCombo   = styledCombo();
            txtBranch   = styledField();
            txtLocation = styledField();
            loadBanks();

            JPanel fields = new JPanel(new GridLayout(1, 3, 12, 0));
            fields.setOpaque(false);
            fields.add(fieldBlock("Bank",        bankCombo));
            fields.add(fieldBlock("Branch Name", txtBranch));
            fields.add(fieldBlock("Location",    txtLocation));
            card.add(fields, BorderLayout.CENTER);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            btnRow.setOpaque(false);
            ModernButton btnAdd    = primaryBtn("+ Add");
            ModernButton btnDelete = dangerBtn("Delete");
            btnRow.add(btnAdd); btnRow.add(btnDelete);
            card.add(btnRow, BorderLayout.SOUTH);
            root.add(card, BorderLayout.CENTER);

            model = new DefaultTableModel(new String[]{"ID","Bank","Branch Name","Location"}, 0);
            table = styledTable(model);
            JScrollPane scroll = styledScroll(table);
            scroll.setPreferredSize(new Dimension(0, 230));
            root.add(scroll, BorderLayout.SOUTH);

            btnAdd.addActionListener(e -> insertRecord());
            btnDelete.addActionListener(e -> deleteRecord());

            loadTable();
            setVisible(true);
        }

        void loadBanks() {
            bankCombo.removeAllItems();
            try (Connection c = getConnection();
                 Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM bank_information ORDER BY bank_id")) {
                while (rs.next())
                    bankCombo.addItem(rs.getInt("bank_id") + " - " + rs.getString("bank_name"));
            } catch (Exception ex) { ex.printStackTrace(); }
        }

        void insertRecord() {
            if (bankCombo.getSelectedItem() == null) { toast(this, "No bank available. Add a bank first.", false); return; }
            if (txtBranch.getText().trim().isEmpty()) { toast(this, "Branch name is required.", false); return; }
            int bankId = Integer.parseInt(bankCombo.getSelectedItem().toString().split(" - ")[0].trim());
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO branch_information(bank_id,branch_name,location) VALUES(?,?,?)")) {
                ps.setInt(1, bankId);
                ps.setString(2, txtBranch.getText().trim());
                ps.setString(3, txtLocation.getText().trim());
                ps.executeUpdate();
                toast(this, "Branch added!", true);
                txtBranch.setText(""); txtLocation.setText(""); loadTable();
            } catch (Exception ex) { ex.printStackTrace(); toast(this, "Failed: " + ex.getMessage(), false); }
        }

        void loadTable() {
            model.setRowCount(0);
            try (Connection c = getConnection();
                 Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT b.branch_id, bi.bank_name, b.branch_name, b.location " +
                     "FROM branch_information b JOIN bank_information bi ON b.bank_id=bi.bank_id ORDER BY b.branch_id")) {
                while (rs.next())
                    model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)});
            } catch (Exception ex) { ex.printStackTrace(); }
        }

        void deleteRecord() {
            int row = table.getSelectedRow();
            if (row == -1) { toast(this, "Select a row to delete.", false); return; }
            if (JOptionPane.showConfirmDialog(this, "Delete this branch?", "Confirm",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != 0) return;
            int id = (int) model.getValueAt(row, 0);
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement("DELETE FROM branch_information WHERE branch_id=?")) {
                ps.setInt(1, id); ps.executeUpdate();
                toast(this, "Branch deleted!", true); loadTable();
            } catch (Exception ex) { ex.printStackTrace(); toast(this, "Failed: " + ex.getMessage(), false); }
        }
    }

    // =========================================================================
    //  CUSTOMER FORM — full CRUD
    // =========================================================================
    static class CustomerForm extends JFrame {
        JTextField txtName, txtAddress, txtContact, txtEmail;
        JTable table;
        DefaultTableModel model;

        CustomerForm() {
            setTitle("Customer Profiles");
            setSize(860, 600);
            setLocationRelativeTo(null);

            JPanel root = darkPanel(new BorderLayout(0, 14));
            root.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
            setContentPane(root);

            JLabel hdr = new JLabel("Customer Profiles");
            hdr.setFont(FONT_TITLE); hdr.setForeground(TEXT_PRIMARY);
            hdr.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
            root.add(hdr, BorderLayout.NORTH);

            JPanel card = cardPanel(new BorderLayout(0, 14));
            JLabel cardTitle = new JLabel("Add / Edit Customer");
            cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
            cardTitle.setForeground(TEXT_MUTED);
            card.add(cardTitle, BorderLayout.NORTH);

            txtName    = styledField();
            txtAddress = styledField();
            txtContact = styledField();
            txtEmail   = styledField();

            JPanel fields = new JPanel(new GridLayout(1, 4, 10, 0));
            fields.setOpaque(false);
            fields.add(fieldBlock("Full Name",  txtName));
            fields.add(fieldBlock("Address",    txtAddress));
            fields.add(fieldBlock("Contact No", txtContact));
            fields.add(fieldBlock("Email",      txtEmail));
            card.add(fields, BorderLayout.CENTER);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            btnRow.setOpaque(false);
            ModernButton btnAdd    = primaryBtn("+ Add");
            ModernButton btnUpdate = secondaryBtn("Edit");
            ModernButton btnDelete = dangerBtn("Delete");
            ModernButton btnClear  = secondaryBtn("Clear");
            btnRow.add(btnAdd); btnRow.add(btnUpdate); btnRow.add(btnDelete); btnRow.add(btnClear);
            card.add(btnRow, BorderLayout.SOUTH);
            root.add(card, BorderLayout.CENTER);

            model = new DefaultTableModel(new String[]{"ID","Full Name","Address","Contact","Email"}, 0);
            table = styledTable(model);
            JScrollPane scroll = styledScroll(table);
            scroll.setPreferredSize(new Dimension(0, 230));
            root.add(scroll, BorderLayout.SOUTH);

            btnAdd.addActionListener(e -> insertRecord());
            btnUpdate.addActionListener(e -> updateRecord());
            btnDelete.addActionListener(e -> deleteRecord());
            btnClear.addActionListener(e -> clearFields());

            table.getSelectionModel().addListSelectionListener(e -> {
                if (e.getValueIsAdjusting()) return;
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtName.setText(model.getValueAt(row, 1).toString());
                    txtAddress.setText(model.getValueAt(row, 2).toString());
                    txtContact.setText(model.getValueAt(row, 3).toString());
                    txtEmail.setText(model.getValueAt(row, 4).toString());
                }
            });

            loadTable();
            setVisible(true);
        }

        void loadTable() {
            model.setRowCount(0);
            try (Connection c = getConnection();
                 Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM customer_profile ORDER BY customer_id")) {
                while (rs.next())
                    model.addRow(new Object[]{
                        rs.getInt("customer_id"), rs.getString("full_name"),
                        rs.getString("address"), rs.getString("contact_number"), rs.getString("email")
                    });
            } catch (Exception ex) { ex.printStackTrace(); }
        }

        void insertRecord() {
            if (txtName.getText().trim().isEmpty()) { toast(this, "Full name is required.", false); return; }
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO customer_profile(full_name,address,contact_number,email) VALUES(?,?,?,?)")) {
                ps.setString(1, txtName.getText().trim());
                ps.setString(2, txtAddress.getText().trim());
                ps.setString(3, txtContact.getText().trim());
                ps.setString(4, txtEmail.getText().trim());
                ps.executeUpdate();
                toast(this, "Customer added!", true); clearFields(); loadTable();
            } catch (Exception ex) { ex.printStackTrace(); toast(this, "Failed: " + ex.getMessage(), false); }
        }

        void updateRecord() {
            int row = table.getSelectedRow();
            if (row == -1) { toast(this, "Select a record first.", false); return; }
            int id = (int) model.getValueAt(row, 0);
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement(
                     "UPDATE customer_profile SET full_name=?,address=?,contact_number=?,email=? WHERE customer_id=?")) {
                ps.setString(1, txtName.getText().trim());
                ps.setString(2, txtAddress.getText().trim());
                ps.setString(3, txtContact.getText().trim());
                ps.setString(4, txtEmail.getText().trim());
                ps.setInt(5, id);
                ps.executeUpdate();
                toast(this, "Updated!", true); loadTable();
            } catch (Exception ex) { ex.printStackTrace(); toast(this, "Failed: " + ex.getMessage(), false); }
        }

        void deleteRecord() {
            int row = table.getSelectedRow();
            if (row == -1) { toast(this, "Select a record first.", false); return; }
            if (JOptionPane.showConfirmDialog(this, "Delete this customer?", "Confirm",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != 0) return;
            int id = (int) model.getValueAt(row, 0);
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement("DELETE FROM customer_profile WHERE customer_id=?")) {
                ps.setInt(1, id); ps.executeUpdate();
                toast(this, "Customer deleted!", true); clearFields(); loadTable();
            } catch (Exception ex) { ex.printStackTrace(); toast(this, "Failed: " + ex.getMessage(), false); }
        }

        void clearFields() {
            txtName.setText(""); txtAddress.setText(""); txtContact.setText(""); txtEmail.setText("");
            table.clearSelection();
        }
    }

    // =========================================================================
    //  ACCOUNT FORM — full CRUD
    // =========================================================================
    static class AccountForm extends JFrame {
        JComboBox<String> customerCombo;
        JTextField txtType, txtBalance;
        JTable table;
        DefaultTableModel model;

        AccountForm() {
            setTitle("Account Details");
            setSize(800, 580);
            setLocationRelativeTo(null);

            JPanel root = darkPanel(new BorderLayout(0, 14));
            root.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
            setContentPane(root);

            JLabel hdr = new JLabel("Account Details");
            hdr.setFont(FONT_TITLE); hdr.setForeground(TEXT_PRIMARY);
            hdr.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
            root.add(hdr, BorderLayout.NORTH);

            JPanel card = cardPanel(new BorderLayout(0, 14));
            JLabel cardTitle = new JLabel("Open New Account");
            cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
            cardTitle.setForeground(TEXT_MUTED);
            card.add(cardTitle, BorderLayout.NORTH);

            customerCombo = styledCombo();
            txtType       = styledField();
            txtBalance    = styledField();
            loadCustomers();

            JPanel fields = new JPanel(new GridLayout(1, 3, 12, 0));
            fields.setOpaque(false);
            fields.add(fieldBlock("Customer",     customerCombo));
            fields.add(fieldBlock("Account Type", txtType));
            fields.add(fieldBlock("Balance",      txtBalance));
            card.add(fields, BorderLayout.CENTER);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            btnRow.setOpaque(false);
            ModernButton btnOpen    = primaryBtn("+ Open");
            ModernButton btnClose   = dangerBtn("Close");
            ModernButton btnRefresh = secondaryBtn("Refresh");
            btnRow.add(btnOpen); btnRow.add(btnClose); btnRow.add(btnRefresh);
            card.add(btnRow, BorderLayout.SOUTH);
            root.add(card, BorderLayout.CENTER);

            model = new DefaultTableModel(new String[]{"ID","Customer","Account Type","Balance"}, 0);
            table = styledTable(model);
            JScrollPane scroll = styledScroll(table);
            scroll.setPreferredSize(new Dimension(0, 230));
            root.add(scroll, BorderLayout.SOUTH);

            btnOpen.addActionListener(e -> insertRecord());
            btnClose.addActionListener(e -> deleteRecord());
            btnRefresh.addActionListener(e -> { loadCustomers(); loadTable(); });

            loadTable();
            setVisible(true);
        }

        void loadCustomers() {
            customerCombo.removeAllItems();
            try (Connection c = getConnection();
                 Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM customer_profile ORDER BY customer_id")) {
                while (rs.next())
                    customerCombo.addItem(rs.getInt("customer_id") + " - " + rs.getString("full_name"));
            } catch (Exception ex) { ex.printStackTrace(); }
        }

        void insertRecord() {
            if (customerCombo.getSelectedItem() == null) { toast(this, "No customer found. Add a customer first.", false); return; }
            if (txtType.getText().trim().isEmpty())    { toast(this, "Account type is required.", false); return; }
            if (txtBalance.getText().trim().isEmpty()) { toast(this, "Balance is required.", false); return; }
            double bal;
            try { bal = Double.parseDouble(txtBalance.getText().trim()); }
            catch (NumberFormatException ex) { toast(this, "Balance must be a number.", false); return; }
            int cid = Integer.parseInt(customerCombo.getSelectedItem().toString().split(" - ")[0].trim());
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO account_details(customer_id,account_type,balance) VALUES(?,?,?)")) {
                ps.setInt(1, cid);
                ps.setString(2, txtType.getText().trim());
                ps.setDouble(3, bal);
                ps.executeUpdate();
                toast(this, "Account opened!", true);
                txtType.setText(""); txtBalance.setText(""); loadTable();
            } catch (Exception ex) { ex.printStackTrace(); toast(this, "Failed: " + ex.getMessage(), false); }
        }

        void loadTable() {
            model.setRowCount(0);
            try (Connection c = getConnection();
                 Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT a.account_id, c.full_name, a.account_type, a.balance " +
                     "FROM account_details a JOIN customer_profile c ON a.customer_id=c.customer_id ORDER BY a.account_id")) {
                while (rs.next())
                    model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDouble(4)});
            } catch (Exception ex) { ex.printStackTrace(); }
        }

        void deleteRecord() {
            int row = table.getSelectedRow();
            if (row == -1) { toast(this, "Select an account to close.", false); return; }
            if (JOptionPane.showConfirmDialog(this, "Close this account?", "Confirm",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != 0) return;
            int id = (int) model.getValueAt(row, 0);
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement("DELETE FROM account_details WHERE account_id=?")) {
                ps.setInt(1, id); ps.executeUpdate();
                toast(this, "Account closed!", true); loadTable();
            } catch (Exception ex) { ex.printStackTrace(); toast(this, "Failed: " + ex.getMessage(), false); }
        }
    }
}