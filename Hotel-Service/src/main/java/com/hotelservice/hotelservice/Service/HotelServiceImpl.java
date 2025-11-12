package com.hotelservice.hotelservice.Service;

import com.hotelservice.hotelservice.Exceptions.ResourceNotFoundException;
import com.hotelservice.hotelservice.Interface.HotelRepository;
import com.hotelservice.hotelservice.entities.Hotel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class HotelServiceImpl implements HotelService {

    @Autowired
    private HotelRepository hotelRepository;

    @Override
    public Hotel create(Hotel hotel) {
        String hotelID=UUID.randomUUID().toString();
        hotel.setHotelId(hotelID);
        return hotelRepository.save(hotel);
    }

    @Override
    public List<Hotel> getAll() {
        return hotelRepository.findAll();
    }

    @Override
    public Hotel get(String hotelId) {
        return hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with given id not found"));
    }
}
