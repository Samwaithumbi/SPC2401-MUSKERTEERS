package grade.server;

import grade.interfaces.GradeService;
import grade.notification.NotificationManager;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import java.util.logging.Logger;

public class GradeServer {

    private static final Logger LOGGER =
            Logger.getLogger(GradeServer.class.getName());

    public static void main(String[] args) {

        int registryPort = Integer.parseInt(
                System.getProperty("rmi.registry.port", "1099")
        );

        int servicePort = Integer.parseInt(
                System.getProperty("rmi.service.port", "1100")
        );

        String hostname = System.getProperty(
                "rmi.server.host", "localhost"
        );

        NotificationManager notificationManager = null;

        try {

            // Set this before exporting remote objects.
            System.setProperty(
                    "java.rmi.server.hostname", hostname
            );

            Registry registry =
                    LocateRegistry.createRegistry(registryPort);

            MarksStore marksStore = new MarksStore();

            notificationManager = new NotificationManager();

            GradeService service = new GradeServiceImpl(
                    marksStore,
                    notificationManager,
                    servicePort
            );

            registry.rebind("GradeService", service);

            NotificationManager manager = notificationManager;

            Runtime.getRuntime().addShutdownHook(
                    new Thread(() -> {
                        LOGGER.info("Shutting down KYUCampusGrade");

                        manager.close();
                    })
            );

            LOGGER.info(
                    "KYUCampusGrade server running"
            );

            LOGGER.info(
                    "Registry: " + hostname + ":" + registryPort
            );

            LOGGER.info(
                    "Service: " + hostname + ":" + servicePort
            );

            LOGGER.info("Service bound as GradeService");

        } catch (Exception exception) {

            LOGGER.severe(
                    "Server startup failed: "
                    + exception.getMessage()
            );

            exception.printStackTrace();

            if (notificationManager != null) {
                notificationManager.close();
            }
        }
    }
}