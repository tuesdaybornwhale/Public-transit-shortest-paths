package com.travelgraph;

import java.util.HashMap;
import java.util.List;
import java.util.Set;

import org.jgrapht.graph.DirectedMultigraph;
import org.jgrapht.util.VertexToIntegerMapping;

/**
 * Cette classe lit les données dans les fichiers CSV grâce la classe {@link Loader Loader} et construit une structure de multigraphe
 * représentant le réseau de transport.
*/

public class GraphConstructor {
    // multigraphe dirigé dont les sommets sont les arrêts (Stop) et les arcs les transports (Connection)
    public final DirectedMultigraph<Stop,Connection> graph;
    /* dictionnaire dont les clés sont les identifiants des arrêts des fichiers stops.csv et les valeurs
       les arrêts correspondants */
    public final HashMap<String, Stop> stopMap;
    public final HashMap<String, Integer> routeIndexes;
    public VertexToIntegerMapping<Stop> stopNumbering;
    public List<String[]> routes = Loader.parseRoutes();

    public final float WALKABLE_TIME = 15;                                  // temps de marche maximal (en minutes)
    public final float WALK_SPEED = 5;                                      // vitesse de marche (en km/h)
    public final float WALKABLE_DISTANCE = WALK_SPEED * WALKABLE_TIME / 60; // distance maximale de marche (en km)
    
    public int deltaDistinctEdgeCounter;
    public int deltaTripCounter;

    public GraphConstructor() {
        graph = new DirectedMultigraph<>(Connection.class);
        stopMap = constructVertices();
        routeIndexes = createRouteHashMap();
        stopNumbering = new VertexToIntegerMapping<>(graph.vertexSet());
        deltaDistinctEdgeCounter = 0;
        deltaTripCounter = 0;

        constructEdges();
    }

    /**
     * Utilise les arrêts donnés dans les fichiers stops.csv comme sommets du graphe et construit un dictionnaire
     * @return dictionnaire dont les clés sont les identifiants des arrêts et les valeurs l'arrêt associé
     */
    private HashMap<String, Stop> constructVertices() {
        HashMap<String, Stop> res = new HashMap<>();

        for (Stop stop : Loader.parseStops()) {
            graph.addVertex(stop);
            res.put(stop.id, stop);
        }

        return res;
    }

    /**
     * Cette méthode crée un HashMap qui mange un string route_id et donne l'indice des informations pour cette route
     * (les infos qui correspondent à routes.csv). Ce HashMap permettra d'accéder en temps constant aux données
     * associées à une route à partir de son route_id.
     * @see #constructEdges constructEdges
     */
    private HashMap<String, Integer> createRouteHashMap() {
        HashMap<String, Integer> res = new HashMap<>();

        for (int i = 0; i < routes.size(); i++) {
            res.put(routes.get(i)[0], i);
        }

        return res;
    }

    private void constructEdges() {
        for (Company company : Company.values()) {
            constructEdges(company);
        }
    }

    /**
     * Cette méthode suppose que les sommets du graphe ont déjà été construits, et construit à partir des données de
     * {@link Loader#parseStopTimes(Company) Loader.parseStopTimes} et {@link Loader#parseRoutes Loader.parseRoutes}
     * les arrêtes du graphe.
     * <p>L'algorithme parcourt les données de {@code Loader.parseStopTimes}. Le trajet en train d'être parcouru est stocké dans la variable
     * currentTripID, et le dernier arrêt visité dans previousStopID.</p>
     * <p>À chaque instance de la boucle, l'algorithme lit une ligne de {@code Loader.parseStopTimes} et crée,
     * s'il n'existe pas encore, un arc {@code Connection} qui lie l'arrêt précédent à l'arrêt actuel par le trajet actuel.
     * Ensuite, il ajoute aux horaires associés à cet arc l'heure d'arrivée à l'arrêt actuel.</p>
     * @param company compagnie de transport à utiliser pour {@code Loader.parseStopTimes}
     * @see Loader
     * @see Connection
     */
    private void constructEdges(Company company) {
        List<String[]> stopTimes = Loader.parseStopTimes(company);

        HashMap<String, String> tripToRoute = Loader.parseTrips();
        
        String[] currentTrip = stopTimes.get(0);
        String currentTripId = currentTrip[0];
        String previousStopId = currentTrip[2];

        for (int i = 1; i < stopTimes.size(); i++) {
            currentTrip = stopTimes.get(i);
            String tripId = currentTrip[0];
            String stopId = currentTrip[2];

            if (tripId.equals(currentTripId) && !previousStopId.equals(stopId)) {
                String tripDepartureTime = stopTimes.get(i-1)[1];
                String tripArrivalTime = currentTrip[1]; // arrival time at stopID
                String routeId = tripToRoute.get(tripId);
                Company companyName = parseCompanyName(routeId);
                int index = routeIndexes.get(routeId);

                String type = routes.get(index)[3];
                String routeLongName = routes.get(index)[2];
                String routeName;

                if (companyName == Company.SNCB) {
                    type += " (" + routes.get(index)[1] + ")";
                    routeName = routeLongName;
                } else {
                    routeName = routes.get(index)[1];
                }
                /* tripId.equals(currentTripId)     vérifie que les identifiants du trajet sont les mêmes
                   !previousStopId.equals(stopId)   vérifie que les identifiants des arrêts d'un même trajet
                                                    ne sont pas les mêmes (pour éviter les boucles)          */
                Set<Connection> connections = graph.getAllEdges(stopMap.get(previousStopId), stopMap.get(stopId));
                boolean exists = false;

                for (Connection connection : connections) {
                    /* si la connection existe déjà, on rajoute simplement ce trip, qui est une instance de la
                    connexion, avec le temps d'arrivée au stop stopID */
                    if (connection.id.equals(routeId)) {
                        exists = true;
                        connection.addDepartureTime(tripDepartureTime);
                        connection.addArrivalTime(tripArrivalTime);
                        break;
                    }
                }

                if (!exists) {
                    // si la connection n'existait pas, on la rajoute avec l'heure d'arrivée de ce trip
                    Connection connection = new Connection(routeId, routeName, routeLongName, companyName, type);
                    graph.addEdge(stopMap.get(previousStopId), stopMap.get(stopId), connection);
                    connection.addDepartureTime(tripDepartureTime);
                    connection.addArrivalTime(tripArrivalTime);
                }
            } else {
                /* Si tripID n'est pas égal à currentTripId, ça veut dire que stopId est l'identifiant du point de départ
                du trip suivant. Alors, on ne crée pas un arc entre stopID et previousStopID parce qu'il s'agit
                du premier stop et dernier stop de deux trajets distincts. */
                currentTripId = tripId;
            }
            previousStopId = stopId; // le dernier stop visité dévient le précédent
        }

        for (Connection connection : graph.edgeSet()) {
            connection.sortTimes();
        }
    }

    /**
     * À partir de l'identifiant d'une route, renvoie le nom de la compagnie de transport associée
     * @param routeId route parcourue
     * @return compagnie de transport associée
     * @throws Error si la route parcourue ne correspond à aucune compagnie de {@code Company}
     */
    private Company parseCompanyName(String routeId) throws Error {
        for (Company company : Company.values()) {
            if (routeId.startsWith(company.toString())) {
                return company;
            }
        }
        throw new Error("The route id corresponding to the given index does not belong to any Company. Either the route id is incorrect or the Company element does not exist.");
    }
}