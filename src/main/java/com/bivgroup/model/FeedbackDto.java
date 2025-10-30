package com.bivgroup.model;

public class FeedbackDto {
    private String userEmail;
    private String message;
    private String category;
    private Integer rating;
    private Boolean urgent;

    public FeedbackDto() {
    }

    public FeedbackDto(String userEmail, String message, String category, Integer rating, Boolean urgent) {
        this.userEmail = userEmail;
        this.message = message;
        this.category = category;
        this.rating = rating;
        this.urgent = urgent;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public Boolean getUrgent() {
        return urgent;
    }

    public void setUrgent(Boolean urgent) {
        this.urgent = urgent;
    }
}
