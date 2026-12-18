package com.example.brickblast.model;

/**
 * MODEL: a player's profile, stored in Firebase Firestore
 * (collection "users", one document per user, document id = Firebase Auth uid).
 * Firestore needs an empty constructor and getters to convert documents to objects.
 */
public class UserProfile {

    private String uid;
    private String nickname;
    private String email;
    private int bestScore;
    private int gamesPlayed;
    private long createdAt;

    public UserProfile() { }   // needed by Firestore

    public UserProfile(String uid, String nickname, String email) {
        this.uid = uid;
        this.nickname = nickname;
        this.email = email;
        this.bestScore = 0;
        this.gamesPlayed = 0;
        this.createdAt = System.currentTimeMillis();
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getBestScore() { return bestScore; }
    public void setBestScore(int bestScore) { this.bestScore = bestScore; }
    public int getGamesPlayed() { return gamesPlayed; }
    public void setGamesPlayed(int gamesPlayed) { this.gamesPlayed = gamesPlayed; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    /** Online avatar picture (loaded with Glide). The same nickname always gives the same robot.
     *  @Exclude = do not save this value in Firestore (it is calculated from the nickname). */
    @com.google.firebase.firestore.Exclude
    public String getAvatarUrl() {
        return avatarUrlFor(nickname);
    }

    public static String avatarUrlFor(String seed) {
        String safe = seed == null ? "player" : android.net.Uri.encode(seed);
        return "https://api.dicebear.com/9.x/bottts/png?size=128&baseColor=8a9a4b,7fa07a,6f938d,b8902f,c9704f&backgroundColor=e3e6cf&seed=" + safe;
    }
}
