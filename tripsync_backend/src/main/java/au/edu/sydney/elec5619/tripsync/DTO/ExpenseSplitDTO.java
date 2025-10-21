package au.edu.sydney.elec5619.tripsync.DTO;

public class ExpenseSplitDTO {
    private Long userId;
    private Double amount;

    public ExpenseSplitDTO(Long userId, Double amount) {
        this.userId = userId;
        this.amount = amount;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
}
