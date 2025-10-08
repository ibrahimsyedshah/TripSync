package au.edu.sydney.elec5619.tripsync.DTO;

public class ExpenseDTO {
    private Long expenseId;
    private String name;
    private Double amount;
    private boolean isPaid;

    public ExpenseDTO(Long expenseId, String name, Double amount, boolean isPaid) {
        this.expenseId = expenseId;
        this.name = name;
        this.amount = amount;
        this.isPaid = isPaid;
    }

    public Long getExpenseId() { return expenseId; }
    public void setExpenseId(Long expenseId) { this.expenseId = expenseId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public boolean getIsPaid() { return isPaid; }
    public void setIsPaid(boolean isPaid) { this.isPaid = isPaid; }
}
