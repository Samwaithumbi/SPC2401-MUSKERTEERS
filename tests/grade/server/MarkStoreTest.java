
package grade.server;

import grade.model.GradeNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MarksStoreTest {

    private MarksStore marksStore;

    @BeforeEach
    void setUp() {
        marksStore = new MarksStore();
    }

    @Test
    void shouldSaveAndRetrieveMark() throws GradeNotFoundException {
        marksStore.saveMark("2323", "SPC2401", 85);

        assertEquals(85, marksStore.getMark("2323", "SPC2401"));
    }

    @Test
    void shouldThrowExceptionWhenMarkDoesNotExist() {
        assertThrows(
                GradeNotFoundException.class,
                () -> marksStore.getMark("9999", "SPC2401")
        );
    }

    @Test
    void shouldRejectMarkAbove100() {
        assertThrows(
                IllegalArgumentException.class,
                () -> marksStore.saveMark("2323", "SPC2401", 150)
        );
    }

    @Test
    void shouldRejectNegativeMark() {
        assertThrows(
                IllegalArgumentException.class,
                () -> marksStore.saveMark("2323", "SPC2401", -1)
        );
    }

    @Test
    void shouldAcceptBoundaryMarks() throws GradeNotFoundException {
        marksStore.saveMark("2323", "SPC2401", 0);
        marksStore.saveMark("2324", "SPC2401", 100);

        assertEquals(0, marksStore.getMark("2323", "SPC2401"));
        assertEquals(100, marksStore.getMark("2324", "SPC2401"));
    }

    @Test
    void shouldRejectBlankStudentId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> marksStore.saveMark("", "SPC2401", 70)
        );
    }

    @Test
    void shouldRejectBlankUnitCode() {
        assertThrows(
                IllegalArgumentException.class,
                () -> marksStore.saveMark("2323", " ", 70)
        );
    }

    @Test
    void shouldInvalidatePublicationAfterNewSubmission() {
        marksStore.publishUnit("SPC2401");

        assertTrue(marksStore.isPublished("SPC2401"));

        marksStore.saveMark("2323", "SPC2401", 75);

        assertFalse(marksStore.isPublished("SPC2401"));
    }

    @Test
    void shouldKeepMarksForDifferentStudentsSeparate()
            throws GradeNotFoundException {
        marksStore.saveMark("2323", "SPC2401", 75);
        marksStore.saveMark("2324", "SPC2401", 90);

        assertEquals(75, marksStore.getMark("2323", "SPC2401"));
        assertEquals(90, marksStore.getMark("2324", "SPC2401"));
    }
}
