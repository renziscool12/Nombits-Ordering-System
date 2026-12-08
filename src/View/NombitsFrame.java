package View;

import Model.MenuItem;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class NombitsFrame extends JFrame {

    private static final String VALID_USER = "admin";
    private static final String VALID_PASS = "12345";

    private static final Color BG_WINDOW = new Color(250, 250, 250);
    private static final Color BG_OUTER = new Color(216, 218, 221);
    private static final Color BG_CARD = new Color(238, 239, 241);
    private static final Color BG_HOVER = new Color(224, 226, 229);
    private static final Color BG_IMG = new Color(112, 115, 120);
    private static final Color TEXT_PRIMARY = new Color(28, 28, 30);
    private static final Color TEXT_MUTED = new Color(92, 96, 102);
    private static final Color BORDER_SUBTLE = new Color(186, 190, 196);

    private static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 16);
    private static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 14);
    private static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);

    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private final JPanel navBar = new JPanel(new BorderLayout(12, 0));
    private final JPanel navTabsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JPanel navRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));

    private JTextField usernameField, searchMenuField, searchOrderIdField;
    private JPasswordField passwordField;
    private JButton loginButton, logoutBtn, sortPriceBtn;
    private JButton undoLastChangeBtn, placeOrderBtn, processPaymentBtn, startPreparingBtn, markAsReadyBtn;
    private JPanel menuGridPanel;
    private JTextArea currentOrderArea, nextUpItemsArea, preparingItemsArea;
    private JLabel totalAmountLabel, selectedOrderLabel, nextUpOrderLabel, nextUpStatusLabel, preparingOrderLabel,
            preparingStatusLabel, queueLabel, loginStatusLabel;
    private JTable incomingOrdersTable;
    private DefaultTableModel ordersTableModel;

    public NombitsFrame() {
        setTitle("Nombits");
        setSize(1060, 630);
        setMinimumSize(new Dimension(920, 560));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(BG_WINDOW);
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        navBar.setBackground(BG_WINDOW);
        navTabsPanel.setBackground(BG_WINDOW);
        navRightPanel.setBackground(BG_WINDOW);
        navRightPanel.setBorder(new EmptyBorder(0, 0, 0, 4));

        logoutBtn = boxBtn("Log Out");
        logoutBtn.addActionListener(e -> logout());
        navRightPanel.add(logoutBtn);

        navBar.add(navTabsPanel, BorderLayout.WEST);
        navBar.add(navRightPanel, BorderLayout.EAST);

        addNav("1. Menu & Order", "MENU");
        addNav("2. Cashier Dashboard", "CASHIER");
        addNav("3. Kitchen Display", "KITCHEN");

        cardPanel.add(loginView(), "LOGIN");
        cardPanel.add(menuView(), "MENU");
        cardPanel.add(cashierView(), "CASHIER");
        cardPanel.add(kitchenView(), "KITCHEN");

        root.add(navBar, BorderLayout.NORTH);
        root.add(cardPanel, BorderLayout.CENTER);
        add(root);

        showScreen("LOGIN");
    }

    private void addNav(String label, String screen) {
        JButton b = boxBtn(label);
        b.addActionListener(e -> showScreen(screen));
        navTabsPanel.add(b);
    }

    public void showScreen(String name) {
        navBar.setVisible(!"LOGIN".equals(name));
        cards.show(cardPanel, name);
    }

    private void attemptLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (VALID_USER.equals(user) && VALID_PASS.equals(pass)) {
            loginStatusLabel.setText(" ");
            passwordField.setText("");
            showScreen("MENU");
        } else {
            loginStatusLabel.setText("Invalid username or password.");
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }

    public void logout() {
        usernameField.setText("");
        passwordField.setText("");
        loginStatusLabel.setText(" ");
        showScreen("LOGIN");
    }

    private JPanel loginView() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG_OUTER);

        JPanel box = cardPanelBox(new BorderLayout(0, 12));
        box.setPreferredSize(new Dimension(340, 275));
        box.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(20, 22, 20, 22)));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        header.setOpaque(false);
        header.add(logoLabel("N", 28));
        header.add(lbl("Nombits Login", FONT_TITLE, TEXT_PRIMARY));

        JPanel fields = new JPanel(new GridLayout(5, 1, 0, 5));
        fields.setOpaque(false);
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        styleUnderline(usernameField);
        styleUnderline(passwordField);

        loginStatusLabel = lbl(" ", FONT_SMALL, TEXT_MUTED);

        fields.add(lbl("Username", FONT_SMALL, TEXT_MUTED));
        fields.add(usernameField);
        fields.add(lbl("Password", FONT_SMALL, TEXT_MUTED));
        fields.add(passwordField);
        fields.add(loginStatusLabel);

        loginButton = boxBtn("Login");
        loginButton.setHorizontalAlignment(SwingConstants.CENTER);
        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());

        box.add(header, BorderLayout.NORTH);
        box.add(fields, BorderLayout.CENTER);
        box.add(loginButton, BorderLayout.SOUTH);

        outer.add(box);
        return outer;
    }

    private JPanel menuView() {
        JPanel outer = outerBox();

        JPanel top = cardPanelBox(new BorderLayout());
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brand.setOpaque(false);
        brand.add(logoLabel("N", 24));
        brand.add(lbl("Nombits", FONT_TITLE, TEXT_PRIMARY));

        searchMenuField = new JTextField("Search Menu", 15);
        styleUnderline(searchMenuField);
        sortPriceBtn = flatBtn("Sort Price");

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        right.setOpaque(false);
        right.add(searchMenuField);
        right.add(sortPriceBtn);

        top.add(brand, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        JPanel left = cardPanelBox(new BorderLayout(0, 12));
        left.add(lbl("Menu Items", FONT_SECTION, TEXT_PRIMARY), BorderLayout.NORTH);

        menuGridPanel = new JPanel(new GridLayout(0, 2, 16, 16));
        menuGridPanel.setOpaque(false);
        JScrollPane menuScroll = new JScrollPane(menuGridPanel);
        menuScroll.setBorder(null);
        menuScroll.getViewport().setBackground(BG_CARD);
        left.add(menuScroll, BorderLayout.CENTER);

        JPanel rightOrder = cardPanelBox(new BorderLayout(0, 12));
        rightOrder.add(lbl("Current Order", FONT_SECTION, TEXT_PRIMARY), BorderLayout.NORTH);

        currentOrderArea = textArea("");
        totalAmountLabel = lbl("$0.00", FONT_BODY, TEXT_PRIMARY);

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.add(lbl("Total", FONT_BODY, TEXT_PRIMARY), BorderLayout.WEST);
        totalRow.add(totalAmountLabel, BorderLayout.EAST);

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_SUBTLE);

        JPanel mid = new JPanel(new BorderLayout(0, 8));
        mid.setOpaque(false);
        mid.add(currentOrderArea, BorderLayout.NORTH);
        mid.add(sep, BorderLayout.CENTER);
        mid.add(totalRow, BorderLayout.SOUTH);

        undoLastChangeBtn = flatBtn("Undo Last Change");
        placeOrderBtn = boxBtn("Place Order");
        placeOrderBtn.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(undoLastChangeBtn, BorderLayout.NORTH);
        bottom.add(placeOrderBtn, BorderLayout.SOUTH);

        rightOrder.add(mid, BorderLayout.CENTER);
        rightOrder.add(bottom, BorderLayout.SOUTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.setOpaque(false);
        body.add(left);
        body.add(rightOrder);

        outer.add(top, BorderLayout.NORTH);
        outer.add(body, BorderLayout.CENTER);
        return outer;
    }

    public void setMenuItems(List<MenuItem> items, Consumer<MenuItem> onAddClick) {
        menuGridPanel.removeAll();
        for (MenuItem item : items) {
            JButton addBtn = flatBtn("+ Add");
            addBtn.addActionListener(e -> onAddClick.accept(item));
            menuGridPanel.add(itemCard(
                    item.getName(),
                    "$" + String.format("%.2f", item.getPrice()),
                    addBtn));
        }
        menuGridPanel.revalidate();
        menuGridPanel.repaint();
    }

    private JPanel itemCard(String name, String price, JButton btn) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);

        JPanel img = new JPanel(new BorderLayout());
        img.setBackground(BG_IMG);
        img.setPreferredSize(new Dimension(78, 82));
        img.setMaximumSize(new Dimension(78, 82));

        Image loaded = loadMenuImage(name);
        if (loaded != null && loaded.getWidth(null) > 0) {
            Image scaled = loaded.getScaledInstance(78, 82, Image.SCALE_SMOOTH);
            JLabel pic = new JLabel(new ImageIcon(scaled));
            pic.setPreferredSize(new Dimension(78, 82));
            img.add(pic, BorderLayout.CENTER);
        } else {
            img.add(lbl("Image", FONT_SMALL, Color.WHITE), BorderLayout.CENTER);
        }

        JPanel imgWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        imgWrapper.setOpaque(false);
        imgWrapper.add(img);

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 2));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(4, 0, 0, 0));
        info.add(lbl(name, FONT_BODY, TEXT_PRIMARY));
        info.add(lbl(price, FONT_SMALL, TEXT_MUTED));
        info.add(btn);

        p.add(imgWrapper, BorderLayout.WEST);
        p.add(info, BorderLayout.CENTER);
        return p;
    }

    private Image loadMenuImage(String itemName) {
        String compact = itemName.toLowerCase().trim().replaceAll("[^a-z0-9]+", "");
        String underscored = itemName.toLowerCase().trim().replaceAll("[^a-z0-9]+", "_");
        String[] bases;
        if ("ricebowl".equals(compact)) {
            bases = new String[] { "rice", compact, underscored };
        } else if (compact.equals(underscored)) {
            bases = new String[] { compact };
        } else {
            bases = new String[] { compact, underscored };
        }
        String[] extensions = { ".jpg", ".jpeg", ".png" };

        for (String base : bases) {
            for (String ext : extensions) {
                String fileName = base + ext;
                URL url = getClass().getResource("/" + fileName);
                if (url != null) {
                    return new ImageIcon(url).getImage();
                }

                String[] candidates = {
                        "Permutation/resources/" + fileName,
                        "Permutation/src/resources/" + fileName,
                        "src/resources/" + fileName,
                        "resources/" + fileName,
                        fileName
                };
                for (String path : candidates) {
                    File f = new File(path);
                    if (f.exists() && f.isFile()) {
                        return new ImageIcon(f.getAbsolutePath()).getImage();
                    }
                }
            }
        }
        return null;
    }

    private JPanel cashierView() {
        JPanel outer = outerBox();

        JPanel top = cardPanelBox(new BorderLayout());
        searchOrderIdField = new JTextField("Search Order ID", 20);
        styleUnderline(searchOrderIdField);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        right.setOpaque(false);
        right.add(searchOrderIdField);

        top.add(lbl("Cashier Dashboard", FONT_TITLE, TEXT_PRIMARY), BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        JPanel card = cardPanelBox(new BorderLayout(0, 12));
        card.add(lbl("Incoming Orders", FONT_SECTION, TEXT_PRIMARY), BorderLayout.NORTH);

        String[] cols = { "Order ID", "Customer Name", "Items", "Total", "Status" };
        Object[][] rows = {};
        ordersTableModel = new DefaultTableModel(rows, cols) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        incomingOrdersTable = new JTable(ordersTableModel);
        incomingOrdersTable.setRowHeight(30);
        incomingOrdersTable.setBackground(BG_CARD);
        incomingOrdersTable.setForeground(TEXT_PRIMARY);
        incomingOrdersTable.setFont(FONT_BODY);
        incomingOrdersTable.setShowGrid(false);
        incomingOrdersTable.getTableHeader().setFont(FONT_SMALL);
        incomingOrdersTable.getTableHeader().setBackground(BG_CARD);
        incomingOrdersTable.getTableHeader().setForeground(TEXT_MUTED);

        JScrollPane sp = new JScrollPane(incomingOrdersTable);
        sp.setBorder(null);
        sp.getViewport().setBackground(BG_CARD);
        card.add(sp, BorderLayout.CENTER);

        selectedOrderLabel = lbl("Selected: None", FONT_BODY, TEXT_PRIMARY);
        processPaymentBtn = boxBtn("Process Payment & Send to Kitchen");

        JPanel foot = new JPanel(new GridLayout(2, 1, 0, 8));
        foot.setOpaque(false);
        foot.add(selectedOrderLabel);
        foot.add(processPaymentBtn);
        card.add(foot, BorderLayout.SOUTH);

        outer.add(top, BorderLayout.NORTH);
        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    private JPanel kitchenView() {
        JPanel outer = outerBox();

        queueLabel = lbl("Queue: FIFO", FONT_SECTION, TEXT_PRIMARY);
        JPanel top = cardPanelBox(new BorderLayout());
        top.add(lbl("Kitchen Staff Display", FONT_TITLE, TEXT_PRIMARY), BorderLayout.WEST);
        top.add(queueLabel, BorderLayout.EAST);

        nextUpOrderLabel = lbl("Order None", FONT_BODY, TEXT_PRIMARY);
        nextUpItemsArea = textArea("");
        nextUpStatusLabel = lbl("Status: Idle", FONT_BODY, TEXT_MUTED);
        startPreparingBtn = boxBtn("Start Preparing");

        preparingOrderLabel = lbl("Order None", FONT_BODY, TEXT_PRIMARY);
        preparingItemsArea = textArea("");
        preparingStatusLabel = lbl("Status: Idle", FONT_BODY, TEXT_MUTED);
        markAsReadyBtn = boxBtn("Mark as Ready");

        JPanel cols = new JPanel(new GridLayout(1, 2, 18, 0));
        cols.setOpaque(false);
        cols.add(kitchenCard("NEXT UP", nextUpOrderLabel, nextUpItemsArea, nextUpStatusLabel, startPreparingBtn));
        cols.add(kitchenCard("PREPARING", preparingOrderLabel, preparingItemsArea, preparingStatusLabel,
                markAsReadyBtn));

        outer.add(top, BorderLayout.NORTH);
        outer.add(cols, BorderLayout.CENTER);
        return outer;
    }

    private JPanel kitchenCard(String head, JLabel ord, JTextArea items, JLabel st, JButton act) {
        JPanel p = cardPanelBox(new BorderLayout(0, 12));

        JPanel top = new JPanel(new GridLayout(3, 1, 0, 6));
        top.setOpaque(false);
        top.add(lbl(head, FONT_SECTION, TEXT_PRIMARY));
        top.add(ord);
        top.add(items);

        JPanel bot = new JPanel(new GridLayout(2, 1, 0, 10));
        bot.setOpaque(false);
        bot.add(st);
        bot.add(act);

        p.add(top, BorderLayout.NORTH);
        p.add(bot, BorderLayout.CENTER);
        return p;
    }

    private JPanel outerBox() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BG_OUTER);
        p.setBorder(new EmptyBorder(14, 14, 14, 14));
        return p;
    }

    private JPanel cardPanelBox(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(BG_CARD);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));
        return p;
    }

    private JLabel logoLabel(String fallbackText, int size) {
        URL url = getClass().getResource("/image.png");
        Image raw = null;

        if (url != null) {
            raw = new ImageIcon(url).getImage();
        } else {
            String[] candidates = {
                    "Permutation/resources/image.png",
                    "Permutation/src/resources/image.png",
                    "src/resources/image.png",
                    "resources/image.png",
                    "image.png"
            };
            for (String path : candidates) {
                File f = new File(path);
                if (f.exists() && f.isFile()) {
                    raw = new ImageIcon(f.getAbsolutePath()).getImage();
                    break;
                }
            }
        }

        if (raw != null && raw.getWidth(null) > 0) {
            Image scaled = raw.getScaledInstance(size, size, Image.SCALE_SMOOTH);
            JLabel iconLbl = new JLabel(new ImageIcon(scaled));
            iconLbl.setBorder(new LineBorder(BORDER_SUBTLE, 1));
            return iconLbl;
        }

        System.err.println("Logo not found. Working dir: " + new File(".").getAbsolutePath());
        return lbl(fallbackText, FONT_TITLE, TEXT_PRIMARY);
    }

    private void styleUnderline(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_CARD);
        field.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                new EmptyBorder(4, 4, 4, 4)));
    }

    private JLabel lbl(String txt, Font font, Color color) {
        JLabel l = new JLabel(txt);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private JTextArea textArea(String txt) {
        JTextArea ta = new JTextArea(txt);
        ta.setFont(FONT_BODY);
        ta.setOpaque(false);
        ta.setEditable(false);
        ta.setForeground(TEXT_PRIMARY);
        return ta;
    }

    private JButton flatBtn(String txt) {
        JButton b = new JButton(txt);
        b.setFont(FONT_BODY);
        b.setForeground(TEXT_PRIMARY);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setForeground(TEXT_MUTED);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setForeground(TEXT_PRIMARY);
            }
        });
        return b;
    }

    private JButton boxBtn(String txt) {
        JButton b = new JButton(txt);
        b.setFont(FONT_SMALL);
        b.setForeground(TEXT_PRIMARY);
        b.setBackground(BG_WINDOW);
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(new LineBorder(BORDER_SUBTLE, 1), new EmptyBorder(6, 12, 6, 12)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(BG_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(BG_WINDOW);
            }
        });
        return b;
    }

    public JTextField getUsernameField() {
        return usernameField;
    }

    public JPasswordField getPasswordField() {
        return passwordField;
    }

    public JButton getLoginButton() {
        return loginButton;
    }

    public JTextField getSearchMenuField() {
        return searchMenuField;
    }

    public JButton getSortPriceBtn() {
        return sortPriceBtn;
    }

    public JTextArea getCurrentOrderArea() {
        return currentOrderArea;
    }

    public JLabel getTotalAmountLabel() {
        return totalAmountLabel;
    }

    public JButton getUndoLastChangeBtn() {
        return undoLastChangeBtn;
    }

    public JButton getPlaceOrderBtn() {
        return placeOrderBtn;
    }

    public JTextField getSearchOrderIdField() {
        return searchOrderIdField;
    }

    public JButton getLogoutBtn() {
        return logoutBtn;
    }

    public JTable getIncomingOrdersTable() {
        return incomingOrdersTable;
    }

    public DefaultTableModel getOrdersTableModel() {
        return ordersTableModel;
    }

    public JLabel getSelectedOrderLabel() {
        return selectedOrderLabel;
    }

    public JButton getProcessPaymentBtn() {
        return processPaymentBtn;
    }

    public JLabel getNextUpOrderLabel() {
        return nextUpOrderLabel;
    }

    public JTextArea getNextUpItemsArea() {
        return nextUpItemsArea;
    }

    public JLabel getNextUpStatusLabel() {
        return nextUpStatusLabel;
    }

    public JButton getStartPreparingBtn() {
        return startPreparingBtn;
    }

    public JLabel getPreparingOrderLabel() {
        return preparingOrderLabel;
    }

    public JTextArea getPreparingItemsArea() {
        return preparingItemsArea;
    }

    public JLabel getPreparingStatusLabel() {
        return preparingStatusLabel;
    }

    public JButton getMarkAsReadyBtn() {
        return markAsReadyBtn;
    }

    public JLabel getQueueLabel() {
        return queueLabel;
    }
}