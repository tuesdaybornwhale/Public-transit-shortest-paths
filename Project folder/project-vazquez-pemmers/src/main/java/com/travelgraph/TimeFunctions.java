package com.travelgraph;

public class TimeFunctions {
    /**
     * Convertit une heure de la forme HH:MM:SS en secondes
     * @param time  temps HH:MM:SS
     * @return      temps en secondes
     */
    public static int encodeTime(String time){
        String[] times = time.split(":");
        int hours = Integer.parseInt(times[0]);
        int minutes = Integer.parseInt(times[1]);
        int seconds = Integer.parseInt(times[2]);
        return hours * 3600 + minutes * 60 + seconds;
    }

    /**
     * Convertit un temps donné en secondes en String de la forme HH:MM:SS
     * @param time  temps en secondes
     * @return      temps HH:MM:SS
     */
    public static String decodeTime(int time){
        int hour = time / 3600;
        int minute = (time % 3600) / 60;
        int second = (time % 3600) % 60;
        String hourString ;
        String minuteString ;
        String secondString;

        int hourDigits = String.valueOf(hour).length();
        int minuteDigits = String.valueOf(minute).length();
        int secondDigits = String.valueOf(second).length();

        if (hourDigits == 1){
            hourString = "0" + hour;
        } else {
            hourString = Integer.toString(hour);
        }
        
        if (minuteDigits == 1){
            minuteString = "0" + minute;
        } else {
            minuteString = Integer.toString(minute);
        }

        if (secondDigits == 1){
            secondString = "0" + second;
        } else {
            secondString = Integer.toString(second);
        }

        return hourString + ":" + minuteString + ":" + secondString;
    }
}
