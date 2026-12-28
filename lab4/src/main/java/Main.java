import dao.Database;
import data.DataGenerator;
import exceptions.StoreException;
import facade.StoreFacade;
import ui.MainFrame;
import ui.SwingMessages;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Database db = Database.fromConfig();
                Runtime.getRuntime().addShutdownHook(new Thread(db::close));
                StoreFacade facade = new StoreFacade(db);
                facade.seedIfEmpty(DataGenerator.getInstance());
                MainFrame.showLogin(facade);
            } catch (StoreException e) {
                new SwingMessages(null).error(e);
                System.exit(1);
            } catch (RuntimeException e) {
                new SwingMessages(null).error("Błąd uruchomienia", "Nie można połączyć się z bazą: " + e.getMessage());
                System.exit(1);
            }
        });
    }
}
