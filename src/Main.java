import Controller.NombitsController;
import Model.OrderModel;
import View.NombitsFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            OrderModel model = new OrderModel();
            NombitsFrame view = new NombitsFrame();
            new NombitsController(model, view);
            view.setVisible(true);
        });
    }
}