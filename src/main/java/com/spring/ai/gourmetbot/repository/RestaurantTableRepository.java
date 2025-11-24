package com.spring.ai.gourmetbot.repository;

import com.spring.ai.gourmetbot.domain.TableType;
import com.spring.ai.gourmetbot.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    /**
     * 1. 인원수 조건 조회
     * 요청한 인원(partySize)보다 수용 인원(capacity)이 크거나 같은 테이블을 찾습니다.
     * 예: "4명 예약" -> 4인석, 6인석, 8인석 모두 조회됨
     */
    List<RestaurantTable> findByCapacityGreaterThanEqual(Integer capacity);
    /**
     * 2. 인원수 + 선호 타입 조건 조회
     * 인원수 조건에 더해, 특정 타입(창가, 룸 등)이 일치하는 테이블만 찾습니다.
     * 예: "4명인데 창가 자리로 줘" -> 4인 이상 수용 가능한 WINDOW 타입 테이블 조회
     */
    List<RestaurantTable> findByCapacityGreaterThanEqualAndType(Integer capacity, TableType type);

}
