package com.app.rideShare.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class RatingRequest {

    @Min(value = 1, message = "Rating value must be at least 1.0")
    @Max(value = 5, message = "Rating value cannot exceed 5.0")
    private double ratingValue;

    public double getRatingValue() {
        return ratingValue;
    }

    public void setRatingValue(double ratingValue) {
        this.ratingValue = ratingValue;
    }
}
