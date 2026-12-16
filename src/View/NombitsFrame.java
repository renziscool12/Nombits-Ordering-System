package View;

import Model.MenuItem;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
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

    private static final int IMG_W = 96, IMG_H = 100;

    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private final JPanel navBar = new JPanel(new BorderLayout(12, 0));
    private final JPanel navTabsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

    private JTextField usernameField, searchMenuField, searchOrderIdField;
    private JPasswordField passwordField;
    private JButton loginButton, logoutBtn, sortPriceBtn;
    private JButton undoLastChangeBtn, placeOrderBtn, processPaymentBtn, startPreparingBtn, markAsReadyBtn;
    private JPanel menuGridPanel;
    private JTextArea currentOrderArea, nextUpItemsArea, preparingItemsArea;
    private JLabel totalAmountLabel, selectedOrderLabel, nextUpOrderLabel, nextUpStatusLabel, preparingOrderLabel,
            preparingStatusLabel, queueLabel, loginStatusLabel;
    private JLabel sortTimeLabel, selectionTimeLabel;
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

        JPanel navRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        navRight.setBackground(BG_WINDOW);
        navRight.setBorder(new EmptyBorder(0, 0, 0, 4));
        logoutBtn = boxBtn("Log Out");
        logoutBtn.addActionListener(e -> logout());
        navRight.add(logoutBtn);

        navBar.setBackground(BG_WINDOW);
        navTabsPanel.setBackground(BG_WINDOW);
        navBar.add(navTabsPanel, BorderLayout.WEST);
        navBar.add(navRight, BorderLayout.EAST);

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
        boolean ok = VALID_USER.equals(usernameField.getText().trim())
                && VALID_PASS.equals(new String(passwordField.getPassword()));
        passwordField.setText("");
        if (ok) {
            loginStatusLabel.setText(" ");
            showScreen("MENU");
        } else {
            loginStatusLabel.setText("Invalid username or password.");
            passwordField.requestFocusInWindow();
        }
    }

    public void logout() {
        usernameField.setText("");
        passwordField.setText("");
        loginStatusLabel.setText(" ");
        showScreen("LOGIN");
    }

    // ---------- Screens ----------

    private JPanel loginView() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG_OUTER);

        JPanel box = cardPanelBox(new BorderLayout(0, 12));
        box.setPreferredSize(new Dimension(340, 275));
        box.setBorder(new CompoundBorder(new LineBorder(BORDER_SUBTLE, 1), new EmptyBorder(20, 22, 20, 22)));

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        styleUnderline(usernameField);
        styleUnderline(passwordField);
        loginStatusLabel = lbl(" ", FONT_SMALL, TEXT_MUTED);

        JPanel fields = new JPanel(new GridLayout(5, 1, 0, 5));
        fields.setOpaque(false);
        fields.add(lbl("Username", FONT_SMALL, TEXT_MUTED));
        fields.add(usernameField);
        fields.add(lbl("Password", FONT_SMALL, TEXT_MUTED));
        fields.add(passwordField);
        fields.add(loginStatusLabel);

        loginButton = boxBtn("Login");
        loginButton.setHorizontalAlignment(SwingConstants.CENTER);
        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());

        box.add(brand("Nombits Login", 28), BorderLayout.NORTH);
        box.add(fields, BorderLayout.CENTER);
        box.add(loginButton, BorderLayout.SOUTH);
        outer.add(box);
        return outer;
    }

    private JPanel menuView() {
        searchMenuField = new JTextField("Search Menu", 15);
        styleUnderline(searchMenuField);
        sortPriceBtn = flatBtn("Sort");

        JPanel searchSort = flow(FlowLayout.RIGHT, 18, searchMenuField, sortPriceBtn);
        JPanel top = cardPanelBox(new BorderLayout());
        top.add(brand("Nombits", 24), BorderLayout.WEST);
        top.add(searchSort, BorderLayout.EAST);

        // left: menu grid (scrollable)
        menuGridPanel = new JPanel(new GridLayout(0, 2, 16, 16));
        menuGridPanel.setOpaque(false);
        // holder keeps each card at its normal height, even when only a few items match
        // the search
        JPanel menuHolder = new JPanel(new BorderLayout());
        menuHolder.setOpaque(false);
        menuHolder.add(menuGridPanel, BorderLayout.NORTH);
        JScrollPane menuScroll = scroll(menuHolder);

        JPanel left = cardPanelBox(new BorderLayout(0, 12));
        left.add(lbl("Menu Items", FONT_SECTION, TEXT_PRIMARY), BorderLayout.NORTH);
        left.add(menuScroll, BorderLayout.CENTER);

        // right: current order (scrollable) + pinned total/buttons
        currentOrderArea = textArea("");
        currentOrderArea.setLineWrap(true);
        currentOrderArea.setWrapStyleWord(true);
        totalAmountLabel = lbl("$0.00", FONT_BODY, TEXT_PRIMARY);

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.add(lbl("Total", FONT_BODY, TEXT_PRIMARY), BorderLayout.WEST);
        totalRow.add(totalAmountLabel, BorderLayout.EAST);

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_SUBTLE);

        JPanel totalSection = new JPanel(new BorderLayout(0, 8));
        totalSection.setOpaque(false);
        sortTimeLabel = lbl("Bubble sort time: -", FONT_SMALL, TEXT_MUTED);
        selectionTimeLabel = lbl("Selection sort time: -", FONT_SMALL, TEXT_MUTED);
        JPanel timeRows = new JPanel(new GridLayout(2, 1, 0, 2));
        timeRows.setOpaque(false);
        timeRows.add(sortTimeLabel);
        timeRows.add(selectionTimeLabel);
        totalSection.add(sep, BorderLayout.NORTH);
        totalSection.add(totalRow, BorderLayout.CENTER);
        totalSection.add(timeRows, BorderLayout.SOUTH);

        JPanel mid = new JPanel(new BorderLayout(0, 8));
        mid.setOpaque(false);
        mid.add(scroll(currentOrderArea), BorderLayout.CENTER);
        mid.add(totalSection, BorderLayout.SOUTH);

        undoLastChangeBtn = flatBtn("Undo Last Change");
        placeOrderBtn = boxBtn("Place Order");
        placeOrderBtn.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(undoLastChangeBtn, BorderLayout.NORTH);
        bottom.add(placeOrderBtn, BorderLayout.SOUTH);

        JPanel rightOrder = cardPanelBox(new BorderLayout(0, 12));
        rightOrder.add(lbl("Current Order", FONT_SECTION, TEXT_PRIMARY), BorderLayout.NORTH);
        rightOrder.add(mid, BorderLayout.CENTER);
        rightOrder.add(bottom, BorderLayout.SOUTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.setOpaque(false);
        body.add(left);
        body.add(rightOrder);

        return screen(top, body);
    }

    private JPanel cashierView() {
        searchOrderIdField = new JTextField("Search Order ID", 20);
        styleUnderline(searchOrderIdField);

        JPanel top = cardPanelBox(new BorderLayout());
        top.add(lbl("Cashier Dashboard", FONT_TITLE, TEXT_PRIMARY), BorderLayout.WEST);
        top.add(flow(FlowLayout.RIGHT, 18, searchOrderIdField), BorderLayout.EAST);

        ordersTableModel = new DefaultTableModel(new Object[][] {},
                new String[] { "Order ID", "Customer Name", "Items", "Total", "Status" }) {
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

        selectedOrderLabel = lbl("Selected: None", FONT_BODY, TEXT_PRIMARY);
        processPaymentBtn = boxBtn("Process Payment & Send to Kitchen");
        JPanel foot = new JPanel(new GridLayout(2, 1, 0, 8));
        foot.setOpaque(false);
        foot.add(selectedOrderLabel);
        foot.add(processPaymentBtn);

        JPanel card = cardPanelBox(new BorderLayout(0, 12));
        card.add(lbl("Incoming Orders", FONT_SECTION, TEXT_PRIMARY), BorderLayout.NORTH);
        card.add(scroll(incomingOrdersTable), BorderLayout.CENTER);
        card.add(foot, BorderLayout.SOUTH);

        return screen(top, card);
    }

    private JPanel kitchenView() {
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
        return screen(top, cols);
    }

    private JPanel kitchenCard(String head, JLabel ord, JTextArea items, JLabel st, JButton act) {
        JPanel top = new JPanel(new GridLayout(3, 1, 0, 6));
        top.setOpaque(false);
        top.add(lbl(head, FONT_SECTION, TEXT_PRIMARY));
        top.add(ord);
        top.add(items);

        JPanel bot = new JPanel(new GridLayout(2, 1, 0, 10));
        bot.setOpaque(false);
        bot.add(st);
        bot.add(act);

        JPanel p = cardPanelBox(new BorderLayout(0, 12));
        p.add(top, BorderLayout.NORTH);
        p.add(bot, BorderLayout.CENTER);
        return p;
    }

    // ---------- Menu grid ----------

    public void setMenuItems(List<MenuItem> items, Consumer<MenuItem> onAddClick) {
        menuGridPanel.removeAll();
        for (MenuItem item : items) {
            JButton addBtn = flatBtn("+ Add");
            addBtn.addActionListener(e -> onAddClick.accept(item));
            menuGridPanel.add(itemCard(item.getName(), String.format("$%.2f", item.getPrice()), addBtn));
        }
        menuGridPanel.revalidate();
        menuGridPanel.repaint();
    }

    private JPanel itemCard(String name, String price, JButton btn) {
        JPanel img = new JPanel(new BorderLayout());
        img.setBackground(BG_IMG);
        img.setPreferredSize(new Dimension(IMG_W, IMG_H));

        BufferedImage loaded = loadMenuImage(name);
        if (loaded != null) {
            img.add(new JLabel(new ImageIcon(scaleToFill(loaded, IMG_W, IMG_H))), BorderLayout.CENTER);
        } else {
            img.add(lbl("Image", FONT_SMALL, Color.WHITE), BorderLayout.CENTER);
        }

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 2));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(4, 0, 0, 0));
        info.add(lbl(name, FONT_BODY, TEXT_PRIMARY));
        info.add(lbl(price, FONT_SMALL, TEXT_MUTED));
        info.add(btn);

        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.add(flow(FlowLayout.LEFT, 0, img), BorderLayout.WEST);
        p.add(info, BorderLayout.CENTER);
        return p;
    }

    // ---------- Image loading ----------

    private final Map<String, BufferedImage> imageCache = new HashMap<>();
    private final List<File> imageDirs = findImageDirs();

    // "resources" folders near the working directory (also checks up to 3 parent
    // folders)
    private static List<File> findImageDirs() {
        List<File> dirs = new ArrayList<>();
        File base = new File("").getAbsoluteFile();
        for (int i = 0; i < 4 && base != null; i++, base = base.getParentFile()) {
            for (String sub : new String[] { "resources", "src/resources", "Permutation/resources",
                    "Permutation/src/resources", "" }) {
                File d = new File(base, sub);
                if (d.isDirectory()) {
                    dirs.add(d);
                }
            }
        }
        return dirs;
    }

    // classpath first, then every resources folder found above
    private BufferedImage loadImage(String fileName) {
        if (imageCache.containsKey(fileName)) {
            return imageCache.get(fileName);
        }
        BufferedImage img = null;
        try {
            URL url = getClass().getResource("/" + fileName);
            if (url != null) {
                img = ImageIO.read(url);
            }
            for (int i = 0; img == null && i < imageDirs.size(); i++) {
                File f = new File(imageDirs.get(i), fileName);
                if (f.isFile()) {
                    img = ImageIO.read(f);
                    if (img == null) {
                        System.err.println("Cannot decode " + f.getAbsolutePath() + " (not a real JPG/PNG?)");
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to read " + fileName + ": " + e.getMessage());
        }
        imageCache.put(fileName, img);
        return img;
    }

    private BufferedImage loadMenuImage(String itemName) {
        String key = "menu:" + itemName;
        if (imageCache.containsKey(key)) {
            return imageCache.get(key);
        }
        String lower = itemName.toLowerCase().trim();
        String compact = lower.replaceAll("[^a-z0-9]+", "");
        String underscored = lower.replaceAll("[^a-z0-9]+", "_");
        String[] bases = { "ricebowl".equals(compact) ? "rice" : compact, compact, underscored };
        for (String base : bases) {
            for (String ext : new String[] { ".jpg", ".jpeg", ".png" }) {
                BufferedImage img = loadImage(base + ext);
                if (img != null) {
                    imageCache.put(key, img);
                    return img;
                }
            }
        }
        System.err
                .println("No picture for \"" + itemName + "\" (expected " + compact + ".jpg). Searched: " + imageDirs);
        imageCache.put(key, null);
        return null;
    }

    // scales and center-crops the picture so it fills w x h without stretching
    private Image scaleToFill(BufferedImage src, int w, int h) {
        double scale = Math.max((double) w / src.getWidth(), (double) h / src.getHeight());
        int dw = (int) Math.ceil(src.getWidth() * scale), dh = (int) Math.ceil(src.getHeight() * scale);
        BufferedImage cur = src;
        while (cur.getWidth() / 2 >= dw && cur.getHeight() / 2 >= dh) { // halve big photos for a smooth result
            BufferedImage half = new BufferedImage(cur.getWidth() / 2, cur.getHeight() / 2,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = half.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(cur, 0, 0, half.getWidth(), half.getHeight(), null);
            g2.dispose();
            cur = half;
        }
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        g.drawImage(cur, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
        g.dispose();
        return out;
    }

    // ---------- UI helpers ----------

    private JPanel screen(JPanel top, JPanel body) {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BG_OUTER);
        p.setBorder(new EmptyBorder(14, 14, 14, 14));
        p.add(top, BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private JPanel cardPanelBox(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(BG_CARD);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));
        return p;
    }

    private JPanel flow(int align, int gap, Component... parts) {
        JPanel p = new JPanel(new FlowLayout(align, gap, 0));
        p.setOpaque(false);
        for (Component c : parts) {
            p.add(c);
        }
        return p;
    }

    private JPanel brand(String title, int logoSize) {
        return flow(FlowLayout.LEFT, 8, logoLabel("N", logoSize), lbl(title, FONT_TITLE, TEXT_PRIMARY));
    }

    private JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setBackground(BG_CARD);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    private JLabel logoLabel(String fallbackText, int size) {
        Image raw = loadImage("image.png");
        if (raw != null && raw.getWidth(null) > 0) {
            JLabel iconLbl = new JLabel(new ImageIcon(raw.getScaledInstance(size, size, Image.SCALE_SMOOTH)));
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
        field.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER_SUBTLE), new EmptyBorder(4, 4, 4, 4)));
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
        hover(b, false);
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
        hover(b, true);
        return b;
    }

    // box buttons change background on hover, flat buttons change text color
    private void hover(JButton b, boolean box) {
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (box)
                    b.setBackground(BG_HOVER);
                else
                    b.setForeground(TEXT_MUTED);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (box)
                    b.setBackground(BG_WINDOW);
                else
                    b.setForeground(TEXT_PRIMARY);
            }
        });
    }

    // shows the bubble sort execution time under the Total
    public void setSortTime(long nanos) {
        sortTimeLabel.setText(String.format("Bubble sort time: %.3f ms (%,d ns)", nanos / 1_000_000.0, nanos));
    }

    // shows the selection sort execution time under the Total
    public void setSelectionSortTime(long nanos) {
        selectionTimeLabel.setText(String.format("Selection sort time: %.3f ms (%,d ns)", nanos / 1_000_000.0, nanos));
    }

    // ---------- Getters (used by the controller) ----------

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