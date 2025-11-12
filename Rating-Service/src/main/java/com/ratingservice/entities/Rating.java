    package com.ratingservice.entities;

    import com.fasterxml.jackson.annotation.JsonProperty;
    import lombok.*;
    import org.springframework.data.annotation.Id;
    import org.springframework.data.mongodb.core.mapping.Document;

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    @Builder
    @Document("Rating_tables")
    public class Rating {
        @Id
        @JsonProperty("ratingId")
        private String ratingId;

        @JsonProperty("userId")
        private String userId;

        @JsonProperty("hotelId")
        private String hotelId;

        @JsonProperty("rating")
        private int rating;

        private  String feedback;
    }
