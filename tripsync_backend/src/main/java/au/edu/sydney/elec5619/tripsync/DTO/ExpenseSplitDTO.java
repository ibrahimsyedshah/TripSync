package au.edu.sydney.elec5619.tripsync.DTO;

public class ExpenseSplitDTO {
    private Long userId;
    private Double amount;
    private Boolean included;

    public ExpenseSplitDTO() {}

    public ExpenseSplitDTO(Long userId, Double amount, Boolean included) {
        this.userId = userId;
        this.amount = amount;
        this.included = included;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Boolean getIncluded() { return included; }
    public void setIncluded(Boolean included) { this.included = included; }
}
