package com.hotelservice.hotelservice.Service;

import com.hotelservice.hotelservice.entities.Hotel;

import java.util.List;

public interface HotelService {
    Hotel create(Hotel hotel);
    List<Hotel> getAll();
    Hotel get(String id);

}
