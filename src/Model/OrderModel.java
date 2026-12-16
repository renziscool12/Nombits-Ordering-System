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
    public long lastBubbleSortNanos = 0; // execution time of the last bubble sort
    public long lastSelectionSortNanos = 0; // execution time of the last selection sort

    public OrderModel() {
        Object[][] items = {
                { "Burger", 95.00 }, { "Chicken", 35.00 }, { "Fries", 20.00 }, { "Iced Tea", 10.00 },
                { "Rice Bowl", 20.00 }, { "Spaghetti", 110.00 }, { "Pizza Slice", 25.50 }, { "Hotdog", 55.50 },
                { "Chicken Sandwich", 90.00 }, { "Onion Rings", 75.00 }, { "Nachos", 63.00 }, { "Salad", 50.50 },
                { "Milkshake", 99.00 }, { "Soda", 30.50 }, { "Ice Cream", 21.50 },
                { "Chicken Wings", 35.00 }, { "Fish and Chips", 150.50 }, { "Tacos", 135.00 },
                { "Garlic Bread", 69.50 }, { "Pancit", 30.50 }, { "Lumpia", 5.00 },
                { "Fried Rice", 45.00 }, { "Coffee", 20.00 }, { "Lemonade", 10.00 },
                { "Orange Juice", 10.00 }, { "Brownie", 30.00 }, { "Halo-Halo", 140.50 }
        };
        for (Object[] i : items) {
            addMenuItem((String) i[0], (double) i[1]);
        }
    }

    public boolean addMenuItem(String name, double price) {
        if (name == null || name.isBlank() || Double.isNaN(price) || Double.isInfinite(price) || price <= 0) {
            return false;
        }
        menuItems.add(new MenuItem(name.trim(), price));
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
        MenuItem last = undoStack.pop();
        total = Math.max(0.0, total - last.getPrice());
        int idx = currentOrder.lastIndexOf(last);
        currentOrder.remove(idx >= 0 ? idx : currentOrder.size() - 1);
        return true;
    }

    // Sorts the current order by price and returns how long it took (in
    // nanoseconds)
    public long bubbleSortByPrice(boolean ascending) {
        long start = System.nanoTime();
        int n = currentOrder.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                double p1 = currentOrder.get(j).getPrice(), p2 = currentOrder.get(j + 1).getPrice();
                if (ascending ? p1 > p2 : p1 < p2) {
                    swap(j, j + 1);
                }
            }
        }
        lastBubbleSortNanos = System.nanoTime() - start;
        return lastBubbleSortNanos;
    }

    // Sorts the current order by name and returns how long it took (in nanoseconds)
    public long selectionSortByName(boolean ascending) {
        long start = System.nanoTime();
        int n = currentOrder.size();
        for (int i = 0; i < n - 1; i++) {
            int target = i;
            for (int j = i + 1; j < n; j++) {
                int cmp = currentOrder.get(j).getName().compareToIgnoreCase(currentOrder.get(target).getName());
                if (ascending ? cmp < 0 : cmp > 0) {
                    target = j;
                }
            }
            if (target != i) {
                swap(i, target);
            }
        }
        lastSelectionSortNanos = System.nanoTime() - start;
        return lastSelectionSortNanos;
    }

    private void swap(int a, int b) {
        MenuItem temp = currentOrder.get(a);
        currentOrder.set(a, currentOrder.get(b));
        currentOrder.set(b, temp);
    }

    // Linear Search: checks every menu item one by one, from index 0 to the end
    public List<MenuItem> searchMenu(String query) {
        String needle = (query == null) ? "" : query.trim().toLowerCase();
        if (needle.isEmpty() || "search menu".equals(needle)) {
            return new ArrayList<>(menuItems);
        }
        List<MenuItem> matches = new ArrayList<>();
        for (int i = 0; i < menuItems.size(); i++) {
            if (menuItems.get(i).getName().toLowerCase().contains(needle)) {
                matches.add(menuItems.get(i));
            }
        }
        return matches;
    }

    public Order placeOrder(String customerName) {
        if (currentOrder.isEmpty()) {
            return null;
        }
        String name = (customerName == null || customerName.isBlank()) ? "Walk-in Customer" : customerName.trim();
        Order newOrder = new Order("#" + (nextOrderNumber++), name, currentOrder, total);
        cashierQueue.offer(newOrder);
        currentOrder.clear();
        undoStack.clear();
        total = 0.0;
        return newOrder;
    }

    // Linear Search: cashier queue, then kitchen queue, then the order being
    // prepared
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
        List<Order> all = new ArrayList<>(cashierQueue);
        all.addAll(kitchenQueue);
        if (preparingOrder != null) {
            all.add(preparingOrder);
        }
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getOrderId().equalsIgnoreCase(target)) {
                return all.get(i);
            }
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
        Order done = preparingOrder;
        done.setStatus("Ready");
        preparingOrder = null;
        return done;
    }
}