import com.travelgraph.Connection;
import com.travelgraph.GraphConstructor;
import com.travelgraph.Stop;
import org.codehaus.plexus.util.dag.Vertex;
import org.jgrapht.Graph;
import org.junit.jupiter.api.Test;

import java.util.Set;


public class ConnectionTest {
    @Test
    public void testChosenConnection() {
        GraphConstructor gc = new GraphConstructor();
        String deltaID = "STIB-3520";
        System.out.println("number of distinct trips leaving delta's STIB Station: " + gc.deltaTripCounter );
        System.out.println("number of distinct routes leaving delta's STIB Station: " + gc.deltaDistinctEdgeCounter);
        System.out.println(gc.graph.outgoingEdgesOf(gc.stopMap.get(deltaID)).size());
        for (Connection connection: gc.graph.outgoingEdgesOf(gc.stopMap.get(deltaID)) ){
            System.out.println(connection.id) ;
        }
//        Graph G = gc.graph;
//        String stopID = "STIB-3520"; //delta
//        Stop stop ;
//        Set<Stop> stopSet= G.vertexSet();
//        Boolean found = false ;
//        for (Stop s : stopSet) {
//            if (s.id.equals(stopID)) {
//                stop = s;
//                found = true ;
//                Set<Connection> edges= G.outgoingEdgesOf(stop);
//                for (Connection c : edges) {
//                    System.out.println(c.name + c.longName + c.id + c.type);
//                }
//                break;
//            }
//        }
//        System.out.println(found);
    }
}
