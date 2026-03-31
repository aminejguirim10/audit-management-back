package tn.enicarthage.auditmanagementback.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.Question.AddQuestionDto;
import tn.enicarthage.auditmanagementback.dto.Question.UpdateQuestionDto;
import tn.enicarthage.auditmanagementback.service.QuestionService;

@RestController
@RequestMapping("/questions")
public class QuestionController {
    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping("/audit/{auditId}")
    public ResponseEntity<ApiResponse<String>> addQuestion(
            @PathVariable Long auditId,
            @Valid @RequestBody AddQuestionDto questionDto) {

        questionService.addQuestion(auditId, questionDto);

        return ResponseEntity.ok(
                new ApiResponse<>("Question ajoutée", null)
        );
    }
    @PutMapping
    public ResponseEntity<ApiResponse<String>> updateQuestion(
            @Valid @RequestBody UpdateQuestionDto dto) {

        questionService.updateQuestion(dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Question modifiée avec succès", null)
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteQuestion(@PathVariable Long id) {

        questionService.deleteQuestion(id);

        return ResponseEntity.ok(
                new ApiResponse<>("Question supprimée", null)
        );
    }
}
