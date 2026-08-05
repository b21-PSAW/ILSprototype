package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.ChatSession;
import edu.demo.edubackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatSessionRepo extends JpaRepository<ChatSession, Long> {
    List<ChatSession> findByStudentOrderByCreatedAtDesc(User student);
}


