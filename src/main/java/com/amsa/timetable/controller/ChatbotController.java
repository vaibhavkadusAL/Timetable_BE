package com.amsa.timetable.controller;

import com.amsa.timetable.dto.ChatbotQueryRequest;
import com.amsa.timetable.dto.ChatbotQueryResponse;
import com.amsa.timetable.dto.ChatbotTestResultDto;
import com.amsa.timetable.service.OfflineNlpChatbotService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final OfflineNlpChatbotService chatbotService;

    public ChatbotController(OfflineNlpChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping("/query")
    public ResponseEntity<ChatbotQueryResponse> query(
            @RequestBody ChatbotQueryRequest request,
            org.springframework.security.core.Authentication auth) {
        String username = auth != null ? auth.getName() : null;
        String role = (auth != null && auth.getAuthorities() != null && !auth.getAuthorities().isEmpty())
                ? auth.getAuthorities().iterator().next().getAuthority() : null;
        return ResponseEntity.ok(chatbotService.processQuery(request != null ? request.getQuery() : "", role, username));
    }

    @GetMapping("/test-suite")
    public ResponseEntity<ChatbotTestResultDto> runTestSuite() {
        return ResponseEntity.ok(chatbotService.runEvaluationTestSuite());
    }
}
