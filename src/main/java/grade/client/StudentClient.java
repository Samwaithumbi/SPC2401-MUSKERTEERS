
package grade.client;

import grade.interfaces.GradeService;
import grade.interfaces.StudentListener;
import grade.model.GradeNotFoundException;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

import java.util.Scanner;
import java.util.logging.Logger;

public class StudentClient
        extends UnicastRemoteObject
        implements StudentListener {

    private static final Logger LOGGER =
            Logger.getLogger(StudentClient.class.getName());

    private final String studentId;

    public StudentClient(String studentId)
            throws RemoteException {

        super(0);
        this.studentId = studentId;
    }

    @Override
    public void markPublished(String unitCode)
            throws RemoteException {

        System.out.println(
                "\n*** NOTIFICATION ***"
                + "\nMarks published for " + unitCode
                + "\nYou can now retrieve your mark."
        );
    }

    public static void main(String[] args) {

        if (args.length < 1) {
            System.out.println(
                    "Usage: StudentClient <studentId>"
            );
            return;
        }

        String studentId = args[0];

        String host = System.getProperty(
                "rmi.server.host", "localhost"
        );

        int port = Integer.parseInt(
                System.getProperty("rmi.registry.port", "1099")
        );

        StudentClient client = null;

        try {

            Registry registry =
                    LocateRegistry.getRegistry(host, port);

            GradeService service =
                    (GradeService) registry.lookup("GradeService");

            client = new StudentClient(studentId);

            service.subscribe(studentId, client);

            LOGGER.info("Subscribed as " + studentId);

            try (Scanner scanner = new Scanner(System.in)) {

                while (true) {

                    System.out.println("\n=== STUDENT MENU ===");
                    System.out.println("1. Get mark");
                    System.out.println("2. Renew subscription");
                    System.out.println("3. Unsubscribe and exit");
                    System.out.print("Choose: ");

                    String choice = scanner.nextLine();

                    switch (choice) {

                        case "1" -> {

                            System.out.print("Unit code: ");
                            String unitCode = scanner.nextLine();

                            try {

                                int mark = service.getMark(
                                        studentId,
                                        unitCode
                                );

                                System.out.println(
                                        "Your mark: " + mark
                                );

                            } catch (GradeNotFoundException exception) {

                                System.out.println(
                                        exception.getMessage()
                                );
                            }
                        }

                        case "2" -> {

                            service.subscribe(studentId, client);

                            System.out.println(
                                    "Subscription renewed."
                            );
                        }

                        case "3" -> {

                            service.unsubscribe(studentId);

                            System.out.println(
                                    "Unsubscribed successfully."
                            );

                            return;
                        }

                        default ->
                                System.out.println("Invalid option.");
                    }
                }
            }

        } catch (RemoteException exception) {

            LOGGER.severe(
                    "Remote communication failed: "
                    + exception.getMessage()
            );

        } catch (Exception exception) {

            LOGGER.severe(
                    "Student client error: "
                    + exception.getMessage()
            );

        } finally {

            if (client != null) {

                try {
                    UnicastRemoteObject.unexportObject(
                            client, true
                    );
                }  catch (Exception exception) {

                        LOGGER.severe(
                                "Student client error: " + exception.getMessage()
                        );

}
            }
        }
    }
}
