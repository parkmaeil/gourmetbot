package com.spring.ai.gourmetbot.dto;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class BookingDTOs {

    // 1. CRM 조회용 (STEP 1)
    // AI가 연락처만 추출해서 고객 정보를 물어볼 때 사용합니다.
    public record CustomerCheckRequest(
            @JsonPropertyDescription("고객 식별을 위한 휴대폰 번호 (010-xxxx-xxxx)")
            String phoneNumber
    ) {}
    // 2. 테이블 검색용 (STEP 2)
    // AI가 사용자의 모호한 말("내일 저녁", "조용한 곳")을 구체적인 데이터로 변환하여 요청합니다.
    public record TableSearchRequest(
            @JsonPropertyDescription("예약 희망 날짜 및 시간 (ISO-8601, 예: 2025-12-25T19:00:00)")
            String dateTime,

            @JsonPropertyDescription("방문 인원 수")
            Integer partySize,

            @JsonPropertyDescription("선호 좌석 타입 (WINDOW, ROOM, HALL). 상관없으면 null")
            String preferredType
    ) {}
    // 3. 예약 확정용 (STEP 4)
    // 모든 정보가 수집되었을 때, 최종적으로 DB에 저장하기 위한 요청입니다.
    public record CreateReservationRequest(
            @JsonPropertyDescription("고객 성함") String customerName,
            @JsonPropertyDescription("고객 연락처") String phoneNumber,
            @JsonPropertyDescription("확정된 예약 시간") String dateTime,

            @JsonPropertyDescription("선택한 테이블 번호 (검색된 ID 중 하나)")
            Long tableId,

            @JsonPropertyDescription("인원 수") Integer partySize,
            @JsonPropertyDescription("알레르기 정보 (없으면 '없음')") String allergies
    ) {}
    // 4. 예약 취소 요청 (추가 기능)
    // 예약을 취소하거나 변경할 때 사용합니다.
    public record CancelReservationRequest(
            @JsonPropertyDescription("예약자 연락처 (010-xxxx-xxxx)")
            String phoneNumber
    ) {}

    // [New] 예약 조회 요청
    public record MyBookingRequest(
            @JsonPropertyDescription("예약자 연락처 (010-xxxx-xxxx)")
            String phoneNumber
    ) {}
}
