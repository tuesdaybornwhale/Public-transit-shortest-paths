package com.travelgraph;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class landmarkHeuristicGenerator {
    public Integer numberOfLandmarks;
    public Integer numberOfTimePartitions;
    public final HashMap<Stop, Integer> landmarkNumbering;
    private final List<Stop> landmarkList;
    public Integer[][][] heuristicTable ; // #Landmarks X #timePartitions X #stopNumber
    private final Integer[] times;
    private final Integer timeJump ;
    // références qui viennent de l'objet graphConstructor
    private final GraphConstructor graphConstructor;
    private final Map<Stop, Integer> stopNumbering; // bijection Stop -> number. numérotation des stops.
    private final List<Stop> stopList; // inverse de stopNumbering
    // stopIDMap est une bijection String stopID -> Stop stop, où stop es le sommet dans G qui représente la station à ID stopID

    private final Integer maximumWalkingTime ;

    public landmarkHeuristicGenerator(GraphConstructor graphConstructor,
                                      Integer numberOfLandmarks, Integer numberOfTimePartitions,
                                      Integer maximumWalkingTime) throws NotStronglyConnectedError {

        // données de graphConstructor
        this.graphConstructor = graphConstructor ;
        this.stopNumbering = graphConstructor.stopNumbering.getVertexMap();
        this.stopList = graphConstructor.stopNumbering.getIndexList();

        //
        this.numberOfLandmarks = numberOfLandmarks;
        this.numberOfTimePartitions = numberOfTimePartitions;
        this.landmarkNumbering = new HashMap<>();
        this.landmarkList = new ArrayList<>();
        this.heuristicTable = new Integer[numberOfLandmarks][numberOfTimePartitions][stopList.size()];
        this.maximumWalkingTime = 60 * maximumWalkingTime; // en secondes
        // times t_0, t_1, ..., t_(numberofTimePartitions-1)
        this.times = new Integer[numberOfTimePartitions];
        for (int i = 0; i < numberOfTimePartitions; i++) {
            times[i] = i;
        }
        this.timeJump = (int) Math.floor((double) 86400 /numberOfTimePartitions) ;
        greedyLandmarkAlgorithm();
    }

    private void greedyLandmarkAlgorithm() throws NotStronglyConnectedError {
        while (landmarkList.size() < numberOfLandmarks) {
            addLandmark();
        }
    }
    /**
     *
     * Cette méthode utilise la liste de Landmarks déjà rajoutés, pour trouver le stop qui en moyen est le plus
     * loin à cette liste, pour lui rajouter comme le nouveau landmark.
     */
    private void addLandmark() throws NotStronglyConnectedError {
        if (landmarkList.isEmpty()) {
            Stop startStop = stopList.get((stopList.size() - 1) / 2); // middle index 'random'
            landmarkList.add(startStop);
        }
        else{
            landmarkList.add(getfurthestStop());
        }
        // quand landmark est rajoutée, on calcule les valeurs dans le tableau
        landmarkNumbering.put(landmarkList.get(landmarkList.size() - 1), landmarkList.size() - 1);
        Stop landmark = landmarkList.get(landmarkList.size() - 1);
        for (Integer time: times) {
            //DDAP Dynamic Dijkstra All Pairs distances contient tableau de temps de trajet de la source.
            // à créer!
            heuristicTable[landmarkList.size() - 1][time] =
                    new DDOP(graphConstructor, landmark.id, "", time*timeJump, maximumWalkingTime, null).distances;
        }
    }

    private Stop getfurthestStop() {
        int createdLandmarks = landmarkList.size();
        Stop maxStop = null;
        int maxDistance = 0;
        Integer currentStopDistance;
        for (Stop stop : stopList) {
            currentStopDistance = 0;
            for (int i = 0; i < createdLandmarks; i++) {
                for (Integer time : times) {
                    currentStopDistance += heuristicTable[i][time][stopNumbering.get(stop)];
                }
            }
            if (currentStopDistance > maxDistance) {
                maxDistance = currentStopDistance;
                maxStop = stop;
            }
        }
        return maxStop ;
    }


}
