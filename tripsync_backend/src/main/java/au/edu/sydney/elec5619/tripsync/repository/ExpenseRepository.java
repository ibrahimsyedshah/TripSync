package au.edu.sydney.elec5619.tripsync.repository;

import au.edu.sydney.elec5619.tripsync.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByTripTripId(Long tripId);
}
