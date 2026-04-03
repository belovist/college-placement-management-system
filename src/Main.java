import com.placementcell.config.AppConfig;
import com.placementcell.database.Database;
import com.placementcell.database.SchemaInitializer;
import com.placementcell.service.PlacementDataService;
import com.placementcell.service.SeedService;
import com.placementcell.ui.PlacementManagementFrame;
import com.placementcell.ui.UiTheme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        AppConfig config = AppConfig.load();
        Database database = new Database(config);

        try {
            SchemaInitializer.initialize(database, config.schemaPath());
            SeedService.seedDemoData(database);
            UiTheme.applyLookAndFeel();

            PlacementDataService dataService = new PlacementDataService(database);
            SwingUtilities.invokeLater(() -> {
                PlacementManagementFrame frame = new PlacementManagementFrame(dataService);
                frame.setVisible(true);
            });
        } catch (Exception exception) {
            System.err.println("Unable to start the application.");
            System.err.println("Check MySQL, then verify config/db.properties or the db.* system properties.");
            JOptionPane.showMessageDialog(
                    null,
                    exception.getMessage() == null ? exception.toString() : exception.getMessage(),
                    "Unable to start CPMS",
                    JOptionPane.ERROR_MESSAGE
            );
            exception.printStackTrace();
        }
    }
}
