package org.example.fourinlineserver.model;

public class Player {

    public final String id;
    public final char token;

    public Player(String id, char token) {
        if (id == null || id.isEmpty()) throw new IllegalArgumentException("Player id is needed!");
        if (token != 'R' && token != 'Y' ) throw new IllegalArgumentException("Player token should be R or Y!");
        this.id = id;
        this.token = token;
    }
}