package Model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Order {
    private final String orderId;
    private final String customerName;
    private final List<MenuItem> items;
    private final double total;
    private String status;

    public Order(String orderId, String customerName, List<MenuItem> items, double total) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.items = new ArrayList<>(items);
        this.total = total;
        this.status = "Pending";
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<MenuItem> getItems() {
        return items;
    }

    public double getTotal() {
        return total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    private Map<String, Integer> countByItem() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (MenuItem item : items) {
            counts.put(item.getName(), counts.getOrDefault(item.getName(), 0) + 1);
        }
        return counts;
    }

    public String getItemsSummary() {
        Map<String, Integer> counts = countByItem();
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (i++ > 0)
                sb.append(", ");
            sb.append(entry.getValue()).append("x ").append(entry.getKey());
        }
        return sb.toString();
    }

    public String getKitchenDisplayText() {
        Map<String, Integer> counts = countByItem();
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            sb.append("    -").append(entry.getValue()).append("x ").append(entry.getKey()).append("\n");
        }
        return sb.toString().trim();
    }
}