package com.example.restaurantrms.data.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Customer feedback entity stored in "feedbacks".
 */
public class Feedback {
    private String feedbackId;
    private String userId;
    private String customerName;
    private String feedback;
    private float rating;
    private long timestamp;

    public Feedback() {}

    public Feedback(String feedbackId, String userId, String customerName, String feedback, float rating, long timestamp) {
        this.feedbackId = feedbackId;
        this.userId = userId;
        this.customerName = customerName;
        this.feedback = feedback;
        this.rating = rating;
        this.timestamp = timestamp;
    }

    @NonNull
    public static Feedback fromDocument(@NonNull DocumentSnapshot doc) {
        String userId = doc.getString("user_id");
        String customerName = doc.getString("customer_name");
        String text = doc.getString("feedback");
        Double rating = doc.getDouble("rating");
        Long timestamp = doc.getLong("timestamp");
        return new Feedback(
                doc.getId(),
                userId,
                customerName != null ? customerName : "Guest",
                text != null ? text : "",
                rating != null ? rating.floatValue() : 0f,
                timestamp != null ? timestamp : 0L
        );
    }

    @NonNull
    public Map<String, Object> toFirestoreMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("user_id", userId);
        map.put("customer_name", getCustomerName());
        map.put("feedback", getFeedback());
        map.put("rating", rating);
        map.put("timestamp", timestamp > 0 ? timestamp : System.currentTimeMillis());
        return map;
    }

    public String getFeedbackId() { return feedbackId; }
    public String getUserId() { return userId; }
    public String getCustomerName() { return customerName != null ? customerName : "Guest"; }
    public String getFeedback() { return feedback != null ? feedback : ""; }
    public float getRating() { return rating; }
    public long getTimestamp() { return timestamp; }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof Feedback)) return false;
        Feedback that = (Feedback) o;
        return Float.compare(that.rating, rating) == 0
                && timestamp == that.timestamp
                && Objects.equals(feedbackId, that.feedbackId)
                && Objects.equals(feedback, that.feedback);
    }

    @Override
    public int hashCode() {
        return Objects.hash(feedbackId, feedback, rating, timestamp);
    }
}
