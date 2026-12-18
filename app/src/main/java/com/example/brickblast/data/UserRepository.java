package com.example.brickblast.data;

import com.example.brickblast.model.UserProfile;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.HashMap;
import java.util.Map;

/**
 * All Firebase FIRESTORE work for user profiles (Labs 10-12).
 * Collection "users"  ->  document <uid>  ->  {nickname, email, bestScore, gamesPlayed, createdAt}
 *
 * CRUD on Firestore:
 *   Create  createProfile()      (after Sign Up)
 *   Read    userDoc() + listener (Profile screen), leaderboardQuery() (Leaderboard)
 *   Update  updateNickname(), submitScore()
 *   Delete  deleteProfile()      (Delete account, after an AlertDialog)
 */
public class UserRepository {

    public static final String USERS = "users";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    public FirebaseUser currentUser() {
        return auth.getCurrentUser();
    }

    public DocumentReference userDoc(String uid) {
        return db.collection(USERS).document(uid);
    }

    public Task<Void> createProfile(UserProfile profile) {
        return userDoc(profile.getUid()).set(profile);
    }

    public Task<Void> updateNickname(String uid, String nickname) {
        return userDoc(uid).update("nickname", nickname);
    }

    /**
     * After a game: count the game, and raise bestScore if this score is higher.
     * A transaction reads and writes in one safe step.
     */
    public Task<Void> submitScore(String uid, String nickname, String email, int score) {
        DocumentReference ref = userDoc(uid);
        return db.runTransaction(transaction -> {
            com.google.firebase.firestore.DocumentSnapshot snapshot = transaction.get(ref);
            if (!snapshot.exists()) {
                // No profile yet (e.g. it failed at sign up): create it now
                UserProfile profile = new UserProfile(uid, nickname, email);
                profile.setBestScore(score);
                profile.setGamesPlayed(1);
                transaction.set(ref, profile);
                return null;
            }
            Long best = snapshot.getLong("bestScore");
            Map<String, Object> changes = new HashMap<>();
            changes.put("gamesPlayed", FieldValue.increment(1));
            if (best == null || score > best) {
                changes.put("bestScore", score);
            }
            transaction.update(ref, changes);
            return null;
        });
    }

    public Task<Void> deleteProfile(String uid) {
        return userDoc(uid).delete();
    }

    /** Lab 12 query: top 20 players sorted by best score (highest first). */
    public Query leaderboardQuery() {
        return db.collection(USERS)
                .orderBy("bestScore", Query.Direction.DESCENDING)
                .limit(20);
    }
}
