import com.library.decorator.RareBookFeeDecorator;
import com.library.facade.LibraryFacade;
import com.library.factory.Member;
import com.library.factory.MemberFactory;
import com.library.strategy.FeeCalculationStrategy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LibraryUnitTests {

    @Test
    void testStrategyAndDecoratorLateFees() {
        Member student = MemberFactory.createMember("STUDENT", "M1", "Alice", "a@edu", "EMAIL");
        assertEquals(0.0, student.getFeeStrategy().calculateFee(14), 0.001);
        assertEquals(2.0, student.getFeeStrategy().calculateFee(18), 0.001);

        FeeCalculationStrategy rareGuest = new RareBookFeeDecorator(
                MemberFactory.createMember("GUEST", "G1", "Bob", "b@com", "EMAIL").getFeeStrategy());
        assertEquals(6.0, rareGuest.calculateFee(10), 0.001);
    }

    @Test
    void testStateAndFacadeBorrowReturn() {
        LibraryFacade facade = new LibraryFacade();
        facade.addBook("111", "Java Basics", "Author", "STANDARD");
        facade.registerMember("STUDENT", "M1", "Alice", "a@edu", "EMAIL");

        assertTrue(facade.borrowBook("M1", "111").startsWith("SUCCESS"));
        assertEquals("BORROWED", facade.getBook("111").getStatus());
        assertThrows(IllegalStateException.class, () -> facade.borrowBook("M1", "111"));

        double fee = facade.returnBook("111", 16);
        assertEquals(1.0, fee, 0.001);
        assertEquals("AVAILABLE", facade.getBook("111").getStatus());
    }

    @Test
    void testReferenceBookCannotBeBorrowed() {
        LibraryFacade facade = new LibraryFacade();
        facade.addBook("222", "Encyclopedia", "Editor", "REFERENCE");
        facade.registerMember("STUDENT", "M1", "Alice", "a@edu", "EMAIL");

        assertThrows(IllegalStateException.class, () -> facade.borrowBook("M1", "222"));
    }

    @Test
    void testStudyRoomGuestAndDoubleBookingRules() {
        LibraryFacade facade = new LibraryFacade();
        facade.addStudyRoom("R101");
        facade.registerMember("GUEST", "G1", "Charlie", "c@com", "EMAIL");
        facade.registerMember("STUDENT", "M1", "Alice", "a@edu", "EMAIL");
        facade.registerMember("FACULTY", "M2", "Dr. Bob", "555-0102", "SMS");

        assertThrows(IllegalStateException.class, () -> facade.bookStudyRoom("G1", "R101", "10:00-11:00"));
        assertTrue(facade.bookStudyRoom("M1", "R101", "10:00-11:00").startsWith("SUCCESS"));
        assertThrows(IllegalStateException.class, () -> facade.bookStudyRoom("M2", "R101", "10:00-11:00"));
    }

    @Test
    void testBuilderCsvReport() {
        LibraryFacade facade = new LibraryFacade();
        facade.addBook("111", "Java Basics", "Author", "STANDARD");
        String csv = facade.generateReport("CSV");
        assertTrue(csv.contains("ISBN,Title,Category,Status"));
        assertTrue(csv.contains("111,Java Basics,STANDARD,AVAILABLE"));
    }
}