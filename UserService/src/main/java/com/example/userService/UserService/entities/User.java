package com.example.userService.UserService.entities;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "micro_service")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {
    @Id
    @Column(name = "ID")
    private String userId;

    @Column(name = "Name",length = 20)
    private String name;
    @Column(name = "Email")
    private String email;
    @Column(name = "ABOUT")
    private String about;

    //if we don't want to include it in database
    @Transient
    private List<Rating> ratings=new ArrayList<>();
}
