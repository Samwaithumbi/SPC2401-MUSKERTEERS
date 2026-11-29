package grade.model;

import grade.interfaces.StudentListener;

public class Subscription {

    private final String studentId;
    private volatile StudentListener listener;
    private volatile long expiresAt;

    public Subscription(
            String studentId,
            StudentListener listener,
            long leaseMillis
    ) {
        this.studentId = studentId;
        updateListenerAndRenew(listener, leaseMillis);
    }

    public String getStudentId() {
        return studentId;
    }

    public StudentListener getListener() {
        return listener;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiresAt;
    }

    public synchronized void updateListenerAndRenew(
            StudentListener newListener,
            long leaseMillis
    ) {
        if (newListener == null) {
            throw new IllegalArgumentException(
                    "Listener is required"
            );
        }

        listener = newListener;
        expiresAt = System.currentTimeMillis() + leaseMillis;
    }
}