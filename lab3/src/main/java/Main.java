import data.DataGenerator;
import exceptions.StoreException;
import facade.StoreFacade;
import model.StoreManager;
import ui.MainFrame;
import ui.SwingMessages;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                StoreManager manager = DataGenerator.getInstance().createStoreManager();
                MainFrame.showLogin(new StoreFacade(manager));
            } catch (StoreException e) {
                new SwingMessages(null).error(e);
            }
        });
    }
}
