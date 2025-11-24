package com.spring.ai.gourmetbot.config;

import com.spring.ai.gourmetbot.domain.TableType;
import com.spring.ai.gourmetbot.entity.Customer;
import com.spring.ai.gourmetbot.entity.RestaurantTable;
import com.spring.ai.gourmetbot.repository.CustomerRepository;
import com.spring.ai.gourmetbot.repository.RestaurantTableRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader  implements CommandLineRunner {

    private final RestaurantTableRepository tableRepo; // 정확한 리포지토리 이름 사용
    private final CustomerRepository customerRepo;

    public DataLoader(RestaurantTableRepository tableRepo, CustomerRepository customerRepo) {
        this.tableRepo = tableRepo;
        this.customerRepo = customerRepo;
    }
    @Override
    public void run(String... args) throws Exception {
        // 1. 레스토랑 테이블 5개 세팅 (멱등성 보장: 데이터가 없을 때만 실행)
        if (tableRepo.count() == 0) {
            tableRepo.save(new RestaurantTable(1L, 4, TableType.WINDOW)); // 1번: 창가 4인석
            tableRepo.save(new RestaurantTable(2L, 4, TableType.WINDOW)); // 2번: 창가 4인석
            tableRepo.save(new RestaurantTable(3L, 4, TableType.HALL));   // 3번: 일반 4인석
            tableRepo.save(new RestaurantTable(4L, 6, TableType.HALL));   // 4번: 일반 6인석
            tableRepo.save(new RestaurantTable(5L, 8, TableType.ROOM));   // 5번: 룸 8인석
            System.out.println("--- [Init] 레스토랑 테이블 5개 생성 완료 ---");
        }
        // 2. 테스트용 VIP 고객 생성
        // AI가 "홍길동"을 알아보고 CRM 로직을 수행하는지 테스트하기 위함입니다.
        if (customerRepo.count() == 0) {
            customerRepo.save(Customer.builder()
                    .name("홍길동")
                    .phoneNumber("010-1234-5678")
                    .visitCount(10) // 방문 10회 (VIP 조건 충족)
                    .memo("레드 와인을 선호하심")
                    .build());
            System.out.println("--- [Init] VIP 고객(홍길동) 생성 완료 ---");
        }
    }
}
