package au.edu.sydney.elec5619.tripsync.DTO;

import java.util.List;

public class ExpenseDTO {
    private Long expenseId;
    private String name;
    private Double amount;
    private Long paidByUserId;
    private List<ExpenseSplitDTO> expenseSplits;

    public ExpenseDTO() {}

    public ExpenseDTO(Long expenseId, String name, Double amount, Long paidByUserId, List<ExpenseSplitDTO> expenseSplits) {
        this.expenseId = expenseId;
        this.name = name;
        this.amount = amount;
        this.paidByUserId = paidByUserId;
        this.expenseSplits = expenseSplits;
    }

    public Long getExpenseId() { return expenseId; }
    public void setExpenseId(Long expenseId) { this.expenseId = expenseId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Long getPaidByUserId() { return paidByUserId; }
    public void setPaidByUserId(Long paidByUserId) { this.paidByUserId = paidByUserId; }

    public List<ExpenseSplitDTO> getExpenseSplits() { return expenseSplits; }
    public void setExpenseSplits(List<ExpenseSplitDTO> expenseSplits) { this.expenseSplits = expenseSplits; }
}
