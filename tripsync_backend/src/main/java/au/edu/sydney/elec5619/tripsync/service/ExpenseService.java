package au.edu.sydney.elec5619.tripsync.service;

import au.edu.sydney.elec5619.tripsync.model.Itinerary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import au.edu.sydney.elec5619.tripsync.DTO.ExpenseDTO;
import au.edu.sydney.elec5619.tripsync.DTO.ExpenseRequest;
import au.edu.sydney.elec5619.tripsync.model.Expense;
import au.edu.sydney.elec5619.tripsync.model.Trip;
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

    // List all expenses for a trip
    public List<ExpenseDTO> getExpenses(Long tripId) {
        return expenseRepository.findByTripTripId(tripId)
                .stream()
                .map(exp -> new ExpenseDTO(
                        exp.getExpenseId(),
                        exp.getName(),
                        exp.getAmount(),
                        exp.getIsPaid()
                ))
                .collect(Collectors.toList());
    }

    // Add a new expense to a trip
    public ExpenseDTO addExpense(Long tripId, ExpenseRequest request) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        Expense expense = new Expense();
        expense.setName(request.getName());
        expense.setAmount(request.getAmount());
        expense.setIsPaid(request.getIsPaid());
        expense.setTrip(trip);

        Expense saved = expenseRepository.save(expense);
        return new ExpenseDTO(saved.getExpenseId(), saved.getName(), saved.getAmount(), saved.getIsPaid());
    }

    public Optional<Expense> findById(Long expenseId) {
        return expenseRepository.findById(expenseId);
    }

    @Transactional
    public void deleteExpense(Long expenseId) {
        expenseRepository.deleteById(expenseId);
    }
}
