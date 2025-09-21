import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;

import com.travelgraph.Company;
import com.travelgraph.Loader;

/* Cette méthode teste si les contenus du fichier stop_times.csv de delijn ont été bien triés par la méthode
DL_sort dans Loader. Test réussi
 */
public class LoaderTest {
    @Test
    public void isDelijnStopTimesSorted() {
        int prevStopSequence = 0;
        int currentStopSequence;
        String currentTripId;

        List<String[]> deLijnStopTimes = Loader.parseStopTimes(Company.DELIJN);
        String prevTripId = deLijnStopTimes.get(0)[0];

        for (String[] stopTime : deLijnStopTimes) {
            currentStopSequence = Integer.parseInt(stopTime[3]);
            currentTripId = stopTime[0];
            assertTrue((currentStopSequence == 1 + prevStopSequence & Objects.equals(currentTripId, prevTripId)) || currentStopSequence == 1);
            prevStopSequence = currentStopSequence;
            prevTripId = currentTripId;
        }
    }

    @Test
    public void isParsedCorrectly() {
        /*
            Vérifie si une ligne dont le nom contient une virgule est parse correctement
        */
        List<String[]> routes = Loader.parseRoutes();
        boolean isParsedCorrectly = false;

        for (String[] route : routes) {
            if (route[2].equals("Circuits du Borinage (Wasmes, Warquignies,...)")) {
                isParsedCorrectly = true;
            }
        }

        assertTrue(isParsedCorrectly);
    }

    @Test
    public void canStopsBeParsed() {
        /*
            Vérifie que les fichiers stops.csv peuvent traités correctement
        */
        try {
            Loader.parseStops();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    @Test
    public void canRoutesBeParsed() {
        /*
            Vérifie que les fichiers stops.csv peuvent traités correctement
        */
        try {
            Loader.parseRoutes();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    @Test
    public void canTripsBeParsed() {
        /*
            Vérifie que les fichiers stops.csv peuvent traités correctement
        */
        try {
            Loader.parseTrips();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    @Test
    public void canStopTimesBeParsed() {
        /*
            Vérifie que les fichiers stops.csv peuvent traités correctement
        */
       Company currentCompany = null;

        try {
            for (Company company : Company.values()) {
                currentCompany = company;
                Loader.parseStopTimes(company);
                System.out.println("Test passed for company " + currentCompany);
            }
        } catch (Exception e) {
            fail("An error occured for the company " + currentCompany + "\n" + e.getMessage());
        }
    }
}
