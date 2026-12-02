package Model;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

public class OrderModel {
    public Stack<String> undoStack = new Stack<>();
    public Queue<String> orderQueue = new LinkedList<>();
    public double total = 0.0;

    public void addItem(String name, double price) {
        orderQueue.offer(name);
        undoStack.push(name + ":" + price);
        total += price;
    }

    public boolean undoLast() {
        if (undoStack.isEmpty())
            return false;
        String last = undoStack.pop();
        double price = Double.parseDouble(last.split(":")[1]);
        total -= price;
        return true;
    }
}