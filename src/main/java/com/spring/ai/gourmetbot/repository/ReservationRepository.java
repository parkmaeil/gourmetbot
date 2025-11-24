package com.spring.ai.gourmetbot.repository;

import com.spring.ai.gourmetbot.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    /**
     * [핵심 로직: 겹치는 예약 찾기]
     * 특정 시간대(startTime ~ endTime)에 이미 '확정(CONFIRMED)'된 예약이 있는
     * 테이블의 ID 목록을 반환합니다.
     *
     * DB 호환성과 안정성을 위해 날짜 계산은 자바(Service)에서 수행하고 파라미터로 받습니다.
     * * 로직: (기존 예약 시간)이 (내 식사 종료 시간)보다 전이고,
     * (기존 예약 시간)이 (내 식사 시작 시간 - 2시간)보다 후라면 겹치는 것입니다.
     */
    @Query("SELECT r.restaurantTable.id FROM Reservation r " +
            "WHERE r.reservationTime < :endTime " +
            "AND r.reservationTime > :startTimeMinus2Hours " +
            "AND r.status = 'CONFIRMED'")
    List<Long> findBookedTableIds(
            @Param("startTimeMinus2Hours") LocalDateTime startTimeMinus2Hours,
            @Param("endTime") LocalDateTime endTime
    );
    /**
     * [추가 기능: 예약 취소용 조회]
     * 특정 고객의 전화번호로 '앞으로 다가올(미래의)' 확정된 예약만 조회합니다.
     * 이미 지나간 과거의 예약이나 취소된 예약은 가져오지 않습니다.
     */
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.customer.phoneNumber = :phoneNumber " +
            "AND r.reservationTime > CURRENT_TIMESTAMP " + // 현재 시간 이후의 예약만
            "AND r.status = 'CONFIRMED'")
    List<Reservation> findUpcomingReservations(@Param("phoneNumber") String phoneNumber);
}
