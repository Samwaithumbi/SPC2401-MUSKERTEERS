
package grade.notification;

import grade.interfaces.StudentListener;
import org.junit.jupiter.api.Test;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class NotificationManagerTest {

    static class TestListener extends UnicastRemoteObject
            implements StudentListener {

        private final CountDownLatch notified =
                new CountDownLatch(1);

        private final AtomicInteger calls =
                new AtomicInteger();

        private volatile String receivedUnit;

        protected TestListener() throws RemoteException {
            super(0);
        }

        @Override
        public void markPublished(String unitCode)
                throws RemoteException {

            receivedUnit = unitCode;
            calls.incrementAndGet();
            notified.countDown();
        }
    }

    @Test
    void shouldNotifySubscribedStudent() throws Exception {
        NotificationManager manager = new NotificationManager();
        TestListener listener = new TestListener();

        try {
            manager.subscribe("2323", listener);
            manager.publish("SPC2401");

            assertTrue(listener.notified.await(5, TimeUnit.SECONDS));
            assertEquals(1, listener.calls.get());
            assertEquals("SPC2401", listener.receivedUnit);

        } finally {
            manager.unsubscribe("2323");
            manager.close();
            UnicastRemoteObject.unexportObject(listener, true);
        }
    }

    @Test
    void shouldNotNotifyUnsubscribedStudent() throws Exception {
        NotificationManager manager = new NotificationManager();
        TestListener listener = new TestListener();

        try {
            manager.subscribe("2323", listener);
            manager.unsubscribe("2323");
            manager.publish("SPC2401");

            assertFalse(listener.notified.await(1, TimeUnit.SECONDS));
            assertEquals(0, listener.calls.get());

        } finally {
            manager.close();
            UnicastRemoteObject.unexportObject(listener, true);
        }
    }
}
