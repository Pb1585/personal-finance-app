package com.finance.app.goal.controller;

import com.finance.app.common.response.ApiResponse;
import com.finance.app.goal.dto.GoalDto;
import com.finance.app.goal.service.GoalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/goals")
@RequiredArgsConstructor
@Tag(name = "Goals", description = "Financial goals APIs")
@SecurityRequirement(name = "bearerAuth")
public class GoalController {

    private final GoalService goalService;

    @PostMapping
    @Operation(summary = "Create a financial goal")
    public ResponseEntity<ApiResponse<GoalDto.Response>> createGoal(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody GoalDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(goalService.createGoal(userDetails.getUsername(), request), "Goal created"));
    }

    @GetMapping
    @Operation(summary = "Get all goals")
    public ResponseEntity<ApiResponse<List<GoalDto.Response>>> getGoals(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(goalService.getGoals(userDetails.getUsername())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get goal by ID")
    public ResponseEntity<ApiResponse<GoalDto.Response>> getGoal(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(goalService.getGoal(userDetails.getUsername(), id)));
    }

    @PostMapping("/{id}/contribute")
    @Operation(summary = "Contribute to a goal")
    public ResponseEntity<ApiResponse<GoalDto.Response>> contribute(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody GoalDto.ContributeRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                goalService.contribute(userDetails.getUsername(), id, request), "Contribution added"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Abandon a goal")
    public ResponseEntity<ApiResponse<Void>> deleteGoal(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        goalService.deleteGoal(userDetails.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Goal abandoned"));
    }
}
