import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.travelgraph.TimeFunctions;
import org.junit.jupiter.api.Test;

public class timeTest {
    @Test
    void test() {
        TimeFunctions timefunctions = new TimeFunctions();

        int t = 7284 ;
        String conversion = "02:01:24" ;
        assertEquals(timefunctions.decodeTime(t), conversion);
        assertEquals(
                timefunctions.encodeTime(timefunctions.decodeTime(t)), t);

        String inftyTime = "596523:14:07";
        assertEquals(timefunctions.encodeTime(inftyTime), Integer.MAX_VALUE);
    }
}
