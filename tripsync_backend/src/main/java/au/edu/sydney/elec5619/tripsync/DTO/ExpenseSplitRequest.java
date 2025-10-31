package au.edu.sydney.elec5619.tripsync.DTO;

public class ExpenseSplitRequest {
    private Long userId;
    private Double amount;
    private Boolean included;

    public ExpenseSplitRequest() {}

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Boolean getIncluded() { return included; }
    public void setIncluded(Boolean included) { this.included = included; }
}
