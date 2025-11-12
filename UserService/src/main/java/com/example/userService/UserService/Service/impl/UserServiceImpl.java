package com.example.userService.UserService.Service.impl;

import com.example.userService.UserService.Exceptions.RatingServiceUnavailableException;
import com.example.userService.UserService.Exceptions.ResouceNotFoundException;
import com.example.userService.UserService.Service.UserService;
import com.example.userService.UserService.entities.Hotel;
import com.example.userService.UserService.entities.Rating;
import com.example.userService.UserService.entities.User;
import com.example.userService.UserService.externalService.HotelService;
import com.example.userService.UserService.repositeries.UserRepositories;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

//@Service
//public class UserServiceImpl implements UserService {
//
//    @Autowired
//    private UserRepositories userRepositories;
//
//    @Autowired
//    private RestTemplate restTemplate;
//
//    @Autowired
//    private HotelService hotelService;
//
//    private Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
//
//    @Override
//    public User saveUser(User user) {
//        String randomUUID = UUID.randomUUID().toString();
//        user.setUserId(randomUUID);
//        return userRepositories.save(user);
//    }
//
//    @Override
//    public List<User> getAllUser() {
//        return userRepositories.findAll();
//    }
//
//    @Override
//    public User getUser(String userId) {
//        User user = userRepositories.findById(userId)
//                .orElseThrow(() -> new ResouceNotFoundException("User with ID " + userId + " not found!"));
//
//        // Call Rating Service with ParameterizedTypeReference
//        ResponseEntity<List<Rating>> response = restTemplate.exchange(
//                "http://RATING-SERVICE/ratings/user/" + user.getUserId(),
//                HttpMethod.GET,
//                null,
//                new ParameterizedTypeReference<List<Rating>>() {}
//        );
//        List<Rating> ratingsList = response.getBody();
//
//        logger.info("Ratings received: {}", ratingsList);
//
//        // Enrich with hotel info
//        ratingsList = ratingsList.stream().map(rating -> {
//            logger.info("Calling HotelService with ID: {}", rating.getHotelId());
//
//            //ResponseEntity<Hotel> hotelResponse = restTemplate.getForEntity("http://HOTEL-SERVICE/hotels/" + rating.getHotelId(), Hotel.class);
//            // rating.setHotel(hotelResponse.getBody());
//
//            //by feign client
//            Hotel hotel=hotelService.getHotel(rating.getHotelId());
//            rating.setHotel(hotel);
//
//            return rating;
//        }).collect(Collectors.toList());
//
//        user.setRatings(ratingsList);
//        return user;
//    }
//
//}

@Service
public class UserServiceImpl implements UserService {

    private static final String RATING_HOTEL_BREAKER = "ratingHotelBreaker";

    @Autowired
    private UserRepositories userRepositories;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private HotelService hotelService;

    @Autowired
    @Qualifier("directRestTemplate") // Use non-load-balanced template for fallback
    private RestTemplate directRestTemplate;

    private Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Override
    public User saveUser(User user) {
        String randomUUID = UUID.randomUUID().toString();
        user.setUserId(randomUUID);
        return userRepositories.save(user);
    }

    @Override
    public List<User> getAllUser() {
        return userRepositories.findAll();
    }

    int retryCount=1;

    @Override
    @CircuitBreaker(name = RATING_HOTEL_BREAKER, fallbackMethod = "ratingHotelFallback")
    @Retry(name = "ratingHotelService", fallbackMethod ="ratingHotelFallback" )
    @RateLimiter(name = "userRateLimiter",fallbackMethod ="ratingHotelFallback" )
    public User getUser(String userId) {
        logger.info("Retry Count{}: ",retryCount);
        retryCount++;
        User user = userRepositories.findById(userId)
                .orElseThrow(() -> new ResouceNotFoundException("User with ID " + userId + " not found!"));

        logger.info("Attempting to call rating service for user: {}", userId);

        try {
            ResponseEntity<List<Rating>> response = restTemplate.exchange(
                    "http://RATING-SERVICE/ratings/user/" + user.getUserId(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );

            List<Rating> ratings = response.getBody() != null ? response.getBody() : Collections.emptyList();
            user.setRatings(enrichRatings(ratings));
        } catch (Exception e) {
            logger.error("Error calling rating service", e);
            throw new RatingServiceUnavailableException("Rating service is unavailable");
        }

        return user;
    }

    private List<Rating> enrichRatings(List<Rating> ratings) {
        if (ratings == null) return Collections.emptyList();

        return ratings.stream().map(rating -> {
            try {
                Hotel hotel = hotelService.getHotel(rating.getHotelId());
                rating.setHotel(hotel);
            } catch (Exception e) {
                logger.warn("Failed to get hotel info", e);
                rating.setHotel(getFallbackHotel(rating.getHotelId()));
            }
            return rating;
        }).collect(Collectors.toList());
    }

    private Hotel getFallbackHotel(String hotelId) {
        return Hotel.builder()
                .hotelId(hotelId)
                .name("Service Unavailable")
                .location("N/A")
                .about("Could not retrieve hotel details")
                .build();
    }

    // Enhanced fallback method

    public User ratingHotelFallback(String userId, Throwable ex) {
        //logger.warn("FALLBACK EXECUTED for user {} - Reason: {}", userId, ex.getMessage());

        User user = userRepositories.findById(userId).orElse(new User());
        user.setRatings(getFallbackRatings(userId));
        return user;
    }

    private List<Rating> getFallbackRatings(String userId) {
        return List.of(
                Rating.builder()
                        .ratingId("fallback-rating-1")
                        .userId(userId)
                        .rating(5)
                        .feedback("Rating service unavailable - showing sample data")
                        .hotel(getFallbackHotel("fallback-hotel-1"))
                        .build()
        );
    }
}

