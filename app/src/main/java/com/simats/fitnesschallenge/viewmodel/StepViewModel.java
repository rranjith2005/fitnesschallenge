package com.simats.fitnesschallenge.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class StepViewModel extends ViewModel {
    private static StepViewModel instance;
    private final MutableLiveData<Integer> stepCount = new MutableLiveData<>();
    private final MutableLiveData<Float> caloriesBurned = new MutableLiveData<>();
    // ADDED: New LiveData for distance
    private final MutableLiveData<Float> distanceKm = new MutableLiveData<>();

    public static synchronized StepViewModel getInstance() {
        if (instance == null) {
            instance = new StepViewModel();
        }
        return instance;
    }

    // UPDATED: Method signature now accepts distance
    public void postStepUpdate(int steps, float calories, float distance) {
        stepCount.postValue(steps);
        caloriesBurned.postValue(calories);
        distanceKm.postValue(distance); // ADDED
    }

    public LiveData<Integer> getStepCount() {
        return stepCount;
    }
    public LiveData<Float> getCaloriesBurned() {
        return caloriesBurned;
    }
    // ADDED: New getter for distance
    public LiveData<Float> getDistanceKm() {
        return distanceKm;
    }
}