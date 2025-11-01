package au.edu.sydney.elec5619.tripsync;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import au.edu.sydney.elec5619.tripsync.DTO.*;
import au.edu.sydney.elec5619.tripsync.model.*;
import au.edu.sydney.elec5619.tripsync.repository.*;
import au.edu.sydney.elec5619.tripsync.service.ExpenseService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.*;
import java.time.LocalDateTime;

class ExpenseServiceTest {

    @InjectMocks
    private ExpenseService expenseService;

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private TripRepository tripRepository;

    @Mock
    private UserRepository userRepository;

    private Trip trip;
    private User user;
    private Expense expense;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        trip = new Trip();
        trip.setTripId(1L);

        user = new User();
        user.setUserId(10L);

        expense = new Expense();
        expense.setExpenseId(100L);
        expense.setName("Dinner");
        expense.setAmount(50.0);
        expense.setTrip(trip);
        expense.setPaidBy(user);
        expense.setExpenseSplits(new ArrayList<>());
    }

    @Test
    void testGetExpensesWithPaidBy() {
        when(expenseRepository.findByTripTripId(1L)).thenReturn(List.of(expense));

        List<ExpenseDTO> result = expenseService.getExpenses(1L);

        assertEquals(1, result.size());
        ExpenseDTO dto = result.get(0);
        assertEquals("Dinner", dto.getName());
        assertEquals(50.0, dto.getAmount());
        assertEquals(10L, dto.getPaidByUserId());
        assertTrue(dto.getExpenseSplits().isEmpty());
    }

    @Test
    void testGetExpensesEmpty() {
        when(expenseRepository.findByTripTripId(1L)).thenReturn(Collections.emptyList());

        List<ExpenseDTO> result = expenseService.getExpenses(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetExpensesPaidByNullWithSplits() {
        User splitUser = new User();
        splitUser.setUserId(20L);

        ExpenseSplit split = new ExpenseSplit();
        split.setUser(splitUser);
        split.setAmount(25.0);
        split.setIncluded(true);

        Expense expenseWithNullPayer = new Expense();
        expenseWithNullPayer.setExpenseId(101L);
        expenseWithNullPayer.setName("Snack");
        expenseWithNullPayer.setAmount(25.0);
        expenseWithNullPayer.setPaidBy(null);
        expenseWithNullPayer.setTrip(trip);
        expenseWithNullPayer.setExpenseSplits(List.of(split));

        when(expenseRepository.findByTripTripId(1L)).thenReturn(List.of(expenseWithNullPayer));

        List<ExpenseDTO> result = expenseService.getExpenses(1L);

        assertEquals(1, result.size());
        ExpenseDTO dto = result.get(0);
        assertEquals(101L, dto.getExpenseId());
        assertEquals("Snack", dto.getName());
        assertEquals(25.0, dto.getAmount());
        assertNull(dto.getPaidByUserId());
        assertEquals(1, dto.getExpenseSplits().size());
        assertEquals(20L, dto.getExpenseSplits().get(0).getUserId());
        assertEquals(25.0, dto.getExpenseSplits().get(0).getAmount());
    }

    @Test
    void testAddExpense() {
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Lunch");
        request.setAmount(30.0);
        request.setPaidByUserId(10L);
        request.setExpenseSplits(List.of(new ExpenseSplitDTO(10L, 30.0, true)));

        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(i -> {
            Expense e = i.getArgument(0);
            e.setExpenseId(101L);
            return e;
        });

        ExpenseDTO dto = expenseService.addExpense(1L, request);

        assertEquals("Lunch", dto.getName());
        assertEquals(30.0, dto.getAmount());
        assertEquals(10L, dto.getPaidByUserId());
        assertEquals(1, dto.getExpenseSplits().size());
        assertEquals(30.0, dto.getExpenseSplits().get(0).getAmount());
    }

    @Test
    void testAddExpenseTripNotFound() {
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Lunch");
        request.setAmount(30.0);
        request.setPaidByUserId(10L);
        request.setExpenseSplits(List.of());

        when(tripRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> expenseService.addExpense(1L, request));
        assertEquals("Trip not found", ex.getMessage());
    }

    @Test
    void testAddExpenseUserNotFound() {
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Lunch");
        request.setAmount(30.0);
        request.setPaidByUserId(99L);
        request.setExpenseSplits(List.of());

        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> expenseService.addExpense(1L, request));
        assertEquals("Paid by user not found", ex.getMessage());
    }

    @Test
    void testDeleteExpense() {
        expenseService.deleteExpense(100L);
        verify(expenseRepository).deleteById(100L);
    }

    @Test
    void testUpdateExpense() {
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Updated Dinner");
        request.setAmount(60.0);
        request.setPaidByUserId(10L);
        request.setExpenseSplits(List.of(new ExpenseSplitDTO(10L, 60.0, true)));

        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(expenseRepository.findById(100L)).thenReturn(Optional.of(expense));
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(i -> i.getArgument(0));

        ExpenseDTO dto = expenseService.updateExpense(1L, 100L, request);

        assertEquals("Updated Dinner", dto.getName());
        assertEquals(60.0, dto.getAmount());
        assertEquals(10L, dto.getPaidByUserId());
        assertEquals(1, dto.getExpenseSplits().size());
        assertEquals(60.0, dto.getExpenseSplits().get(0).getAmount());
    }

    @Test
    void testUpdateExpenseTripNotFound() {
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Updated Dinner");
        request.setAmount(60.0);
        request.setPaidByUserId(10L);
        request.setExpenseSplits(List.of());

        when(tripRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> expenseService.updateExpense(1L, 100L, request));
        assertEquals("Trip not found", ex.getMessage());
    }

    @Test
    void testUpdateExpenseExpenseNotFound() {
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Updated Dinner");
        request.setAmount(60.0);
        request.setPaidByUserId(10L);
        request.setExpenseSplits(List.of());

        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(expenseRepository.findById(100L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> expenseService.updateExpense(1L, 100L, request));
        assertEquals("Expense not found", ex.getMessage());
    }

    @Test
    void testUpdateExpenseUserNotFoundInSplit() {
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Updated Dinner");
        request.setAmount(60.0);
        request.setPaidByUserId(10L);
        request.setExpenseSplits(List.of(new ExpenseSplitDTO(99L, 60.0, true)));

        expense.setExpenseSplits(new ArrayList<>());
        expense.setTrip(trip);

        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(expenseRepository.findById(100L)).thenReturn(Optional.of(expense));
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> expenseService.updateExpense(1L, 100L, request));
        assertEquals("User not found for share: 99", ex.getMessage());
    }

    @Test
    void testUpdateExpensePaidByUserNotFoundThrows() {
        // Arrange
        Long tripId = 1L;
        Long expenseId = 100L;
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Dinner");
        request.setAmount(50.0);
        request.setPaidByUserId(999L);
        request.setExpenseSplits(new ArrayList<>());

        Trip trip = new Trip();
        trip.setTripId(tripId);

        Expense expense = new Expense();
        expense.setExpenseId(expenseId);
        expense.setTrip(trip);

        when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                expenseService.updateExpense(tripId, expenseId, request));

        assertEquals("Paid by user not found", ex.getMessage());
    }

    @Test
    void testFindById() {
        when(expenseRepository.findById(100L)).thenReturn(Optional.of(expense));
        Optional<Expense> result = expenseService.findById(100L);
        assertTrue(result.isPresent());
        assertEquals(100L, result.get().getExpenseId());
    }

    @Test
    void testUpdateExpenseClearsPaidByWhenNull() {
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Updated Dinner");
        request.setAmount(60.0);
        request.setPaidByUserId(null); // clear paidBy
        request.setExpenseSplits(new ArrayList<>());

        expense.setTrip(trip);
        expense.setPaidBy(user);

        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(expenseRepository.findById(100L)).thenReturn(Optional.of(expense));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(i -> i.getArgument(0));

        ExpenseDTO dto = expenseService.updateExpense(1L, 100L, request);

        assertNull(dto.getPaidByUserId());
        assertEquals("Updated Dinner", dto.getName());
        assertEquals(60.0, dto.getAmount());
    }

    @Test
    void testUpdateExpenseExpenseNotBelongToTrip() {
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Updated Dinner");
        request.setAmount(60.0);
        request.setPaidByUserId(10L);
        request.setExpenseSplits(new ArrayList<>());

        Trip otherTrip = new Trip();
        otherTrip.setTripId(2L);
        expense.setTrip(otherTrip);

        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(expenseRepository.findById(100L)).thenReturn(Optional.of(expense));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                expenseService.updateExpense(1L, 100L, request));
        assertEquals("Expense does not belong to trip", ex.getMessage());
    }

    @Test
    void testUpdateExpenseExpenseTripNull() {
        // Arrange
        Long tripId = 1L;
        Long expenseId = 100L;
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Dinner");
        request.setAmount(50.0);
        request.setPaidByUserId(null);
        request.setExpenseSplits(new ArrayList<>());

        Trip trip = new Trip();
        trip.setTripId(tripId);

        Expense expense = new Expense();
        expense.setExpenseId(expenseId);
        expense.setTrip(null);

        when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                expenseService.updateExpense(tripId, expenseId, request));

        assertEquals("Expense does not belong to trip", ex.getMessage());
    }

    @Test
    void testUpdateExpenseExpenseTripMismatch() {
        Long tripId = 1L;
        Long expenseId = 100L;
        ExpenseRequest request = new ExpenseRequest();
        request.setName("Dinner");
        request.setAmount(50.0);
        request.setPaidByUserId(null);
        request.setExpenseSplits(new ArrayList<>());

        Trip trip = new Trip();
        trip.setTripId(tripId);

        Trip otherTrip = new Trip();
        otherTrip.setTripId(2L);

        Expense expense = new Expense();
        expense.setExpenseId(expenseId);
        expense.setTrip(otherTrip);

        when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                expenseService.updateExpense(tripId, expenseId, request));

        assertEquals("Expense does not belong to trip", ex.getMessage());
    }

    @Test
    void testUpdateExpenseClearsOldSplits() {
        ExpenseSplit oldSplit = new ExpenseSplit();
        oldSplit.setExpense(expense);
        expense.setExpenseSplits(new ArrayList<>(List.of(oldSplit)));

        ExpenseRequest request = new ExpenseRequest();
        request.setName("Updated Dinner");
        request.setAmount(60.0);
        request.setPaidByUserId(10L);
        request.setExpenseSplits(new ArrayList<>());

        expense.setTrip(trip);

        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(expenseRepository.findById(100L)).thenReturn(Optional.of(expense));
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(i -> i.getArgument(0));

        ExpenseDTO dto = expenseService.updateExpense(1L, 100L, request);

        assertTrue(expense.getExpenseSplits().isEmpty(), "Old splits should be cleared");
    }
}
