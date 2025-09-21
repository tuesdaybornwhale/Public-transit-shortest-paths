import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.travelgraph.GraphConstructor;
import com.travelgraph.NotStronglyConnectedError;
import org.junit.jupiter.api.Test;

import com.travelgraph.DDOP;

public class DDOPTest {
    GraphConstructor gc;
    @Test
    public void testDDOPRandom() throws NotStronglyConnectedError {
        int tenInTheMorning = 36000;
        this.gc = new GraphConstructor();
        String source = pickRandomStop();
        String destination = pickRandomStop();
        Integer startTime = tenInTheMorning;
        Integer maximumWalkingTime = 180 ; //minutes
        DDOP dop = new DDOP(gc, source, destination,  startTime,
                maximumWalkingTime, null) ;

        System.out.println(dop.travelTimeToDestination);
        System.out.println(dop.itinerary);

    }

    public String pickRandomStop() {
        int n = gc.stopNumbering.getIndexList().size();
        int randomNum = ThreadLocalRandom.current().nextInt(0, n);
        String randomStopID = gc.stopNumbering.getIndexList().get(randomNum).id;
        return randomStopID;
    }

    @Test
    public void TestDDOPChooseParameters() throws NotStronglyConnectedError {
        this.gc = new GraphConstructor();
        // exemple
        int startTime = 36000; // 10h du matin.
        String source = "STIB-3546"; // une instance de delta de STIB
        String destination = "DELIJN-307853"; // une instance de delta de STIB

        String source1 = "STIB-5426";
        String destination1 = "DELIJN-307853";

        Integer maximumWalkingTime = 30 ; //unité minutes

        System.out.println("Testing DDOP using two 'same' stops, finding route from different instances of DELTA");
        DDOP selfTest = new DDOP(gc, source, destination,  startTime,
                maximumWalkingTime, null) ;

        System.out.println("Testing DDOP using two 'different' stops, finding route from HERRMAN-DEBROUX to DELTA");



        DDOP otherTest = new DDOP(gc, source1, destination1,  startTime, maximumWalkingTime, null) ;

        System.out.println("RESULTAT SELF ==========") ;
        System.out.println(selfTest.travelTimeToDestination);
        System.out.println(selfTest.itinerary);

        System.out.println("RESULTAT 2 ==========") ;
        System.out.println(otherTest.travelTimeToDestination);
        System.out.println(otherTest.itinerary);
    }
}
