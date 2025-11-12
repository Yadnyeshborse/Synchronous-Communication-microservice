package com.ratingservice.service;

import com.ratingservice.entities.Rating;

import java.util.List;

public interface RatingServiceInter {

    Rating create(Rating rating);

    List<Rating> getRatings();

    List<Rating> getRatingsByUserId(String userId);

    List<Rating> getRatingByHotelId(String hotelId);
}
