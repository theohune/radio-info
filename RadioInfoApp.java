package RadioInfo;

import javax.swing.*;

/**
 * RadioInfoApp class responsible for launching the RadioInfo application.
 *
 * @version 1.0
 * @author Theo Hunesjö
 */
public class RadioInfoApp {
    /**
     * Main method to launch the RadioInfo application.
     *
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                RadioAPIService apiService = new RadioAPIService();
                RadioInfoModel model = new RadioInfoModel(apiService);
                RadioInfoView view = new RadioInfoView();
                RadioInfoController controller = new RadioInfoController(model, view);
                view.setController(controller);
                view.getFrame().setVisible(true);
            }
        });
    }
}
