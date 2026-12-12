
import com.library.LibraryManager;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LibraryUnitTests {

    @Test
    void testLateFeeCalculation() {
        LibraryManager mgr = new LibraryManager();
        assertEquals(0.0, mgr.calculateLateFee("STUDENT", "STANDARD", 10), 0.001);
        assertEquals(2.0, mgr.calculateLateFee("STUDENT", "STANDARD", 18), 0.001);
        assertEquals(1.25, mgr.calculateLateFee("FACULTY", "STANDARD", 35), 0.001);
        assertEquals(6.0, mgr.calculateLateFee("GUEST", "RARE", 10), 0.001);
    }

}