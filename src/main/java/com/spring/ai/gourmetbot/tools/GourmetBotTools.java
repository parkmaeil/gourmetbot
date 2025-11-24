package com.spring.ai.gourmetbot.tools;

import com.spring.ai.gourmetbot.dto.BookingDTOs;
import com.spring.ai.gourmetbot.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class GourmetBotTools {
    private final ReservationService service;
    /**
     * [Tool 1] 고객 식별 도구
     * 설명: 대화 초기에 고객을 식별하기 위해 사용됩니다.
     * 작동: 전화번호를 받아 서비스의 checkCustomer를 호출하고,
     * "신규 고객" 또는 "기존 고객(이름, 방문횟수)" 문자열을 반환합니다.
     */
    @Tool(description = "고객의 연락처로 방문 이력을 조회합니다. 대화 초기에 고객을 식별하기 위해 사용합니다.")
    public String checkCustomerHistory(BookingDTOs.CustomerCheckRequest request) {
        // DTO에서 전화번호만 꺼내 서비스로 전달
        return service.checkCustomer(request.phoneNumber());
    }
    /**
     * [Tool 2] 테이블 검색 도구
     * 설명: 사용자가 원하는 조건에 맞는 빈 테이블을 찾습니다.
     * 주의: AI는 가끔 날짜 형식을 틀릴 수 있으므로, 파싱 예외(Exception) 처리가 필수입니다.
     */
    @Tool(description = "날짜, 인원, 선호 좌석에 맞춰 '예약 가능한 테이블 목록'을 조회합니다.")
    public String searchTables(BookingDTOs.TableSearchRequest request) {
        try {
            return service.findAvailableTables(
                    LocalDateTime.parse(request.dateTime()), // 문자열 -> 날짜 변환
                    request.partySize(),
                    request.preferredType()
            );
        } catch (Exception e) {
            // AI에게 에러를 명확히 알려주면, AI가 스스로 형식을 고쳐서 재시도할 수 있습니다.
            return "오류: 날짜 형식이 올바르지 않습니다. (ISO-8601 형식이어야 함, 예: 2025-12-25T18:30:00)";
        }
    }
    /**
     * [Tool 3] 예약 확정 도구
     * 설명: 모든 정보가 모였을 때 최종적으로 예약을 생성합니다.
     * 중요: tableId는 AI가 임의로 생성하지 않고, 반드시 searchTables 결과에 있는 ID를 써야 합니다.
     */
    @Tool(description = "최종적으로 예약을 생성합니다. 반드시 searchTables 도구를 통해 확인된 tableId를 사용해야 합니다.")
    public String bookTable(BookingDTOs.CreateReservationRequest request) {
        return service.createReservation(
                request.customerName(),
                request.phoneNumber(),
                LocalDateTime.parse(request.dateTime()),
                request.tableId(),
                request.partySize(),
                request.allergies()
        );
    }
    /**
     * [Tool 4] 예약 취소 도구
     * 설명: 예정된 예약을 취소합니다.
     * 특징: 서비스 계층에서 예약이 여러 건일 경우 '목록'을 반환하도록 설계되어 있어,
     * AI가 이를 보고 사용자에게 "어떤 걸 취소할까요?"라고 되묻는 자연스러운 흐름이 가능합니다.
     */
    @Tool(description = "고객의 연락처를 사용하여 예정된 예약을 취소합니다. 예약이 여러 건일 경우 목록을 반환합니다.")
    public String cancelReservation(BookingDTOs.CancelReservationRequest request) {
        return service.cancelReservation(request.phoneNumber());
    }

    @Tool(description = "고객의 연락처로 '앞으로 예정된 예약 목록'을 조회합니다. 단순 확인 용도입니다.")
    public String checkMyBookings(BookingDTOs.MyBookingRequest request) {
        return service.getMyBookings(request.phoneNumber());
    }
}
