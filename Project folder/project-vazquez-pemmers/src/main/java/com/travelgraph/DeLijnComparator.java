package com.travelgraph;

import java.util.Comparator;


/*
Classe qui définit un ordre totale pour les lignes de stopTimes.csv (déjà chargées dans un objet
List<String[]> dont le nombre du trip commence par "DELIJN-".

Les objets String[] à comparer sont des tableaux à quatre éléments qui correspondent aux colonnes
de stopTimes.csv. Le comparateur trie par les valeurs numériques des trip_id's. Pour les lignes
qui font partie du même trip, le comparateur les trie par stop-sequence, ainsi produisant une
liste de stopTimes dont les stopsTimes d'un trip sont tous rassemblés en ordre. non-testé.
 */
public class DeLijnComparator implements Comparator<String[]> {
    @Override
    public int compare(String[] arr_1, String[] arr_2) {
        // prefix = "DELIJN-"
        String suffix_1 = arr_1[0].substring(7); // "XXXXX" valeur numérique du trip_id
        String suffix_2 = arr_2[0].substring(7); // "XXXXX" valeur numérique du trip_id
        // System.out.println(prefix_1 + suffix_1 +',' + prefix_2 + suffix_2);
        int truncated_to_number_one = Integer.parseInt(suffix_1);
        int truncated_to_number_two = Integer.parseInt(suffix_2);
        if (truncated_to_number_one > truncated_to_number_two) {
            return 1;
        } else if (truncated_to_number_one < truncated_to_number_two) {
            return -1;
        }
        else {
            // trie par stop-sequence.
            return Integer.parseInt(arr_1[3]) - Integer.parseInt(arr_2[3]);
        }
    }
}
