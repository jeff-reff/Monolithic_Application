import com.library.LibraryDriver;
import com.library.LibraryManager;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LibraryAcceptanceTest {

    @Test
    void testEndToEndStudentBorrowReturnAndRoomBooking() {
        LibraryManager manager = new LibraryManager();
        LibraryDriver.seedData(manager);

        String borrow = manager.borrowBook("M1", "978-0134685991");
        assertTrue(borrow.startsWith("SUCCESS"));

        String conflict = manager.borrowBook("M2", "978-0134685991");
        assertTrue(conflict.startsWith("ERROR"));

        String roomRes = manager.bookStudyRoom("M1", "R101", "14:00-16:00");
        assertTrue(roomRes.startsWith("SUCCESS"));

        String returnRes = manager.returnBook("978-0134685991", 18);
        assertTrue(returnRes.contains("$2.00"));

        String cancelRes = manager.cancelRoomBooking("R101");
        assertTrue(cancelRes.startsWith("SUCCESS"));

        assertEquals(4, manager.notificationLog.size());
    }
}