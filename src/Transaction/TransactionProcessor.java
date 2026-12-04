package Transaction;

import java.util.ArrayList;
import java.util.List;

public class TransactionProcessor {
    private final List<Transaction> history = new ArrayList<>();

    public void execute(Transaction t) {
        try {
            t.execute();
            history.add(t);
            System.out.println("Done: " + t.getDescription());
        } catch (RuntimeException e) {
            System.out.println("Failed: " + t.getDescription() + " (" + e.getMessage() + ")");
        }
    }

    public List<Transaction> getHistory() { return history; }
}
