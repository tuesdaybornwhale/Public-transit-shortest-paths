package com.travelgraph;

import java.io.FileReader;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.opencsv.CSVReader;

/**
 * Classe qui prend les CSV en données et produit une structure de graphe dynamique.
 */

public class Loader {
    private static final String GTFS_PATH = "src/main/resources/GTFS/";
    private static final String STOPS_FILE = "stops.csv";
    private static final String TRIPS_FILE = "trips.csv";
    private static final String STOP_TIMES_FILE = "stop_times.csv";
    private static final String ROUTES_FILE = "routes.csv";

    private static List<String[]> readCSV(String file) {
        /*
            Lit et analyse tous les fichiers file dans les différents dossiers de GTFS_PATH
        */
        List<String[]> data = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(file))) {
            reader.skip(1); // on passe la première ligne, comme elle ne contient pas de données
            data.addAll(reader.readAll());

            if (file.equals(GTFS_PATH + "DELIJN/" + STOP_TIMES_FILE)) {
                /*
                    La partie de data qui correspond à DeLijn pour le fichier stop_times.csv n'est pas triée
                    dans les fichiers, c'est pourquoi nous le faisons nous-mêmes.
                */
                data.sort(new DeLijnComparator());
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
        
        return data;
    }

    public static List<Stop> parseStops() {
        /*
            Construit une liste d'arrêts à partir du fichier directory/stops.csv
        */
        List<Stop> res = new ArrayList<>();
        List<String[]> data;

        for (Company company : Company.values()) {
            data = readCSV(GTFS_PATH + company.toPath() + STOPS_FILE);

            for (String[] datum : data) {
                Stop stop = new Stop(datum[0], datum[1], Float.parseFloat(datum[2]), Float.parseFloat(datum[3]));
                res.add(stop);
            }
        }

        return res;
    }

    public static List<String[]> parseRoutes() {
        List<String[]> res = new ArrayList<>();

        for (Company company : Company.values()) {
            res.addAll(readCSV(GTFS_PATH + company.toPath() + ROUTES_FILE));
        }

        return res;
    }

    public static HashMap<String, String> parseTrips() {
        /* 
            Lit le fichier directory/trips.csv et renvoie un dictionnaire [trip_id: route_id]
        */
        HashMap<String, String> res = new HashMap<>();
        List<String[]> data;

        for (Company company : Company.values()) {
            data = readCSV(GTFS_PATH + company.toPath() + TRIPS_FILE);
            
            for (String[] datum : data) {
                res.put(datum[0], datum[1]);
            }
        }

        return res;
    }

    /**
     * Lit les données du fichier GTFS_PATH/company/stop_times.csv et le convertit en liste. Ces sont supposées être triées,
     * au sens où tous les trajets sont groupés par leur identifiant et classés par ordre croissant de leur stop_sequence.
     * Les données des fichiers sont déjà dans ce format, sauf celles de DeLijn. C'est pour ça que les données de Delijn
     * sont triées, pour être dans le bon format pour l'exécution de
     * 
     * @param company compagnie de transport en commun
     * @return fichier GTFS_PATH/company/stop_times.csv sous forme de liste
     * @throws InvalidParameterException si company n'est pas "DELIJN/", "SNCB/", "STIB/" ou "TEC/"
     */
    public static List<String[]> parseStopTimes(Company company) {
        // traitement spécial: il faut garder les indices de début et de fin de la portion DeLijn
        return readCSV(GTFS_PATH + company.toPath() + STOP_TIMES_FILE);
    }
}