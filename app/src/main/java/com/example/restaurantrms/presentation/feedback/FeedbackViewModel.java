package com.example.restaurantrms.presentation.feedback;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.data.models.Feedback;
import com.example.restaurantrms.data.repositories.FeedbackRepository;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

/**
 * ViewModel for customer feedback submission and manager review.
 */
public class FeedbackViewModel extends ViewModel {

    private final FeedbackRepository repository;
    private final MutableLiveData<Result<List<Feedback>>> feedbacks = new MutableLiveData<>();
    private ListenerRegistration registration;

    public FeedbackViewModel() {
        this(new FeedbackRepository());
    }

    public FeedbackViewModel(@NonNull FeedbackRepository repository) {
        this.repository = repository;
    }

    public void startObserving() {
        if (registration != null) return;
        registration = repository.observeFeedbacks(feedbacks);
    }

    @NonNull
    public LiveData<Result<List<Feedback>>> getFeedbacks() {
        return feedbacks;
    }

    @NonNull
    public LiveData<Result<Void>> submitFeedback(@NonNull Feedback feedback) {
        return repository.submitFeedback(feedback);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (registration != null) registration.remove();
    }
}
