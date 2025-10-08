package au.edu.sydney.elec5619.tripsync.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "expenses")
@Getter
@Setter
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long expenseId; // primary key

    @Column
    private String name; // name of expense

    @Column
    private Double amount; // expense amount

    @Column
    private Boolean isPaid; // paid status (e.g., true = "paid", false = "unpaid")

    @ManyToOne
    @JoinColumn(name = "trip_id")
    private Trip trip; // associated trip, foreign key to Trip

    @Column
    private LocalDateTime timestamp = LocalDateTime.now(); // time the expense was created
}
