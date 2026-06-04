package com.simats.fitnesschallenge.manager;

import com.simats.fitnesschallenge.model.UserChallenge;
import java.util.ArrayList;
import java.util.List;

public class UserChallengeManager {
    private static UserChallengeManager instance;
    private final List<UserChallenge> userChallenges = new ArrayList<>();

    private UserChallengeManager() {}

    public static synchronized UserChallengeManager getInstance() {
        if (instance == null) {
            instance = new UserChallengeManager();
        }
        return instance;
    }

    public void addUserChallenge(UserChallenge challenge) {
        userChallenges.add(0, challenge); // Add to the top of the list
    }

    public List<UserChallenge> getUserChallenges() {
        return userChallenges;
    }
}