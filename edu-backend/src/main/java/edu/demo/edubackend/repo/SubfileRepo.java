package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.Subfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubfileRepo extends JpaRepository<Subfile, Long> {
    Optional<Subfile> findBySubmissionId(Long submissionId);
}
