package com.expensetracker.service;

import com.expensetracker.dto.ExpenseRequest;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final AIService aiService;

    public ExpenseService(ExpenseRepository expenseRepository, UserRepository userRepository, AIService aiService) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
        this.aiService = aiService;
    }

    public Expense addExpense(String userEmail, ExpenseRequest req) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String category = aiService.categorizeExpense(req.getDescription());
        LocalDate date = req.getDate() != null ? req.getDate() : LocalDate.now();

        Expense expense = new Expense(user.getId(), req.getDescription(), req.getAmount(), category, date);
        return expenseRepository.save(expense);
    }

    public List<Expense> getExpenses(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return expenseRepository.findByUserIdOrderByDateDesc(user.getId());
    }

    public void deleteExpense(String userEmail, Long expenseId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found"));

        if (!expense.getUserId().equals(user.getId())) {
            throw new SecurityException("Not authorized to delete this expense");
        }

        expenseRepository.delete(expense);
    }

    /** Category -> total amount spent, used to power the dashboard chart. */
    public Map<String, java.math.BigDecimal> getCategoryTotals(String userEmail) {
        List<Expense> expenses = getExpenses(userEmail);
        return expenses.stream().collect(Collectors.groupingBy(
                Expense::getCategory,
                Collectors.reducing(java.math.BigDecimal.ZERO, Expense::getAmount, java.math.BigDecimal::add)
        ));
    }
}
