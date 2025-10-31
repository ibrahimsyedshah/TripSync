package au.edu.sydney.elec5619.tripsync.DTO;

import java.util.List;

public class ExpenseRequest {
    private String name;
    private Double amount;
    private Long paidByUserId;
    private List<ExpenseSplitDTO> expenseSplits;

    public ExpenseRequest() {}

    // Getters and setters

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Long getPaidByUserId() { return paidByUserId; }
    public void setPaidByUserId(Long paidByUserId) { this.paidByUserId = paidByUserId; }

    public List<ExpenseSplitDTO> getExpenseSplits() { return expenseSplits; }
    public void setExpenseSplits(List<ExpenseSplitDTO> expenseSplits) { this.expenseSplits = expenseSplits; }

}
