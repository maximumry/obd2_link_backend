package com.example.obd2linkbackend.trip.mapper;

import java.util.List;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.example.obd2linkbackend.trip.model.dto.TripResDto;

@Mapper
public interface TripMapper {

    List<TripResDto> getTrips(@Param("userId")Integer userId);

    TripResDto getTrip(@Param("userId")Integer userId, @Param("tripId") UUID tripId);

}
