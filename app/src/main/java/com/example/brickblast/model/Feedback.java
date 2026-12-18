package com.example.brickblast.model;

import java.util.HashMap;
import java.util.Map;

/**
 * MODEL: feedback a player sends from the Feedback screen.
 * Saved in Firebase REALTIME DATABASE under "feedback/".
 */
public class Feedback {

    private final String uid;
    private final String email;
    private final int rating;
    private final String message;
    private final long timestamp;

    public Feedback(String uid, String email, int rating, String message) {
        this.uid = uid;
        this.email = email;
        this.rating = rating;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    /** Realtime Database stores data as key/value pairs, so we use a HashMap. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", uid);
        map.put("email", email);
        map.put("rating", rating);
        map.put("message", message);
        map.put("timestamp", timestamp);
        return map;
    }
}
