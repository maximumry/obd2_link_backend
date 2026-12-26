package com.example.obd2linkbackend.trip.model.dto;

import java.time.Instant;
import java.util.UUID;

import lombok.Data;

/**
 * 走行データのサマリーを返すDTO
 */
@Data
public class TripResDto {

    /**
     * 走行データのID
     */
    private UUID tripId;

    /**
     * デバイスID
     */
    private String deviceId;

    /**
     * 開始日時
     */
    private Instant startedAt;

    /**
     * 終了日時
     */
    private Instant endedAt;

    /**
     * デバイスからの最終送信時間
     */
    private Instant lastReceivedAt;

    /**
     * 走行状態
     */
    private String status;

    /**
     * 走行開始から終了までの経過時間
     */
    private Long durationSeconds;

}
