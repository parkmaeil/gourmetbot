package com.spring.ai.gourmetbot.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chat")
public class AiController {
    private final ChatClient chatClient;
    public AiController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    /**
     * AI 에이전트와의 대화 엔드포인트
     * * @param requestBody  사용자 메시지 (JSON: {"message": "안녕하세요"})
     * @param conversationId 대화 세션 ID (헤더: Conversation-Id)
     * - 이 ID가 같아야 AI가 이전 대화를 기억합니다.
     * @return AI의 응답 메시지 (String)
     */
    @PostMapping // { "message" : "요청메세지" }
    public String chat(@RequestBody Map<String, String> requestBody,
                       @RequestHeader(value = "Conversation-Id", required = false) String conversationId) {

        String userMessage = requestBody.get("message");

        // 1. 대화 ID 관리 (Session Management)
        // 클라이언트가 ID를 보내지 않으면 서버가 임시로 생성합니다.
        // (실제 서비스에서는 클라이언트가 UUID를 생성해서 보내는 것이 권장됩니다.)
        String currentConversationId = (conversationId != null) ? conversationId : UUID.randomUUID().toString();

        // 2. AI 호출 (Prompting)
        return chatClient.prompt()
                .user(userMessage)
                // [핵심] Advisor에게 이 대화의 ID를 알려줍니다.
                // ChatMemoryAdvisor는 이 ID를 키(Key)로 사용하여 DB에서 이전 대화 기록을 불러옵니다.
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, currentConversationId))
                .call()
                .content();
    }
}
