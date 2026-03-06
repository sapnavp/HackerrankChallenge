package com.booking.recruitment.hotel.controller;

import com.booking.recruitment.hotel.model.Hotel;
import com.booking.recruitment.hotel.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hotel")
public class HotelController {
  private final HotelService hotelService;

  @Autowired
  public HotelController(HotelService hotelService) {
    this.hotelService = hotelService;
  }

  @GetMapping
  @ResponseStatus(HttpStatus.OK)
  public List<Hotel> getAllHotels() {
    return hotelService.getAllHotels();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Hotel createHotel(@RequestBody Hotel hotel) {
    return hotelService.createNewHotel(hotel);
  }

  @GetMapping("/{id}")
    public ResponseEntity<Hotel> getHotelById(@PathVariable Long id){
      Hotel hotel = hotelService.getHotelById(id);
      return ResponseEntity.ok(hotel);
  }

  @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHotel(@PathVariable Long id){
      hotelService.deleteHotel(id);
      return ResponseEntity.ok().build();
  }
  @GetMapping("/search/{cityId}")
    public ResponseEntity<List<Hotel>> searchHotel(@PathVariable Long cityId, @RequestParam String sortBy){
      List<Hotel> hotels = hotelService.searchHotels(cityId,sortBy);
      return ResponseEntity.ok(hotels);
  }
}
