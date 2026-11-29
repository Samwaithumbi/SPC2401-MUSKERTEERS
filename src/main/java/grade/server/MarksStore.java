
package grade.server;

import grade.model.GradeNotFoundException;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class MarksStore {

    private final ConcurrentMap<String, Integer> marks =
            new ConcurrentHashMap<>();

    private final ConcurrentMap<String, Boolean> publishedUnits =
            new ConcurrentHashMap<>();

    private String key(String studentId, String unitCode) {
        return studentId + ":" + unitCode;
    }

    public void saveMark(
            String studentId,
            String unitCode,
            int mark
    ) {
        validate(studentId, unitCode, mark);

        marks.put(key(studentId, unitCode), mark);

        // A new submission invalidates previous publication.
        publishedUnits.remove(unitCode);
    }

    public int getMark(
            String studentId,
            String unitCode
    ) throws GradeNotFoundException {

        Integer mark = marks.get(key(studentId, unitCode));

        if (mark == null) {
            throw new GradeNotFoundException(
                    "No mark found for student "
                    + studentId + " in " + unitCode
            );
        }

        return mark;
    }

    public void publishUnit(String unitCode) {
        publishedUnits.put(unitCode, true);
    }

    public boolean isPublished(String unitCode) {
        return publishedUnits.getOrDefault(unitCode, false);
    }

private void validate(
        String studentId,
        String unitCode,
        int mark
) {
    if (studentId == null || studentId.isBlank()) {
        throw new IllegalArgumentException(
                "Student ID is required"
        );
    }

    if (unitCode == null || unitCode.isBlank()) {
        throw new IllegalArgumentException(
                "Unit code is required"
        );
    }

    if (mark < 0 || mark > 100) {
        throw new IllegalArgumentException(
                "Mark must be between 0 and 100"
        );
    }
}
}
