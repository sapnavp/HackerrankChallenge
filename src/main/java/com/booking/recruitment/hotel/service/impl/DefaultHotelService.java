package com.booking.recruitment.hotel.service.impl;

import com.booking.recruitment.hotel.exception.BadRequestException;
import com.booking.recruitment.hotel.model.Hotel;
import com.booking.recruitment.hotel.repository.HotelRepository;
import com.booking.recruitment.hotel.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
class DefaultHotelService implements HotelService {
  private final HotelRepository hotelRepository;

  @Autowired
  DefaultHotelService(HotelRepository hotelRepository) {
    this.hotelRepository = hotelRepository;
  }

  @Override
  public List<Hotel> getAllHotels() {
    return hotelRepository.findAll();
  }

  @Override
  public List<Hotel> getHotelsByCity(Long cityId) {
    return hotelRepository.findAll().stream()
        .filter((hotel) -> cityId.equals(hotel.getCity().getId()))
        .collect(Collectors.toList());
  }

  @Override
  public Hotel createNewHotel(Hotel hotel) {
    if (hotel.getId() != null) {
      throw new BadRequestException("The ID must not be provided when creating a new Hotel");
    }

    return hotelRepository.save(hotel);
  }

    @Override
    public Hotel getHotelById(Long id) {
        return hotelRepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found"));
    }

    @Override
    public void deleteHotel(Long id) {
        Hotel hotel = hotelRepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found"));
        hotel.setDeleted(true);
        hotelRepository.save(hotel);
    }

    @Override
    public List<Hotel> searchHotels(Long cityId, String sortBy) {
      List<Hotel> hotels = hotelRepository.findAll().stream().filter(h->!h.isDeleted())
              .filter(h->h.getCity().getId().equals(cityId))
              .collect(Collectors.toList());
      if("distance".equalsIgnoreCase(sortBy)){
          hotels= hotels.stream().sorted(Comparator.comparingDouble(h-> calculateDistance(h.getLatitude(),
                  h.getLongitude(),h.getCity().getCityCentreLatitude(),h.getCity().getCityCentreLongitude())))
                  .limit(3)
                  .collect(Collectors.toList());
      }


      return hotels;
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
      final int EARTH_RADIUS = 6371;
      double latDist = Math.toRadians(lat2-lat1);
      double lonDist = Math.toRadians(lon2-lon1);
      double a = Math.sin(latDist/2) * Math.sin(latDist/2)
              + Math.cos(Math.toRadians(lat1))
              * Math.cos(Math.toRadians(lat2))
              * Math.sin(lonDist/2)
              * Math.sin(lonDist/2);
      double c = 2 * Math.atan2(Math.sqrt(a),Math.sqrt(1-a));
      return EARTH_RADIUS*c;
    }
}
