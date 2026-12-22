package com.example.restaurantrms.data.repositories;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.FirestoreCollections;
import com.example.restaurantrms.data.models.Feedback;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for customer feedback submission and manager review.
 */
public class FeedbackRepository {

    private final FirebaseFirestore db;

    public FeedbackRepository() {
        this(FirebaseFirestore.getInstance());
    }

    public FeedbackRepository(@NonNull FirebaseFirestore db) {
        this.db = db;
    }

    @NonNull
    public ListenerRegistration observeFeedbacks(@NonNull MutableLiveData<Result<List<Feedback>>> target) {
        target.setValue(Result.loading());
        return db.collection(FirestoreCollections.FEEDBACKS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, error) -> {
                    if (error != null) {
                        target.setValue(Result.error(error.getMessage() != null ? error.getMessage() : "Failed to load feedback"));
                        return;
                    }
                    List<Feedback> list = new ArrayList<>();
                    if (snap != null) {
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            list.add(Feedback.fromDocument(doc));
                        }
                    }
                    target.setValue(Result.success(list));
                });
    }

    @NonNull
    public LiveData<Result<Void>> submitFeedback(@NonNull Feedback feedback) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        db.collection(FirestoreCollections.FEEDBACKS)
                .add(feedback.toFirestoreMap())
                .addOnSuccessListener(ref -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to submit feedback")
                ));
        return liveData;
    }
}
