package com.travelgraph;
import static java.lang.Math.max;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.jgrapht.Graph;

import edu.princeton.cs.algs4.IndexMinPQ;

/**
 * Algorithme Dynamic Dijkstra One Pair (DDOP). Le constructeur crée une variable this.itinerary qui contient un string
 * décrivant (comme dans l'énoncé du projet) le plus court itineraire. Il maintient de plus une liste, indexée
 * par les sommets, qui donne le meilleur temps de trajet trouvé de la source au sommet.
 * Ce code ccontient des modifications pour implémenter aussi un algorithme A* avec une heuristique time-dependent
 * ALT. Le code pour la création du tableau heuristique est dans landmarkHeuristic.java. Ce code suppose qu'on reçoit
 * le tableau heuristique pour les landmarks étant agnostique sur comment le tableau a été créé.
 * On peut executer un DDOP classique sans heuristique en méttant la table heuristique à 'null'.
 * On peut executer un Dynamic Dijkstra All pairs (single source) méttant String destination = ""
 */
public class DDOP {
    private final String source;  // source représente le stopID du stop source
    private final String destination; // destination représente le stopID du stop destination
    private final Graph<Stop, Connection> G; // Graph<Stop, Connection> objet
    private final Integer startTime; // temps de départ, donné en sécondes

    // références qui viennent de l'objet graphConstructor
    private final Map<Stop, Integer> stopNumbering; // bijection Stop -> number. numérotation des stops.
    private final List<Stop> stopList; // inverse de stopNumbering
    // stopIDMap est une bijection String stopID -> Stop stop, où stop es le sommet dans G qui représente la station à ID stopID
    private final HashMap<String, Stop> stopIDMap;
    private final Integer[][][] heuristicTable ; // table d'heuristiques

    /* tableaux pour l'execution de DDOP
    distances est un tableau qui à distances[i] associe la meilleure distance (en sécondes) d'un trajet de la source
    au i-ème (stopList[i]) sommet.
     */
    public final Integer[] distances;
    /* La liste predecessors sont indexés par la numérotation des stops (graphConstructor.stopNumbering). Une ligne du
    tableau contient les donnéss du stop précédent dans le meilleur trajet partant de la source vers le stop associé
    à cette ligne. Ces données sont:

    [prevStopID, departureTime, arrivalTime, routeType, companyName, routeName, totalWalkedTime]

    Ce tableau permet de récupérer facilement toutes les informations importantes du trajet optimal de la source
    au Stop.
     */
    private final String[][] predecessors ;

    /* IndexMinPQ est un PQ qui de plus permet de changer le Key d'un objet en temps logarithmique. Ceci est utile
    pour l'execution de Dijkstra, car sinon l'actualisation du plus court chemin d'un sommet dans le PQ serait
    linéare en le nombre de sommets. On le note IPQ
    */
    private final IndexMinPQ<Integer> pq ;
    /* dans l'execution du code A*, le IPQ garde les valeurs g(v) + h(g,g(v)), où g(v) est le temps minimal d'un
    trajet déjà trouvé, et h(g, g(v)) est la valeur de l'heuristique de g en le temps qu'on arrive en g. Le tableau
    currentHeuristicValue est indéxé par les sommets, et garde la valeur h(g, g(v)) pour pouvoir soustraire cette
    valeur de la valeur du IPQ afin de savoir le vrai temps de trajet.
     */
    private final Integer[] currentHeuristicValues;
    // données reponse.
    // meilleur temps à la destination, accéssible à l'utilisateur après l'execution de l'algorithme
    public final Integer travelTimeToDestination;
    public String itinerary; // String itinerary est la réponse de la requête, formatée comme dans l'énoncé

    // variables auxilliares
    private final double walkingSpeed = 4; // donné en km/h
    /* maximumWalkingTime est donné comme paramètre dans la construction, en minutes. Il donne le temps maximal de
    marche qui est acceptable pour l'utilisateur dans son trajet.
     */
    private final double maximumWalkingTime; // minutes
    private final Integer infty = Integer.MAX_VALUE;

    /* cette variable suive si le graphe est fortement connexe. Elle est mise à false quand un stop qui a une clé
    infinie est retiré de la file, car ceci indique qu'on ne peut pas atteindre ce stop d'après la source.
     */
    private Boolean stronglyConnectedMarker ;


    /**
     * @param graphConstructor objet qui contient un Graph<Stop, Connection> ainsi que le tableau List<Stop> stopList
     *                         son inverse Map<Stop, Integer> et le HashMap<String,
     * @param source source stop ID string
     * @param destination destination stop ID string
     * @param startTime temps de départ de la source. Entier en unité secondes
     * @param maximumWalkingTime Temps maximal de marche accepté par l'utilisateur, donné en minutes.
     */
    public DDOP(GraphConstructor graphConstructor, String source, String destination, Integer startTime,
                Integer maximumWalkingTime, Integer[][][] heuristicTable) throws NotStronglyConnectedError {

        this.source = source;
        this.destination = destination;
        this.G = graphConstructor.graph;
        this.startTime = startTime;
        this.stopNumbering = graphConstructor.stopNumbering.getVertexMap();
        this.stopList = graphConstructor.stopNumbering.getIndexList();
        this.stopIDMap = graphConstructor.stopMap;
        this.distances = new Integer[stopNumbering.size()] ;
        this.predecessors = new String[stopNumbering.size()][7] ;
        this.pq = new IndexMinPQ<>(stopNumbering.size());
        this.maximumWalkingTime = (double) maximumWalkingTime /60 ; //unité heures
        this.heuristicTable = heuristicTable ;
        this.currentHeuristicValues = new Integer[stopNumbering.size()] ;
        this.stronglyConnectedMarker = true ;

        // remplissant les tableuax de prédécesseurs et heuristiques de 'rien'.
        Arrays.fill(currentHeuristicValues, 0);
        for (int i = 0; i < stopNumbering.size(); i++){
            for (int j = 0; j < 7; j++) {
                predecessors[i][j] = "0";
            }
        }

        // execution de l'algorithme
        executeSearch();

        // detection de graphe non-fortement connexe.
        if (!stronglyConnectedMarker && !destination.isEmpty()) {
            String errorMessage = "Could not find a path between " +
                    stopNumbering.get(stopIDMap.get(source)) + "and " + stopNumbering.get(stopIDMap.get(destination)) +
                    "maybe the graph isn't strongly-connected at all times." ;
            throw new NotStronglyConnectedError(errorMessage);
        }

        // données 'réponse.' On ne lance cette partie du code que s'il avait une destination en input.
        else if (!destination.isEmpty()) {
            this.travelTimeToDestination = distances[stopNumbering.get(stopIDMap.get(destination))];
            this.itinerary = buildItinerary();
        }
        else {
            this.travelTimeToDestination = null ; // dans ce cas, il n'y avait aucune destination pensée
        }
    }

    /**
     * Cette méthode execute l'algorithme DDOP. Elle initialise les valeurs dans le indexed priority queue (IDP)
     * et retire itérativement le stop prioritaire. (le sommet plus facilement atteignable à partir de la source).
     * Après retirer un sommet, il sauve le temps optimal du trajet vers ce sommet dans le tableau distances,
     * et actualise par moyen de la méthode relaxEdges les valeurs dans le IPQ des sommets directement connectés
     * au sommet.
     */
    private void executeSearch() {
        // rajoutant sommets avec priorité initiale.
        initiateIPQ();
        // execution de la recherche
        while (!pq.isEmpty()) {
            /* pq.delMin renvoie une valeur int qui est associée par la liste stopList à l'objet Stop représenté par
            cette valeur */
            Integer travelTimeWithHeuristic = pq.minKey();
            // graphe non-fortement connexe: il n'existe pas de trajet entre source et destination.
            if (Objects.equals(travelTimeWithHeuristic, infty)){
                stronglyConnectedMarker = false;
                break ;
            }
            Stop stop = stopList.get(pq.delMin());
            // la distance de marche entre le sommet extrait et tous les autres sommets est calculée
            for (Stop other : G.vertexSet()) {
                if (!other.id.equals(stop.id)) {
                    double distance = EarthDistance.Distance(stop, other); // km
                    // km/h * h = km distance en km.
                    if (distance <= walkingSpeed*maximumWalkingTime) {
                        G.addEdge(stop, other, new Connection(distance));
                        }
                    }
                }
            /* la valeur saufgardée dans le IPQ est la distance plus l'heuristique, alors
            cette soustraction nous permet de récupérer le vrai temps de trajet.
             */
            Integer travelTime = travelTimeWithHeuristic - currentHeuristicValues[stopNumbering.get(stop)];
            Integer arrivalTime = travelTime + startTime;
            distances[stopNumbering.get(stop)] = travelTime;

            // dans le cas, on a fini, on a trouvé le plus court chemin à la destination
            if (stop.id.equals(destination)) {
                break;
            }
            // relax edges
            else {
                relaxEdges(stop, arrivalTime);
            }
        }
    }
    /**
     * Cette méthode initialise les valeurs du indexed priority queue (IDP) utilisé dans DDOP.
     * pq est un IDP contenant des entiers associés de manière bijective aux stops
     * par moyen du tableau stopList (dont stopNumbering est la fonction inverse). Les temps initiaux de trajet aux
     * sommets sont tous infinis sauf pour la distance à la source, qui est nulle.
     */
    private void initiateIPQ() {
        /* pq a des valeurs (int, key) où int est l'indice associé à stop dans la liste stopNumbering, et key est une
        clée de priorité (qui 'est' aussi un int qui représent le temps en secondes du plus rapide trajet déjà trouvé
        de la source à ce stop
         */
        for (String stopID : stopIDMap.keySet()) {
            if (stopID.equals(source)) {
                pq.insert(stopNumbering.get(stopIDMap.get(stopID)), 0);
            } else {
                pq.insert(stopNumbering.get(stopIDMap.get(stopID)), infty);
            }
        }
    }

    /**
     * Cette méthode actualise les valeurs dans le indexMinPQ des sommets accessibles d'après le sommet departureStop
     * donné en input. Il choisit le plus petit entre le temps du meilleur trajet déjà trouvé (la valeur actuelle), et
     * le temps trouvé en passant par departureStop au temps timeAtStop.
     * @param departureStop Stop object qui est le sommet qui vient d'être retiré de la file à priorité.
     * @param timeAtStop Entier représentant le temps en secondes du meilleur trajet de la source au sommet
     *                   departurestop. Ceci est le vrai meilleur temps de trajet, comme montré dans le rapport.
     */
    private void relaxEdges(Stop departureStop, Integer timeAtStop) {
        Set<Connection> connections = G.outgoingEdgesOf(departureStop);
        /* pour chacune des connections, on trouve le meilleur arrival time commençant au temps timeAtStop, et en
        fonction de ce meilleur arrival time on actualise la priorité de arrivalStop dans le pq.
        */
        for (Connection connection : connections) {
            Integer bestArrivalIndex ;
            Integer bestDepartureTime ;
            Integer bestArrivalTime ;
            Integer walkedTime = 0 ;
            Stop arrivalStop = G.getEdgeTarget(connection);

            //  pq.contains s'effectue en temps consant. See @indexMinPQ
            if (pq.contains(stopNumbering.get(arrivalStop))){
                if (!(connection.type.equals("Walk"))) {
                    bestArrivalIndex = getBestArrivalIndex(connection, timeAtStop);
                    if (!Objects.equals(bestArrivalIndex, infty)) {
                        bestArrivalTime = connection.arrivalTimes.get(bestArrivalIndex);
                        bestDepartureTime = connection.departureTimes.get(bestArrivalIndex);
                    }
                    // dans ce cas, il n'existe aucun trajet partant à cette heure qui fait partie de cette connection
                    else{
                        bestArrivalTime = infty ;
                        bestDepartureTime = infty;
                    }
                }
                // dans cet autre cas, la connexion est à pied. On actualise le bestArrivalTime 'à la main'
                else {
                    /* walkable distance km, walking speed km/h, donc leur division doit être convertie en
                    secondes par moyen d'une multiplication par 3600.
                     */
                    walkedTime = (int) (3600 * connection.walkableDistance / walkingSpeed); // unité: sécondes.
                    bestArrivalTime = timeAtStop + walkedTime;
                    bestDepartureTime = timeAtStop;
                }
                // edge calculation with heuristic:
                if (bestArrivalTime < infty) {
                    Integer bestTravelTime = bestArrivalTime - startTime;
                    // heuristique pour le sommet d'arrivée
                    Integer heuristicValue = calculateLandmarkHeuristic(arrivalStop, bestArrivalTime);
                    /* actualiser la valeur dans la PQ et predecessors, si et seulement si:
                    - le trajet trouvé n'excède pas le temps maximal de marche, et
                    - Si le coût pour ce nouveau trajet est meilleur, on actualise la valeur et le
                    prédécesseur associé à arrivalStop.
                     */
                    if (pq.keyOf(stopNumbering.get(arrivalStop)) > bestTravelTime + heuristicValue) {
                        Integer previousWalkingTime = Integer.parseInt(predecessors[stopNumbering.get(departureStop)][6]);
                        // conversion de maximumWalkingTime en secondes
                        if (walkedTime + previousWalkingTime <= 3600 * this.maximumWalkingTime) {
                            String companyString;
                            // optimisation des données à mettre dans predecessors en fonction du type de connection.
                            if (connection.companyName == null) {
                                companyString = "";
                            } else {
                                companyString = connection.companyName.toString();
                            }
                            predecessors[stopNumbering.get(arrivalStop)] =
                                    new String[]{departureStop.id, Integer.toString(bestDepartureTime), Integer.toString(bestArrivalTime),
                                            connection.type, companyString, connection.name,
                                            Integer.toString(previousWalkingTime + walkedTime)};
                            //actualiser pq Key pour refléter le meilleur trajet. La clé inclut la valeur heuristique.
                            pq.decreaseKey(stopNumbering.get(arrivalStop), bestTravelTime);
                            // on actualise la dernière heuristique utilisée pour ce sommet.
                            currentHeuristicValues[stopNumbering.get(arrivalStop)] = heuristicValue;
                        }
                    }
                }
            }
        }
    }

    /**
     *
     * @param connection Objet Connection représentant une route.
     * @param departureTimeAtStation Entier représentant le temps and secondes du temps d'arrivée dans le stop de départ
     *                               pour cette connection. C'est-à-dire, le premier temps possible pour prendre cette
     *                               route.
     * @return Entier représentant le temps en secondes du meilleur temps d'arrivée dans le stop destination pour
     * cette connection, pour le temps de départ departureTimeAtStation.
     */
    private Integer getBestArrivalIndex(Connection connection, Integer departureTimeAtStation) {
        /*
        Je suppose que dans connection, on trouve une liste de T, une liste de arrivalTimes, les deux
        triées. Je suppose que les indices de departureTimes et de arrivalTimes correspondent au même trip. On suppose
        de plus que la connection donée représente un trajet en transport publique et pas un trajet à pied.
         */
        List<Integer> departureTimeTable = connection.departureTimes;
        // on vérifie qu'il existe un trajet qui part après le temps departureTimeAtStation.
        if(departureTimeAtStation > departureTimeTable.get(departureTimeTable.size()-1)) {
            return infty ;  // infty représente la non-existence d'une connexion partant en ce temps.
        }
        /* timeTables supposée trié. On execute une recherche dichotomique sur departureTimes, afin de trouver
        le premier moment après departureTimeAtStation disponible pour prendre cette connection.
         */
        int i = 0 ;
        while(departureTimeAtStation > departureTimeTable.get(i)) {
            i++;
            if (i == departureTimeTable.size()) {
                i --;
                break ;
            }
        }
//        int lowerIndex = 0;
//        int upperIndex = departureTimeTable.size()- 1;
//        int curIndex =0; //bidon
//        while (lowerIndex < upperIndex) {
//            curIndex = (int) (upperIndex+lowerIndex)/2;
//            if (departureTimeAtStation <= departureTimeTable.get(curIndex)) {
//                upperIndex = curIndex;
//            }
//            else{
//                lowerIndex = curIndex+1 ;
//            }
//        }
        /* curIndex est l'indexe du premier temps de départ, il est supposé de
        correspondre au meilleur temps d'arrivée.
        */
        return i;
    }

    /**
     * Cette méthode construit un String représentant le trajet optimal, à partir des données du tableau predecessors.
     * @return String représentant le trajet optimal entre source et destination, formaté comme dans l'énoncé.
     */
    private String buildItinerary() {
    
        String ret ;
        String stopID = destination;
        String stopName ;
        List<String> lines = new ArrayList<>();
        String startline = "Here is your itinerary from:  " + stopIDMap.get(source).name + " to: " +
                stopIDMap.get(destination).name + ". The total travel time is: " +
                TimeFunctions.decodeTime(travelTimeToDestination);
        lines.add(startline);

        String line ;
        while (!stopID.equals(source)){
            stopName = stopIDMap.get(stopID).name ;
            String[] predecessorLine = predecessors[stopNumbering.get(stopIDMap.get(stopID))] ;
            String previousStopID = predecessorLine[0];
            String previousStopName = stopIDMap.get(predecessorLine[0]).name;
            String departureTime = TimeFunctions.decodeTime(Integer.parseInt(predecessorLine[1]));
            String arrivalTime = TimeFunctions.decodeTime(Integer.parseInt(predecessorLine[2]));
            String type = predecessorLine[3];
            String companyName = predecessorLine[4];
            String routeName = predecessorLine[5];
            if (Objects.equals(type, "Walk")) {
                line = "Walk from " + previousStopName + " (" + departureTime + ") " +
                        " to " + stopName + " (" + arrivalTime + ")";
            }
            else {
                line = "Take" + " " + companyName + " " + type + " " + routeName + " from " +
                        previousStopName + " (" + departureTime + ") to " + stopName + " (" + arrivalTime + ")";
            }
            lines.add(line);
            stopID = previousStopID;
        }
        Collections.reverse(lines);
        ret = String.join("\n", lines);
        return ret;
    }
    /**
     * Cette méthode calcule, à partir du tableau heuristicTable, la valeur h(stop, time). Ces valeurs modifient la
     * fonction coût qu'on garde dans la IPQ.
     * La méthode calcule l'heuristique h_{L} (stop,time) à landmark L fixé, et garde le maximum comme ça réponse. Le
     * calcul d'heuristique h_{L} suive la formule décrite par l'article de El-Sherbeny.
     * @param stop sommet.
     * @param time temps d'incidence sur le sommet (et donc le bon temps pour calculer l'heuristique)
     * @return h(stop, time)
     */
    private Integer calculateLandmarkHeuristic(Stop stop, Integer time) {
        if (heuristicTable == null){
            // System.out.println("here at heuristic table null");
            return 0;
        }
        else{
            // System.out.println("here at heuristic table not null");
            int numberOfSamples = heuristicTable[0].length;
            int timeJump = ( 86400/numberOfSamples); // TotalTime/numberOfSamples
            int sampleTime = 0 ;
            int maxLandmarkDistance = 0 ;
            int currentLandmarkHeuristicValue ;
            // calcul de l'heuristique à landmark fixé, gardant le max
            for (Integer[][] landmarkTable : heuristicTable) { // on regarde le sous-tableau correspondant à un landmark
                /* le tableau heuristique contient des valeurs pour un échantillonage de times. La boucle suivante
                calcule le temps t^{*} comme décrit dans le rapport.
                 */
                while ((sampleTime + 1) * timeJump + landmarkTable[sampleTime + 1][stopNumbering.get(stop)] <= time) {
                    sampleTime++;
                    // n'existe pas t*, on retourne zéro comme décrit par El-Sherbeny.
                    if (sampleTime >= landmarkTable.length) {
                        return 0;
                    }
                }

                // sur base de t^{*}, on peut finalement calculer l'heuristique.
                currentLandmarkHeuristicValue =
                        max(landmarkTable[sampleTime * timeJump][stopNumbering.get(stopIDMap.get(destination))] -
                                landmarkTable[sampleTime * timeJump][stopNumbering.get(stop)], 0);
                // on prend le maximum des valeurs heuristiques calculés, donc on ne garde que le meilleur.
                if (maxLandmarkDistance < currentLandmarkHeuristicValue) {
                    maxLandmarkDistance = currentLandmarkHeuristicValue;
                }
            }
            return maxLandmarkDistance;
        }
    }
}
