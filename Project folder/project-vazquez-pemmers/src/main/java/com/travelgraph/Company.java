package com.travelgraph;

public enum Company {
    DELIJN,
    SNCB,
    STIB,
    TEC;

    public String toPath() {
        return this.toString() + "/";
    }
}
