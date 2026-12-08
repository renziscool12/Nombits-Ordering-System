package Model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;

public class OrderModel {
    public List<MenuItem> menuItems = new ArrayList<>();
    public List<MenuItem> currentOrder = new ArrayList<>();
    public Stack<MenuItem> undoStack = new Stack<>();
    public Queue<Order> cashierQueue = new LinkedList<>();
    public Queue<Order> kitchenQueue = new LinkedList<>();
    public Order preparingOrder;
    public double total = 0.0;
    private int nextOrderNumber = 101;

    public OrderModel() {
        addMenuItem("Burger", 10.00);
        addMenuItem("Chicken", 8.50);
        addMenuItem("Fries", 3.00);
        addMenuItem("Iced Tea", 5.00);
        addMenuItem("Rice Bowl", 6.50);
    }

    public boolean addMenuItem(String name, double price) {
        if (name == null) {
            return false;
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty() || Double.isNaN(price) || Double.isInfinite(price) || price <= 0) {
            return false;
        }
        menuItems.add(new MenuItem(trimmed, price));
        return true;
    }

    public void addItem(MenuItem item) {
        if (item == null) {
            return;
        }
        currentOrder.add(item);
        undoStack.push(item);
        total += item.getPrice();
    }

    public boolean undoLast() {
        if (undoStack.isEmpty() || currentOrder.isEmpty()) {
            return false;
        }
        MenuItem lastAdded = undoStack.pop();
        total = Math.max(0.0, total - lastAdded.getPrice());
        for (int i = currentOrder.size() - 1; i >= 0; i--) {
            if (currentOrder.get(i) == lastAdded) {
                currentOrder.remove(i);
                return true;
            }
        }
        currentOrder.remove(currentOrder.size() - 1);
        return true;
    }

    public void bubbleSortByPrice(boolean ascending) {
        int n = currentOrder.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                double p1 = currentOrder.get(j).getPrice();
                double p2 = currentOrder.get(j + 1).getPrice();
                boolean swap = ascending ? (p1 > p2) : (p1 < p2);
                if (swap) {
                    MenuItem temp = currentOrder.get(j);
                    currentOrder.set(j, currentOrder.get(j + 1));
                    currentOrder.set(j + 1, temp);
                }
            }
        }
    }

    public void selectionSortByName(boolean ascending) {
        int n = currentOrder.size();
        for (int i = 0; i < n - 1; i++) {
            int targetIdx = i;
            for (int j = i + 1; j < n; j++) {
                int cmp = currentOrder.get(j).getName().compareToIgnoreCase(currentOrder.get(targetIdx).getName());
                boolean pick = ascending ? (cmp < 0) : (cmp > 0);
                if (pick) {
                    targetIdx = j;
                }
            }
            if (targetIdx != i) {
                MenuItem temp = currentOrder.get(i);
                currentOrder.set(i, currentOrder.get(targetIdx));
                currentOrder.set(targetIdx, temp);
            }
        }
    }

    public List<MenuItem> searchMenu(String query) {
        String needle = (query == null) ? "" : query.trim().toLowerCase();
        if (needle.isEmpty() || "search menu".equals(needle)) {
            return new ArrayList<>(menuItems);
        }
        List<MenuItem> matches = new ArrayList<>();
        for (MenuItem item : menuItems) {
            if (item.getName().toLowerCase().contains(needle)) {
                matches.add(item);
            }
        }
        return matches;
    }

    public Order placeOrder(String customerName) {
        if (currentOrder.isEmpty()) {
            return null;
        }
        String cleanName = (customerName == null || customerName.isBlank())
                ? "Walk-in Customer"
                : customerName.trim();
        String orderId = "#" + (nextOrderNumber++);
        Order newOrder = new Order(orderId, cleanName, currentOrder, total);
        cashierQueue.offer(newOrder);
        currentOrder.clear();
        undoStack.clear();
        total = 0.0;
        return newOrder;
    }

    public Order linearSearchOrderById(String rawId) {
        if (rawId == null) {
            return null;
        }
        String target = rawId.trim();
        if (target.isEmpty() || target.toLowerCase().startsWith("search order id")) {
            return null;
        }
        if (!target.startsWith("#")) {
            target = "#" + target;
        }
        for (Order order : cashierQueue) {
            if (order.getOrderId().equalsIgnoreCase(target)) {
                return order;
            }
        }
        for (Order order : kitchenQueue) {
            if (order.getOrderId().equalsIgnoreCase(target)) {
                return order;
            }
        }
        if (preparingOrder != null && preparingOrder.getOrderId().equalsIgnoreCase(target)) {
            return preparingOrder;
        }
        return null;
    }

    public Order processPayment(Order selectedOrder) {
        if (cashierQueue.isEmpty()) {
            return null;
        }
        Order target = (selectedOrder != null && cashierQueue.contains(selectedOrder))
                ? selectedOrder
                : cashierQueue.peek();

        cashierQueue.remove(target);
        target.setStatus("Waiting");
        kitchenQueue.offer(target);
        return target;
    }

    public boolean startPreparingNextOrder() {
        if (preparingOrder != null || kitchenQueue.isEmpty()) {
            return false;
        }
        preparingOrder = kitchenQueue.poll();
        preparingOrder.setStatus("Preparing in Progress");
        return true;
    }

    public Order markPreparingOrderReady() {
        if (preparingOrder == null) {
            return null;
        }
        Order completed = preparingOrder;
        completed.setStatus("Ready");
        preparingOrder = null;
        return completed;
    }
}