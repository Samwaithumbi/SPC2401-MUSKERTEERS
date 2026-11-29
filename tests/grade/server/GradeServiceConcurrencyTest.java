
package grade.server;

import grade.notification.NotificationManager;
import org.junit.jupiter.api.Test;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class GradeServiceConcurrencyTest {

    @Test
    void shouldHandleConcurrentSubmissionsWithoutLostMarks()
            throws Exception {

        MarksStore store = new MarksStore();
        NotificationManager manager = new NotificationManager();

        GradeServiceImpl service =
                new GradeServiceImpl(store, manager, 0);

        int numberOfTasks = 20;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfTasks);

        CountDownLatch ready =
                new CountDownLatch(numberOfTasks);

        CountDownLatch start =
                new CountDownLatch(1);

        try {
            Future<?>[] futures = new Future<?>[numberOfTasks];

            for (int i = 0; i < numberOfTasks; i++) {
                final int studentNumber = i;

                futures[i] = executor.submit(() -> {
                    ready.countDown();
                    start.await();

                    service.submitMark(
                            "STUDENT-" + studentNumber,
                            "SPC2401",
                            studentNumber
                    );

                    return null;
                });
            }

            assertTrue(
                    ready.await(5, TimeUnit.SECONDS),
                    "Workers did not become ready"
            );

            start.countDown();

            for (Future<?> future : futures) {
                future.get(10, TimeUnit.SECONDS);
            }

            for (int i = 0; i < numberOfTasks; i++) {
                assertEquals(
                        i,
                        service.getMark(
                                "STUDENT-" + i,
                                "SPC2401"
                        )
                );
            }

        } finally {
            executor.shutdownNow();

            java.rmi.server.UnicastRemoteObject.unexportObject(
                    service, true
            );

            manager.close();
        }
    }
}
