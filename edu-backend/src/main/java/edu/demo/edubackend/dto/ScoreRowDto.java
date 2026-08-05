// dto/ScoreRowDto.java —— Scores 表格
package edu.demo.edubackend.dto;
public record ScoreRowDto(Long studentId, String studentName, double score, String status) {
    // status: "Submitted" | "Late" | "Missing"
}