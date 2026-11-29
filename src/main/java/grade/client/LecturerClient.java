
package grade.client;

import grade.interfaces.GradeService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.UUID;
import java.util.Scanner;
import java.util.logging.Logger;
;

public class LecturerClient {

    private static final Logger LOGGER =
            Logger.getLogger(LecturerClient.class.getName());

    public static void main(String[] args) {

        String host = System.getProperty(
                "rmi.server.host", "localhost"
        );

        int port = Integer.parseInt(
                System.getProperty("rmi.registry.port", "1099")
        );

        try {

            Registry registry =
                    LocateRegistry.getRegistry(host, port);

            GradeService service =
                    (GradeService) registry.lookup("GradeService");

            LOGGER.info("Connected to GradeService at " + host);

            try (Scanner scanner = new Scanner(System.in)) {

                while (true) {

                    System.out.println("\n=== LECTURER MENU ===");
                    System.out.println("1. Submit mark");
                    System.out.println("2. Publish marks");
                    System.out.println("3. Exit");
                    System.out.print("Choose: ");

                    String choice = scanner.nextLine();

                    switch (choice) {

                        case "1" -> {

                            System.out.print("Student ID: ");
                            String studentId = scanner.nextLine();

                            System.out.print("Unit code: ");
                            String unitCode = scanner.nextLine();

                            System.out.print("Mark: ");
                            int mark = Integer.parseInt(
                                    scanner.nextLine()
                            );

                            String requestId =
                                    UUID.randomUUID().toString();

                            service.submitMarkOnce(
                                    requestId,
                                    studentId,
                                    unitCode,
                                    mark
                            );

                            System.out.println(
                                    "Mark submitted successfully."
                            );
                        }

                        case "2" -> {

                            System.out.print("Unit code: ");
                            String unitCode = scanner.nextLine();

                            service.publishMarks(unitCode);

                            System.out.println(
                                    "Publication initiated."
                            );
                        }

                        case "3" -> {
                            System.out.println("Exiting...");
                            return;
                        }

                        default ->
                                System.out.println("Invalid option.");
                    }
                }
            }

        } catch (NumberFormatException exception) {

            LOGGER.warning("Please enter a valid numeric mark.");

        } catch (Exception exception) {

            LOGGER.severe(
                    "Lecturer client error: "
                    + exception.getMessage()
            );
        }
    }
}
