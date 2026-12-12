import com.library.LibraryDriver;
import com.library.facade.LibraryFacade;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LibraryAcceptanceTest {

    @Test
    void testEndToEndLibraryWorkflow() {
        LibraryFacade facade = new LibraryFacade();
        LibraryDriver.seedData(facade);

        // 1. Student Alice borrows Effective Java
        assertTrue(facade.borrowBook("M1", "978-0134685991").startsWith("SUCCESS"));

        // 2. Faculty Dr. Bob cannot borrow the already-borrowed book
        assertThrows(IllegalStateException.class, () -> facade.borrowBook("M2", "978-0134685991"));

        // 3. Guest Charlie cannot book a study room
        assertThrows(IllegalStateException.class, () -> facade.bookStudyRoom("M3", "R101", "10:00-11:00"));

        // 4. Alice books study room R101
        assertTrue(facade.bookStudyRoom("M1", "R101", "14:00-16:00").startsWith("SUCCESS"));

        // 5. Alice returns the book 4 days late (18 days kept -> $2.00 fee)
        double fee = facade.returnBook("978-0134685991", 18);
        assertEquals(2.00, fee, 0.001);

        // 6. Verify 3 Observer notifications were logged (borrow, room book, return)
        assertEquals(3, facade.getNotificationAuditLog().size());
    }
}