package au.edu.sydney.elec5619.tripsync.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    @ManyToOne
    @JoinColumn(name = "paid_by_user_id")
    private User paidBy;

    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExpenseSplit> expenseSplits = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "trip_id")
    private Trip trip; // associated trip, foreign key to Trip

    @Column
    private LocalDateTime timestamp = LocalDateTime.now(); // time the expense was created
}
