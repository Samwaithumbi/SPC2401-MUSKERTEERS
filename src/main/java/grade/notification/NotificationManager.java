
package grade.notification;

import grade.interfaces.StudentListener;
import grade.model.Subscription;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class NotificationManager implements AutoCloseable {

    private static final Logger LOGGER =
            Logger.getLogger(NotificationManager.class.getName());

    private static final long LEASE_MILLIS = 60_000;

    private final ConcurrentMap<String, Subscription> subscriptions =
            new ConcurrentHashMap<>();

    private final ExecutorService notificationPool =
            Executors.newFixedThreadPool(10);

    private final ScheduledExecutorService cleanupScheduler =
            Executors.newSingleThreadScheduledExecutor();

    public NotificationManager() {
        cleanupScheduler.scheduleAtFixedRate(
                this::removeExpiredSubscriptions,
                10,
                10,
                TimeUnit.SECONDS
        );
    }

    public void subscribe(String studentId, StudentListener listener) {

        if (studentId == null || studentId.isBlank() || listener == null) {
            throw new IllegalArgumentException(
                    "Student ID and listener are required"
            );
        }

        subscriptions.compute(studentId, (id, existing) -> {

            if (existing == null || existing.isExpired()) {
                return new Subscription(
                        studentId,
                        listener,
                        LEASE_MILLIS
                );
            }

            existing.updateListenerAndRenew(
                    listener,
                    LEASE_MILLIS
            );

            return existing;
        });

        LOGGER.info("Student subscribed or renewed: " + studentId);
    }

    public void unsubscribe(String studentId) {
        subscriptions.remove(studentId);
        LOGGER.info("Student unsubscribed: " + studentId);
    }

    public void publish(String unitCode) {

        List<Subscription> snapshot =
                new ArrayList<>(subscriptions.values());

        int activeCount = 0;

        for (Subscription subscription : snapshot) {

            if (subscription.isExpired()) {
                subscriptions.remove(
                        subscription.getStudentId(),
                        subscription
                );
                continue;
            }

            activeCount++;

            try {
                notificationPool.submit(() -> {

                    LOGGER.info(
                            "Attempting callback for student "
                            + subscription.getStudentId()
                    );

                    try {
                        subscription.getListener()
                                .markPublished(unitCode);

                        LOGGER.info(
                                "Notification delivered to "
                                + subscription.getStudentId()
                        );

                    } catch (RemoteException exception) {

                        LOGGER.log(
                                Level.WARNING,
                                "Remote callback failed for "
                                + subscription.getStudentId(),
                                exception
                        );

                        subscriptions.remove(
                                subscription.getStudentId(),
                                subscription
                        );

                    } catch (RuntimeException exception) {

                        LOGGER.log(
                                Level.SEVERE,
                                "Unexpected callback error for "
                                + subscription.getStudentId(),
                                exception
                        );
                    }
                });

            } catch (RejectedExecutionException exception) {

                LOGGER.log(
                        Level.SEVERE,
                        "Notification task rejected for "
                        + subscription.getStudentId(),
                        exception
                );
            }
        }

        LOGGER.info(
                "Publication requested for " + unitCode
                + ". Active subscriptions: " + activeCount
        );
    }

    private void removeExpiredSubscriptions() {

        subscriptions.entrySet().removeIf(
                entry -> entry.getValue().isExpired()
        );
    }

    @Override
    public void close() {

        notificationPool.shutdown();
        cleanupScheduler.shutdown();

        try {

            if (!notificationPool.awaitTermination(
                    5, TimeUnit.SECONDS)) {
                notificationPool.shutdownNow();
            }

            if (!cleanupScheduler.awaitTermination(
                    5, TimeUnit.SECONDS)) {
                cleanupScheduler.shutdownNow();
            }

        } catch (InterruptedException exception) {

            notificationPool.shutdownNow();
            cleanupScheduler.shutdownNow();

            Thread.currentThread().interrupt();
        }
    }
}
