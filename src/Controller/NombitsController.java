package Controller;

import javax.swing.SwingUtilities;

import Model.OrderModel;
import View.NombitsFrame;

public class NombitsController {
    private final OrderModel model;
    private final NombitsFrame view;

    public NombitsController(OrderModel model, NombitsFrame view) {
        this.model = model;
        this.view = view;

        view.getLoginButton().addActionListener(e -> view.showScreen("MENU"));
        view.getLogoutBtn().addActionListener(e -> view.showScreen("LOGIN"));

        view.getAddBurgerBtn().addActionListener(e -> {
            model.addItem("Burger", 10.00);
            refreshOrder();
        });

        view.getUndoLastChangeBtn().addActionListener(e -> {
            if (model.undoLast()) {
                refreshOrder();
            }
        });
    }

    private void refreshOrder() {
        view.getTotalAmountLabel().setText("$" + String.format("%.2f", model.total));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            NombitsFrame frame = new NombitsFrame();
            OrderModel model = new OrderModel();
            new NombitsController(model, frame);
            frame.setVisible(true);
        });
    }
}