
package grade.server;

import grade.interfaces.GradeService;
import grade.interfaces.StudentListener;
import grade.model.GradeNotFoundException;
import grade.notification.NotificationManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import java.util.logging.Logger;

public class GradeServiceImpl
        extends UnicastRemoteObject
        implements GradeService {

    private static final Logger LOGGER =
            Logger.getLogger(GradeServiceImpl.class.getName());

    private final MarksStore marksStore;
    private final NotificationManager notificationManager;

   // Stores the original details of successfully processed requests.
private final ConcurrentMap<String, MarkRequest> completedRequests =
        new ConcurrentHashMap<>();

private record MarkRequest(
        String studentId,
        String unitCode,
        int mark
) {}

private static class RequestIdConflictException
        extends RuntimeException {

    public RequestIdConflictException(String message) {
        super(message);
    }
}

    public GradeServiceImpl(
        MarksStore marksStore,
        NotificationManager notificationManager,
        int servicePort
) throws RemoteException {

    super(servicePort);

    this.marksStore = marksStore;
    this.notificationManager = notificationManager;
}

    @Override
    public void submitMark(
            String studentId,
            String unitCode,
            int mark
    ) throws RemoteException {

        try {

            marksStore.saveMark(studentId, unitCode, mark);

            LOGGER.info(
                    "Mark submitted: student=" + studentId
                    + ", unit=" + unitCode
                    + ", mark=" + mark
            );

        } catch (IllegalArgumentException exception) {

            throw new RemoteException(
                    "Invalid mark submission: "
                    + exception.getMessage(),
                    exception
            );
        }
    }

    @Override
    public int getMark(
            String studentId,
            String unitCode
    ) throws RemoteException, GradeNotFoundException {

        return marksStore.getMark(studentId, unitCode);
    }

    @Override
    public void publishMarks(
            String unitCode
    ) throws RemoteException {

        if (unitCode == null || unitCode.isBlank()) {
            throw new RemoteException("Unit code is required");
        }

        marksStore.publishUnit(unitCode);

        LOGGER.info("Publishing marks for " + unitCode);

        // Notifications run independently.
        notificationManager.publish(unitCode);
    }

    @Override
    public void subscribe(
            String studentId,
            StudentListener listener
    ) throws RemoteException {

        try {

            notificationManager.subscribe(
                    studentId,
                    listener
            );

        } catch (IllegalArgumentException exception) {

            throw new RemoteException(
                    "Subscription failed: "
                    + exception.getMessage(),
                    exception
            );
        }
    }

    @Override
    public void unsubscribe(
            String studentId
    ) throws RemoteException {

        notificationManager.unsubscribe(studentId);
    }

    
@Override
public void submitMarkOnce(
        String requestId,
        String studentId,
        String unitCode,
        int mark
) throws RemoteException {

    if (requestId == null || requestId.isBlank()) {
        throw new RemoteException("Request ID is required");
    }

    MarkRequest requested =
            new MarkRequest(studentId, unitCode, mark);

    AtomicBoolean newlySubmitted = new AtomicBoolean(false);

    try {

        completedRequests.compute(requestId, (id, previous) -> {

            // This request ID has already been processed.
            if (previous != null) {

                // Same ID, different request details.
                if (!previous.equals(requested)) {
                    throw new RequestIdConflictException(
                            "Request ID already exists with different mark details"
                    );
                }

                // Same ID and same details: do not submit again.
                return previous;
            }

            // First successful submission for this request ID.
            marksStore.saveMark(studentId, unitCode, mark);

            newlySubmitted.set(true);

            return requested;
        });

        if (newlySubmitted.get()) {
            LOGGER.info("Mark submitted successfully. Request ID: "
                    + requestId);
        } else {
            LOGGER.info("Duplicate request ignored. Request ID: "
                    + requestId);
        }

    } catch (IllegalArgumentException exception) {

        throw new RemoteException(
                "Invalid mark submission: " + exception.getMessage(),
                exception
        );

    } catch (RequestIdConflictException exception) {

        throw new RemoteException(
                exception.getMessage(),
                exception
        );
    }
}
        }
