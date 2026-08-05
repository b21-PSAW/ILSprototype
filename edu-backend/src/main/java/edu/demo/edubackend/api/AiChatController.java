package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.ChatSessionDto;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.UserRepo;
import edu.demo.edubackend.service.AiChatSessionService;
import edu.demo.edubackend.service.AiTutorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    private final AiTutorService aiTutorService;
    private final AiChatSessionService aiChatSessionService;
    private final UserRepo userRepo;

    public AiChatController(
            AiTutorService aiTutorService,
            AiChatSessionService aiChatSessionService,
            UserRepo userRepo) {
        this.aiTutorService = aiTutorService;
        this.aiChatSessionService = aiChatSessionService;
        this.userRepo = userRepo;
    }

    @PostMapping("/ask")
    public ResponseEntity<Map<String, String>> ask(
            @RequestBody Map<String, Object> req,
            Principal principal) {

        String email = principal.getName();
        User student = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String course = (String) req.get("course");
        String question = (String) req.get("question");
        Long sessionId = req.get("sessionId") != null
                ? Long.parseLong(req.get("sessionId").toString())
                : null;

        String answer = aiTutorService.ask(student.getId(), course, question, sessionId);

        return ResponseEntity.ok(Map.of("answer", answer));
    }

    @GetMapping("/history")
    public ResponseEntity<List<ChatSessionDto>> getHistory(Principal principal) {
        String email = principal.getName();
        List<ChatSessionDto> sessions = aiChatSessionService.getSessionsByStudentEmail(email);
        return ResponseEntity.ok(sessions);
    }

    @DeleteMapping("/history/{sessionId}")
    public ResponseEntity<Void> deleteSession(@PathVariable Long sessionId) {
        aiChatSessionService.deleteSession(sessionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/new")
    public ResponseEntity<ChatSessionDto> createNewSession(@RequestBody Map<String, String> req,
                                                           Principal principal) {
        String email = principal.getName();
        String course = req.get("course");

        ChatSessionDto newSession = aiChatSessionService.createNewSession(email, course);
        return ResponseEntity.ok(newSession);
    }
}



