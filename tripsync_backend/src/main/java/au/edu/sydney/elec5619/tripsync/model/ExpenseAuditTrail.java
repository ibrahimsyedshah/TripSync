package au.edu.sydney.elec5619.tripsync.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "expense_audit_trail")
@Getter
@Setter
public class ExpenseAuditTrail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long auditId; // primary key

    @ManyToOne
    @JoinColumn(name = "expense_id")
    private Expense expense; // associated expense, foreign key to Expense

    @Column(length = 20)
    private String action; // action performed (e.g., "updated", "inserted", "deleted")

    @Column(length = 100)
    private String changedBy; // user who made the change

    @Column
    private Double oldValue; // previous amount

    @Column
    private Double newValue; // new amount

    @Column
    private LocalDateTime timestamp = LocalDateTime.now(); // time the action was performed
}
