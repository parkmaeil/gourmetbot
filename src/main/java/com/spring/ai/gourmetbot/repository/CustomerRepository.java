package com.spring.ai.gourmetbot.repository;

import com.spring.ai.gourmetbot.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    /**
     * 전화번호로 고객 정보를 조회합니다.
     * * @param phoneNumber 고객 식별자 (Unique Key)
     * @return Optional<Customer> - 고객이 존재하지 않을 때 null 대신 빈 Optional을 반환하여
     * Service 계층에서 '신규 고객 등록 로직(.orElseGet)'을 우아하게 처리할 수 있습니다.
     */
    Optional<Customer> findByPhoneNumber(String phoneNumber);
}
