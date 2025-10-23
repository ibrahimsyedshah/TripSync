package au.edu.sydney.elec5619.tripsync.service;

import au.edu.sydney.elec5619.tripsync.DTO.ExpenseSplitDTO;
import au.edu.sydney.elec5619.tripsync.model.*;
import au.edu.sydney.elec5619.tripsync.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import au.edu.sydney.elec5619.tripsync.DTO.ExpenseDTO;
import au.edu.sydney.elec5619.tripsync.DTO.ExpenseRequest;
import au.edu.sydney.elec5619.tripsync.repository.ExpenseRepository;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ExpenseService {
    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private TripRepository tripRepository;
    @Autowired
    private UserRepository userRepository;

    // List all expenses for a trip
    public List<ExpenseDTO> getExpenses(Long tripId) {
        return expenseRepository.findByTripTripId(tripId)
                .stream()
                .map(exp -> new ExpenseDTO(
                        exp.getExpenseId(),
                        exp.getName(),
                        exp.getAmount(),
                        exp.getPaidBy() != null ? exp.getPaidBy().getUserId() : null,
                        exp.getExpenseSplits().stream()
                                .map(s -> new ExpenseSplitDTO(s.getUser().getUserId(), s.getAmount(), s.getIncluded()))
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
    }

    // Add a new expense to a trip
    public ExpenseDTO addExpense(Long tripId, ExpenseRequest request) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        User paidBy = userRepository.findById(request.getPaidByUserId())
                .orElseThrow(() -> new RuntimeException("Paid by user not found"));

        Expense expense = new Expense();
        expense.setName(request.getName());
        expense.setAmount(request.getAmount());
        expense.setTrip(trip);
        expense.setPaidBy(paidBy);

        // Initialize expenseSplits list
        List<ExpenseSplit> splits = request.getExpenseSplits().stream().map(splitDTO -> {
            User user = userRepository.findById(splitDTO.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found for share: " + splitDTO.getUserId()));

            ExpenseSplit split = new ExpenseSplit();
            split.setUser(user);
            split.setAmount(splitDTO.getAmount());
            split.setExpense(expense); // associate split with expense
            split.setIncluded(splitDTO.getIncluded());
            return split;
        }).collect(Collectors.toList());

        expense.setExpenseSplits(splits);

        // Save expense along with splits (cascade = ALL in entity)
        Expense savedExpense = expenseRepository.save(expense);

        return new ExpenseDTO(
                savedExpense.getExpenseId(),
                savedExpense.getName(),
                savedExpense.getAmount(),
                savedExpense.getPaidBy().getUserId(),
                savedExpense.getExpenseSplits().stream()
                        .map(s -> new ExpenseSplitDTO(s.getUser().getUserId(), s.getAmount(), s.getIncluded()))
                        .collect(Collectors.toList())
        );
    }

    public Optional<Expense> findById(Long expenseId) {
        return expenseRepository.findById(expenseId);
    }

    @Transactional
    public void deleteExpense(Long expenseId) {
        expenseRepository.deleteById(expenseId);
    }
}
