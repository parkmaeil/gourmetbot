package com.spring.ai.gourmetbot.config;

import com.spring.ai.gourmetbot.tools.GourmetBotTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

@Configuration
public class AiConfig {

    /**
     * ChatClient는 AI 에이전트의 핵심 인터페이스입니다.
     * 여기서 시스템 프롬프트(뇌), 도구(손발), 메모리(기억)를 모두 연결합니다.
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 JdbcChatMemoryRepository jdbcChatMemoryRepository, // DB 기반 기억 저장소
                                 GourmetBotTools tools,                             // 우리가 만든 도구 모음
                                 @Value("classpath:/system.st") Resource systemResource) { // 프롬프트 파일

        // 1. 동적 프롬프트 생성 (Time Injection)
        // system.st 파일 안에 있는 {current_date} 변수를 현재 서버 시간으로 치환합니다.
        // 이를 통해 AI는 "내일 예약해줘"라는 말의 기준 날짜를 알게 됩니다.
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(systemResource);
        //  날짜 포맷에 '요일(E요일)' 정보를 추가합니다.
        // 예시 출력: "2025-11-24 (Monday)" or "2025-11-24 (월요일)"
        String currentDateWithDay = LocalDate.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd (E요일)", Locale.KOREAN)
        );
        String systemPromptText = systemPromptTemplate.render(
                Map.of("current_date", currentDateWithDay)
        );
        // 2. 채팅 메모리 설정
        // JDBC 리포지토리를 사용하여 대화 내용을 DB에 저장합니다.
        // maxMessages(15)는 최근 15개 대화만 기억하여 토큰 비용을 절약하는 '윈도우' 전략입니다.
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(jdbcChatMemoryRepository)
                .maxMessages(15)
                .build();

        // 3. ChatClient 빌드
        return builder
                .defaultSystem(systemPromptText) // 완성된(시간이 주입된) 프롬프트 장착
                .defaultTools(tools)             // 도구 장착 (Function Calling 활성화)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(), // 요청/응답 로깅
                        MessageChatMemoryAdvisor.builder(chatMemory).build() // 대화 기록 자동 관리
                )
                .build();
    }
}
