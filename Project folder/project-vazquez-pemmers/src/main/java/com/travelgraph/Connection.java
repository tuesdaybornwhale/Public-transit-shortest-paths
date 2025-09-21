package com.travelgraph;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.jgrapht.graph.DefaultEdge;

/**
  Connection représente un trajet entre deux arrêts.
  Si le trajet est effectué à pieds, les variables suivantes sont à {@code null}, sauf walkableDistance.
  Sinon, les variables contiennent les informations du transport emprunté, et walkableDistance est à 0, car le trajet
  n'est pas effectué à pieds.         
 */
public class Connection extends DefaultEdge {
    public final String id;
    public final String name;
    public final String longName;
    public final Company companyName;
    public final String type;

    // le temps dans les listes ci-dessous en donné en secondes, entre 0 (00:00:00) et 86399 (23:59:59)
    public final List<Integer> departureTimes; // liste triée des temps de départ de la connection
    public final List<Integer> arrivalTimes;   // liste triée des temps d'arrivée de la connection
    
    public final double walkableDistance; // distance entre les deux arrêts quand le trajet est fait à pieds

    /**
     * Connection entre deux arrêts effectuées par un transport
     * @param id            identifiant de la route (route_id)
     * @param name          numéro du transport (e.g. métro 5)
     * @param longName      nom du transport de la forme "arrêt 1 - arrêt 2"
     * @param companyName   nom de la compagnie de transport
     * @param type          type de transport
     */
    public Connection(String id, String name, String longName, Company companyName, String type) {
        this.id = id;
        this.name = name;
        this.longName = longName;
        this.companyName = companyName;
        this.type = type;
        
        this.departureTimes = new ArrayList<>();
        this.arrivalTimes = new ArrayList<>();
        this.walkableDistance = 0;
    }

    /**
     * Connection entre deux arrêts faite à pieds
     * @param walkableDistance distance entre les deux arrêts à pieds
     */
    public Connection(double walkableDistance) {
        this.id = "";
        this.name = "";
        this.longName = "";
        this.departureTimes = null ;
        this.arrivalTimes = null;
        this.companyName = null;
        this.type = "Walk";
        this.walkableDistance = walkableDistance;
    }

    /**
     * Ajoute l'heure de départ HH:MM:SS en secondes à {@code departureTimes}
     * @param time temps de départ
     */
    public void addDepartureTime(String time) {
        departureTimes.add(TimeFunctions.encodeTime(time));
    }

    /**
     * Ajoute l'heure d'arrivée HH:MM:SS en secondes à {@code arrivalTimes}
     * @param time temps d'arivée
     */
    public void addArrivalTime(String time) {
        arrivalTimes.add(TimeFunctions.encodeTime(time));
    }

    /**
     * Trie les listes {@code departureTimes} et {@code arrivalTimes}
     */
    public void sortTimes(){
        Collections.sort(departureTimes);
        Collections.sort(arrivalTimes);
    }
}