
package grade.interfaces;

import grade.model.GradeNotFoundException;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface GradeService extends Remote {

    void submitMark(
            String studentId,
            String unitCode,
            int mark
    ) throws RemoteException;

    int getMark(
            String studentId,
            String unitCode
    ) throws RemoteException, GradeNotFoundException;

    void publishMarks(
            String unitCode
    ) throws RemoteException;

    void subscribe(
            String studentId,
            StudentListener listener
    ) throws RemoteException;

    void unsubscribe(
            String studentId
    ) throws RemoteException;

    // Additional operation for idempotent retries.
    void submitMarkOnce(
            String requestId,
            String studentId,
            String unitCode,
            int mark
    ) throws RemoteException;
}
