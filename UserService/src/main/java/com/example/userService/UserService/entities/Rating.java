package com.example.userService.UserService.entities;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class Rating {
    @JsonProperty("ratingId")
    private String ratingId;

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("hotelId")
    private String hotelId;

    @JsonProperty("rating")
    private int rating;
    private String feedback;
    private Hotel hotel;
}
