
import com.library.LibraryManager;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LibraryUnitTests {

    @Test
    void testLateFeeCalculation() {
        LibraryManager manager = new LibraryManager();
        assertEquals(0.0, manager.calculateLateFee("STUDENT", "STANDARD", 10), 0.001);
        assertEquals(2.0, manager.calculateLateFee("STUDENT", "STANDARD", 18), 0.001);
        assertEquals(1.25, manager.calculateLateFee("FACULTY", "STANDARD", 35), 0.001);
        assertEquals(6.0, manager.calculateLateFee("GUEST", "RARE", 10), 0.001);
    }

    @Test
    void testBorrowAndReturnBook() {
        LibraryManager manager = new LibraryManager();
        manager.addBook("111", "Java Basics", "Author A", "STANDARD");
        manager.registerMember("M1", "Alice", "a@test.edu", "123", "STUDENT", "EMAIL");

        String borrowRes = manager.borrowBook("M1", "111");
        assertTrue(borrowRes.startsWith("SUCCESS"));
        assertEquals("BORROWED", manager.findBook("111").status);

        String returnRes = manager.returnBook("111", 16);
        assertTrue(returnRes.contains("Late fee: $1.00"));
        assertEquals("AVAILABLE", manager.findBook("111").status);
    }

    @Test
    void testReferenceBookCannotBeBorrowed() {
        LibraryManager manager = new LibraryManager();
        manager.addBook("222", "Encyclopedia", "Editor", "REFERENCE");
        manager.registerMember("M1", "Alice", "a@test.edu", "123", "STUDENT", "EMAIL");

        String res = manager.borrowBook("M1", "222");
        assertTrue(res.startsWith("ERROR"));
    }

    @Test
    void testGuestCannotBookStudyRoom() {
        LibraryManager manager = new LibraryManager();
        manager.addStudyRoom("R1", "Pod 1", 4);
        manager.registerMember("G1", "Guest", "g@test.com", "999", "GUEST", "EMAIL");

        String res = manager.bookStudyRoom("G1", "R1", "10:00-11:00");
        assertTrue(res.startsWith("ERROR"));
    }

    @Test
    void testReportGeneration() {
        LibraryManager manager = new LibraryManager();
        manager.addBook("111", "Java Basics", "Author A", "STANDARD");
        String csv = manager.generateReport("CSV");
        assertTrue(csv.contains("ISBN,Title,Category,Status"));
        assertTrue(csv.contains("111,Java Basics,STANDARD,AVAILABLE"));
    }

}