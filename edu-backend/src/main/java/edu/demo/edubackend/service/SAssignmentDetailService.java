package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.AssignmentDetailDto;
import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.repo.AssignmentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SAssignmentDetailService {

    private final AssignmentRepo assignmentRepo;

    public AssignmentDetailDto getAssignmentDetail(Long assignmentId) {
        Assignment a = assignmentRepo.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found: " + assignmentId));

        return new AssignmentDetailDto(
                a.getId(),
                a.getTitle(),
                a.getDescription(),
                a.getRubric(),
                a.getMark() != null ? a.getMark().doubleValue() : null,
                a.getDueDate() != null ? a.getDueDate().toString() : null
        );
    }
}
