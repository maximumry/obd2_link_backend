package com.example.obd2linkbackend.trip.model.dto;

import java.util.List;

/**
 * 走行一覧と次ページ取得用のカーソル
 */
public record TripListResDto(
    List<TripResDto> items,
    String nextCursor
) {}
