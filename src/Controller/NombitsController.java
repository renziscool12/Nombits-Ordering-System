package Controller;

import Model.MenuItem;
import Model.Order;
import Model.OrderModel;
import View.NombitsFrame;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class NombitsController {
    private static final String MENU_PLACEHOLDER = "Search Menu";
    private static final String ORDER_SEARCH_PLACEHOLDER = "Search Order ID";
    private static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "12345";

    private final OrderModel model;
    private final NombitsFrame view;
    private Order selectedCashierOrder;
    private boolean priceAscending = true;
    private boolean nameAscending = true;

    public NombitsController(OrderModel model, NombitsFrame view) {
        this.model = model;
        this.view = view;
        setupPlaceholders();
        bindEvents();
        refreshAllViews();
    }

    private void setupPlaceholders() {
        view.getSearchMenuField().addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (MENU_PLACEHOLDER.equals(view.getSearchMenuField().getText())) {
                    view.getSearchMenuField().setText("");
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (view.getSearchMenuField().getText().isBlank()) {
                    view.getSearchMenuField().setText(MENU_PLACEHOLDER);
                }
            }
        });

        view.getSearchOrderIdField().addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (ORDER_SEARCH_PLACEHOLDER.equals(view.getSearchOrderIdField().getText())) {
                    view.getSearchOrderIdField().setText("");
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (view.getSearchOrderIdField().getText().isBlank()) {
                    view.getSearchOrderIdField().setText(ORDER_SEARCH_PLACEHOLDER);
                }
            }
        });
    }

    private void attemptLogin() {
        String enteredUser = view.getUsernameField().getText().trim();
        String enteredPass = new String(view.getPasswordField().getPassword());

        if (!VALID_USERNAME.equals(enteredUser) || !VALID_PASSWORD.equals(enteredPass)) {
            JOptionPane.showMessageDialog(
                    view,
                    "Invalid username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
            view.getPasswordField().setText("");
            view.getPasswordField().requestFocusInWindow();
            return;
        }

        view.getPasswordField().setText("");
        view.showScreen("MENU");
        refreshAllViews();
    }

    private void bindEvents() {
        view.getLoginButton().addActionListener(e -> attemptLogin());
        view.getPasswordField().addActionListener(e -> attemptLogin());

        view.getLogoutBtn().addActionListener(e -> {
            view.getUsernameField().setText("");
            view.getPasswordField().setText("");
            view.showScreen("LOGIN");
        });

        view.getUndoLastChangeBtn().addActionListener(e -> {
            if (!model.undoLast()) {
                JOptionPane.showMessageDialog(view, "No recent order changes to undo.");
            }
            refreshCurrentOrderPanel();
        });

        view.getSortPriceBtn().addActionListener(e -> {
            if (model.currentOrder.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Add items to Current Order first before sorting.");
                return;
            }

            String[] options = {
                    "Bubble Sort: Price (" + (priceAscending ? "Low to High" : "High to Low") + ")",
                    "Selection Sort: Name (" + (nameAscending ? "A-Z" : "Z-A") + ")"
            };
            int choice = JOptionPane.showOptionDialog(
                    view,
                    "Sort Current Order using:",
                    "Sort Current Order",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (choice == 0) {
                view.setSortTime(model.bubbleSortByPrice(priceAscending));
                priceAscending = !priceAscending;
            } else if (choice == 1) {
                view.setSelectionSortTime(model.selectionSortByName(nameAscending));
                nameAscending = !nameAscending;
            } else {
                return;
            }

            refreshCurrentOrderPanel();
        });

        view.getSearchMenuField().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshMenuGrid();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshMenuGrid();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshMenuGrid();
            }
        });

        view.getPlaceOrderBtn().addActionListener(e -> {
            if (model.currentOrder.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Add at least one item before placing an order.");
                return;
            }
            String customerName = JOptionPane.showInputDialog(view, "Enter customer name:", "Walk-in Customer");
            if (customerName == null) {
                return;
            }

            Order placed = model.placeOrder(customerName);
            if (placed != null) {
                selectedCashierOrder = placed;
                refreshAllViews();
                JOptionPane.showMessageDialog(
                        view,
                        "Order " + placed.getOrderId() + " placed for " + placed.getCustomerName() + ".");
            }
        });

        view.getIncomingOrdersTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = view.getIncomingOrdersTable().getSelectedRow();
                if (row >= 0) {
                    String orderId = String.valueOf(view.getOrdersTableModel().getValueAt(row, 0));
                    selectedCashierOrder = model.linearSearchOrderById(orderId);
                    refreshSelectedOrderLabel();
                }
            }
        });

        view.getSearchOrderIdField().addActionListener(e -> handleOrderSearch());

        view.getProcessPaymentBtn().addActionListener(e -> {
            Order processed = model.processPayment(selectedCashierOrder);
            if (processed == null) {
                JOptionPane.showMessageDialog(view, "No incoming orders in the Cashier Queue.");
                return;
            }
            selectedCashierOrder = model.cashierQueue.peek();
            refreshAllViews();
            JOptionPane.showMessageDialog(
                    view,
                    "Payment processed for " + processed.getOrderId() + ". Sent to Kitchen Queue.");
        });

        view.getStartPreparingBtn().addActionListener(e -> {
            if (!model.startPreparingNextOrder()) {
                String msg = (model.preparingOrder != null)
                        ? "An order is already being prepared. Mark it as ready first."
                        : "No orders waiting in the Kitchen Queue.";
                JOptionPane.showMessageDialog(view, msg);
                return;
            }
            refreshKitchenPanel();
        });

        view.getMarkAsReadyBtn().addActionListener(e -> {
            Order completed = model.markPreparingOrderReady();
            if (completed == null) {
                JOptionPane.showMessageDialog(view, "No order is currently being prepared.");
                return;
            }
            refreshKitchenPanel();
            JOptionPane.showMessageDialog(view, "Order " + completed.getOrderId() + " is marked as Ready.");
        });
    }

    private void handleOrderSearch() {
        String query = view.getSearchOrderIdField().getText();
        Order found = model.linearSearchOrderById(query);
        if (found == null) {
            JOptionPane.showMessageDialog(view, "Order ID not found.");
            return;
        }
        selectedCashierOrder = found;
        DefaultTableModel tableModel = view.getOrdersTableModel();
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            String rowId = String.valueOf(tableModel.getValueAt(row, 0));
            if (found.getOrderId().equalsIgnoreCase(rowId)) {
                view.getIncomingOrdersTable().setRowSelectionInterval(row, row);
                break;
            }
        }
        refreshSelectedOrderLabel();
        JOptionPane.showMessageDialog(
                view,
                "Found " + found.getOrderId()
                        + " | Customer: " + found.getCustomerName()
                        + " | Total: ₱" + String.format("%.2f", found.getTotal())
                        + " | Status: " + found.getStatus());
    }

    private void refreshAllViews() {
        refreshMenuGrid();
        refreshCurrentOrderPanel();
        refreshCashierPanel();
        refreshKitchenPanel();
    }

    private void refreshMenuGrid() {
        List<MenuItem> itemsToShow = model.searchMenu(view.getSearchMenuField().getText());
        view.setMenuItems(itemsToShow, item -> {
            model.addItem(item);
            refreshCurrentOrderPanel();
        });
    }

    private void refreshCurrentOrderPanel() {
        if (model.currentOrder.isEmpty()) {
            view.getCurrentOrderArea().setText("");
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < model.currentOrder.size(); i++) {
                MenuItem item = model.currentOrder.get(i);
                sb.append(i + 1).append(". ").append(item.getName())
                        .append(" - ₱").append(String.format("%.2f", item.getPrice())).append("\n");
            }
            view.getCurrentOrderArea().setText(sb.toString().trim());
        }
        view.getTotalAmountLabel().setText("₱" + String.format("%.2f", model.total));
        view.getUndoLastChangeBtn().setEnabled(!model.currentOrder.isEmpty());
    }

    private void refreshCashierPanel() {
        DefaultTableModel tableModel = view.getOrdersTableModel();
        tableModel.setRowCount(0);
        for (Order order : model.cashierQueue) {
            tableModel.addRow(new Object[] {
                    order.getOrderId(),
                    order.getCustomerName(),
                    order.getItemsSummary(),
                    "₱" + String.format("%.2f", order.getTotal()),
                    order.getStatus()
            });
        }
        if (selectedCashierOrder == null || !model.cashierQueue.contains(selectedCashierOrder)) {
            selectedCashierOrder = model.cashierQueue.peek();
        }
        refreshSelectedOrderLabel();
    }

    private void refreshSelectedOrderLabel() {
        if (selectedCashierOrder != null) {
            view.getSelectedOrderLabel().setText("Selected: " + selectedCashierOrder.getOrderId());
        } else {
            view.getSelectedOrderLabel().setText("Selected: None");
        }
    }

    private void refreshKitchenPanel() {
        Order nextUp = model.kitchenQueue.peek();
        boolean hasNextUp = nextUp != null;
        view.getNextUpOrderLabel().setVisible(hasNextUp);
        view.getNextUpItemsArea().setVisible(hasNextUp);
        view.getNextUpStatusLabel().setVisible(hasNextUp);
        view.getStartPreparingBtn().setEnabled(hasNextUp && model.preparingOrder == null);

        if (hasNextUp) {
            view.getNextUpOrderLabel().setText("Order " + nextUp.getOrderId());
            view.getNextUpItemsArea().setText(nextUp.getKitchenDisplayText());
            view.getNextUpStatusLabel().setText("Status: " + nextUp.getStatus());
        }

        Order preparing = model.preparingOrder;
        boolean hasPreparing = preparing != null;
        view.getPreparingOrderLabel().setVisible(hasPreparing);
        view.getPreparingItemsArea().setVisible(hasPreparing);
        view.getPreparingStatusLabel().setVisible(hasPreparing);
        view.getMarkAsReadyBtn().setEnabled(hasPreparing);

        if (hasPreparing) {
            view.getPreparingOrderLabel().setText("Order " + preparing.getOrderId());
            view.getPreparingItemsArea().setText(preparing.getKitchenDisplayText());
            view.getPreparingStatusLabel().setText("Status: " + preparing.getStatus());
        }

        view.getQueueLabel().setVisible(hasNextUp || hasPreparing);
    }
}