package com.spring.ai.gourmetbot.domain;

public enum ReservationStatus {
    CONFIRMED, // 예약 확정 (가용성 체크 시 카운트됨)
    CANCELLED, // 취소됨 (가용성 체크 시 무시됨 -> 빈자리로 인식)
    COMPLETED  // 방문 완료
}
