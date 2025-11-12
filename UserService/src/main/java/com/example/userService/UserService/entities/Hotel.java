package com.example.userService.UserService.entities;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class Hotel {
    @JsonProperty("hotelId")
    private String hotelId;
    private String name;
    private String location;
    private  String about;

}
