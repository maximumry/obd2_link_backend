package com.example.obd2linkbackend.trip.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.example.obd2linkbackend.trip.model.dto.TripResDto;

@Mapper
public interface TripMapper {

    List<TripResDto> getTrips(Integer userId);

}
