package com.travelgraph;

import java.util.Scanner;

/*
    Ce code me renvoie des erreurs du type 
        java.io.FileNotFoundException: src/main/resources/GTFS/DELIJN/stops.csv (No such file or directory)
    et ce même en modifiant le chemin en "/GTFS/DELIJN/stops.csv", ce qui est censé fonctionner…
*/

public class Main {
    public static void main(String[] args) {
        GraphConstructor graph = new GraphConstructor();
        
        try (Scanner scn = new Scanner(System.in)) {
            boolean done = false;
            
            while (!done) {
                System.out.print("Your location (stop_id): ");
                String source = scn.nextLine();
                
                System.out.print("Your destination (stop_id): ");
                String destination = scn.nextLine();
                
                System.out.print("Start time (HH:MM:SS): ");
                int startTime = TimeFunctions.encodeTime(scn.nextLine());
                
                System.out.print("Maximum walking time in minutes (by default, 30 minutes): ");
                String line = scn.nextLine();
                int maximumWalkingTime;

                if (line.isEmpty()) {
                    maximumWalkingTime = 30;
                } else {
                    maximumWalkingTime = Integer.parseInt(line);
                }

                System.out.println("--- Computing shortest path ---");
                
                try {
                    DDOP ddop = new DDOP(graph, source, destination, startTime, maximumWalkingTime, null);
                    System.out.println(ddop.itinerary);
                    System.out.println();
                    
                    boolean correctInput = false;
                    
                    while (!correctInput) {
                        System.out.println("Do you want to continue with another itinary? (y/n):");
                        String isDone = scn.nextLine();
                        
                        switch (isDone) {
                            case "n" -> {
                                correctInput = true;
                                done = true;
                            }
                            case "y" -> correctInput = true;
                            default -> {
                            }
                        }
                    }
                } catch (NotStronglyConnectedError e) {
                    System.err.println(e.getMessage());
                }
            }
        } catch (Error e) {
            System.err.println(e.getMessage());
        }
    }
}