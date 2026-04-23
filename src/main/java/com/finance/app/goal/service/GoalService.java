package com.finance.app.goal.service;

import com.finance.app.auth.model.User;
import com.finance.app.auth.repository.UserRepository;
import com.finance.app.common.exception.ApiException;
import com.finance.app.goal.dto.GoalDto;
import com.finance.app.goal.model.Goal;
import com.finance.app.goal.repository.GoalRepository;
import com.finance.app.kafka.event.GoalAchievedEvent;
import com.finance.app.kafka.producer.FinanceEventProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;
    private final FinanceEventProducer eventProducer;

    @Transactional
    public GoalDto.Response createGoal(String email, GoalDto.CreateRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        Goal goal = Goal.builder()
                .user(user)
                .name(request.getName())
                .description(request.getDescription())
                .targetAmount(request.getTargetAmount())
                .targetDate(request.getTargetDate())
                .build();

        return toResponse(goalRepository.save(goal));
    }

    public List<GoalDto.Response> getGoals(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        return goalRepository.findByUserId(user.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public GoalDto.Response getGoal(String email, Long goalId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Goal goal = goalRepository.findByIdAndUserId(goalId, user.getId())
                .orElseThrow(() -> new ApiException("Goal not found", HttpStatus.NOT_FOUND));
        return toResponse(goal);
    }

    @Transactional
    public GoalDto.Response contribute(String email, Long goalId, GoalDto.ContributeRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Goal goal = goalRepository.findByIdAndUserId(goalId, user.getId())
                .orElseThrow(() -> new ApiException("Goal not found", HttpStatus.NOT_FOUND));

        goal.setCurrentAmount(goal.getCurrentAmount().add(request.getAmount()));

        if (goal.getCurrentAmount().compareTo(goal.getTargetAmount()) >= 0
                && goal.getStatus() != Goal.GoalStatus.ACHIEVED) {
            goal.setStatus(Goal.GoalStatus.ACHIEVED);

            // Publish goal achieved event
            eventProducer.publishGoalAchieved(new GoalAchievedEvent(
                    user.getId(), user.getEmail(), user.getFullName(),
                    goal.getId(), goal.getName(), goal.getTargetAmount()));
        }

        return toResponse(goalRepository.save(goal));
    }

    @Transactional
    public void deleteGoal(String email, Long goalId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Goal goal = goalRepository.findByIdAndUserId(goalId, user.getId())
                .orElseThrow(() -> new ApiException("Goal not found", HttpStatus.NOT_FOUND));
        goal.setStatus(Goal.GoalStatus.ABANDONED);
        goalRepository.save(goal);
    }

    private GoalDto.Response toResponse(Goal g) {
        GoalDto.Response r = new GoalDto.Response();
        r.setId(g.getId());
        r.setName(g.getName());
        r.setDescription(g.getDescription());
        r.setTargetAmount(g.getTargetAmount());
        r.setCurrentAmount(g.getCurrentAmount());
        double pct = g.getCurrentAmount().divide(g.getTargetAmount(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100)).doubleValue();
        r.setProgressPercentage(Math.min(pct, 100.0));
        r.setTargetDate(g.getTargetDate());
        r.setStatus(g.getStatus());
        r.setCreatedAt(g.getCreatedAt());
        return r;
    }
}
