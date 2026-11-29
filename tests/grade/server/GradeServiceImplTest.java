
package grade.server;

import grade.model.GradeNotFoundException;
import grade.notification.NotificationManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.rmi.RemoteException;

import static org.junit.jupiter.api.Assertions.*;

class GradeServiceImplTest {

    private MarksStore store;
    private NotificationManager notificationManager;
    private GradeServiceImpl service;

    @BeforeEach
    void setUp() throws Exception {
        store = new MarksStore();
        notificationManager = new NotificationManager();
        service = new GradeServiceImpl(
                store,
                notificationManager,
                0
        );
    }

    @AfterEach
    void tearDown() throws Exception {
        if (service != null) {
            java.rmi.server.UnicastRemoteObject.unexportObject(
                    service, true
            );
        }

        if (notificationManager != null) {
            notificationManager.close();
        }
    }

    @Test
    void shouldSubmitAndRetrieveMark() throws Exception {
        service.submitMark("2323", "SPC2401", 85);

        assertEquals(
                85,
                service.getMark("2323", "SPC2401")
        );
    }

    @Test
    void shouldRejectInvalidMark() {
        assertThrows(
                RemoteException.class,
                () -> service.submitMark(
                        "2323", "SPC2401", 150
                )
        );
    }

    @Test
    void shouldReturnExceptionForUnknownStudent() {
        assertThrows(
                GradeNotFoundException.class,
                () -> service.getMark(
                        "9999", "SPC2401"
                )
        );
    }

    @Test
    void shouldRejectBlankRequestId() {
        assertThrows(
                RemoteException.class,
                () -> service.submitMarkOnce(
                        " ", "2323", "SPC2401", 80
                )
        );
    }

    @Test
    void shouldAcceptSameRequestIdWithSameDetails()
            throws Exception {
        service.submitMarkOnce(
                "REQ-001", "2323", "SPC2401", 80
        );

        service.submitMarkOnce(
                "REQ-001", "2323", "SPC2401", 80
        );

        assertEquals(
                80,
                service.getMark("2323", "SPC2401")
        );
    }

    @Test
    void shouldRejectSameRequestIdWithDifferentDetails() {
        assertDoesNotThrow(() ->
                service.submitMarkOnce(
                        "REQ-002", "2323", "SPC2401", 80
                )
        );

        assertThrows(
                RemoteException.class,
                () -> service.submitMarkOnce(
                        "REQ-002", "2323", "SPC2401", 90
                )
        );
    }

    @Test
    void shouldRejectBlankUnitWhenPublishing() {
        assertThrows(
                RemoteException.class,
                () -> service.publishMarks(" ")
        );
    }
}
