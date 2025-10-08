package au.edu.sydney.elec5619.tripsync.DTO;

public class ExpenseRequest {
    private String name;
    private Double amount;
    private boolean isPaid;

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public boolean getIsPaid() { return isPaid; }
    public void setIsPaid(boolean isPaid) { this.isPaid = isPaid; }
}
