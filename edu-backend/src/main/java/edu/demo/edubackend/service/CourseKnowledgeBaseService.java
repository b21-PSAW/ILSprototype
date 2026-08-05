package edu.demo.edubackend.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CourseKnowledgeBaseService {

    private final Map<String, String> courseKnowledge = new HashMap<>();

    public CourseKnowledgeBaseService() {
        loadAllCourses();
    }

    private void loadAllCourses() {
        loadCourse("database", "src/main/resources/knowledge/database");
        loadCourse("algorithm", "src/main/resources/knowledge/algorithm");
        loadCourse("python", "src/main/resources/knowledge/python");
        loadCourse("mbse", "src/main/resources/knowledge/mbse");
    }

    private void loadCourse(String courseKey, String folderPath) {
        try {
            String combinedText = Files.walk(Paths.get(folderPath))
                    .filter(p -> p.toString().endsWith(".pdf"))
                    .map(this::extractTextFromPdf)
                    .collect(Collectors.joining("\n\n"));
            if (!combinedText.isEmpty()) {
                courseKnowledge.put(courseKey, combinedText);
                System.out.println("Loaded course knowledge: " + courseKey);
            }
        } catch (IOException e) {
            System.err.println("Failed to load course: " + courseKey + " — " + e.getMessage());
        }
    }

    private String extractTextFromPdf(Path pdfPath) {
        try (PDDocument document = PDDocument.load(pdfPath.toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException e) {
            System.err.println("Error reading PDF: " + pdfPath + " — " + e.getMessage());
            return "";
        }
    }

    public String getKnowledgeByCourse(String course) {
        if (course == null) return "";
        course = course.toLowerCase();
        if (course.contains("database")) return courseKnowledge.getOrDefault("database", "");
        if (course.contains("algorithm")) return courseKnowledge.getOrDefault("algorithm", "");
        if (course.contains("python")) return courseKnowledge.getOrDefault("python", "");
        if (course.contains("mbse") || course.contains("model based") || course.contains("software engineering"))
            return courseKnowledge.getOrDefault("mbse", "");
        return "";
    }
}


