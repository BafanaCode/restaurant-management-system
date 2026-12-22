package com.example.restaurantrms.data.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.restaurantrms.core.constants.UserRole;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.Objects;

/**
 * Represents an authenticated user profile stored in the "users" collection.
 */
public class UserProfile {
    private String uid;
    private String fullName;
    private String email;
    private String role;
    private long createdAt;

    public UserProfile() {}

    public UserProfile(String uid, String fullName, String email, String role, long createdAt) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
    }

    @NonNull
    public static UserProfile fromDocument(@NonNull DocumentSnapshot doc) {
        String name = doc.getString("fullName");
        if (name == null) {
            name = doc.getString("name");
        }
        String email = doc.getString("email");
        String role = doc.getString("role");
        Long createdAt = doc.getLong("created_at");
        if (createdAt == null) {
            createdAt = doc.getLong("createdAt");
        }
        return new UserProfile(
                doc.getId(),
                name != null ? name : "",
                email != null ? email : "",
                role != null ? role : UserRole.CUSTOMER.getKey(),
                createdAt != null ? createdAt : 0L
        );
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getFullName() { return fullName != null ? fullName : ""; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email != null ? email : ""; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role != null ? role : UserRole.CUSTOMER.getKey(); }
    public void setRole(String role) { this.role = role; }

    @NonNull
    public UserRole getUserRole() {
        return UserRole.fromString(role);
    }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof UserProfile)) return false;
        UserProfile that = (UserProfile) o;
        return createdAt == that.createdAt
                && Objects.equals(uid, that.uid)
                && Objects.equals(fullName, that.fullName)
                && Objects.equals(email, that.email)
                && Objects.equals(role, that.role);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid, fullName, email, role, createdAt);
    }
}
