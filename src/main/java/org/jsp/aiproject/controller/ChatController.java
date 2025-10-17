package org.jsp.aiproject.controller;

import org.jsp.aiproject.service.ChatService;
import org.jsp.aiproject.service.ChatService.ChatResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Serves the web UI and provides a JSON chat endpoint.
 */
@RestController
@RequestMapping("/api") // Prefix all routes with /api
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping({"/", "/index"})
    public String index(Model model) {
        model.addAttribute("title", "AI Chatbot");
        return "index";
    }

    // POST /api/chat expects JSON { "message": "..." }
    @PostMapping("/chat")
    public Map<String, Object> chat(@RequestBody Map<String, String> body) {
        String message = body.get("message");           // read JSON field
        ChatResult r = chatService.reply(message);     // call service

        Map<String, Object> resp = new HashMap<>();
        resp.put("matched", r.matched);
        resp.put("question", r.question);
        resp.put("answer", r.answer);
        resp.put("score", r.score);
        resp.put("message", r.message);
        resp.put("suggestions", r.suggestions);

        return resp;
    }
}
