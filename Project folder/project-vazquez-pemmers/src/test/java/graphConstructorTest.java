import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.travelgraph.GraphConstructor;
import com.travelgraph.Loader;
import com.travelgraph.Stop;

public class graphConstructorTest {
    @Test
    void constructStops() {
        /*
            Ce test vérifie en temps O(|V|^2) que les noeuds du graphe contruits par com.travelgraph.GraphConstructor
            correspondent à la liste de Stops utilisée.
            =========Test passé======
        */

        // passed
        GraphConstructor constructor = new GraphConstructor();
        List<Stop> stops = Loader.parseStops();
        assertEquals(constructor.graph.vertexSet().size(), stops.size(),
                "Graph should have the same number of stops as the list of  but doesn't");

        // passed
        HashMap<String, Stop> stopIDMap = constructor.stopMap ;
        for (String stopID : stopIDMap.keySet()) {
            assertTrue(stopIDMap.get(stopID) != null, "Stop ID " + stopID + " has null object associated");
        }

        // not passed
        // fails test because of some problems with definition of stop equality.
        int counter = 0;
        for (Stop stop : stops) {
            counter++;
            assertTrue(constructor.graph.containsVertex(stop),
                    "Stop " + stop + "with name, id " + stop.name + stop.id+ " has not been added to graph" + counter);
        }
    }

    @Test
    void constructEdges() {
        /*
            
        */
        GraphConstructor constructor = new GraphConstructor() ;
        List<String> testStops = new ArrayList<>();
        testStops.add("Herrmann-Debroux");
        testStops.add("Demey");
        testStops.add("Beaulieu");
        testStops.add("Delta");
        for (int i = 0; i < testStops.size(); i++) {
            assert constructor.graph.containsVertex(constructor.stopMap.get(testStops.get(i)));
        }
    }
}