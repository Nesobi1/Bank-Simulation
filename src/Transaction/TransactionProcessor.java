package Transaction;

import com.sun.tools.javac.Main;

import java.util.ArrayList;
import java.util.List;

public class TransactionProcessor {
    private final List<Main.Transaction> history = new ArrayList<>();

    public void execute(Main.Transaction t) {
        try {
            t.execute();
            history.add(t);
            System.out.println("Done: " + t.getDescription());
        } catch (RuntimeException e) {
            System.out.println("Failed: " + t.getDescription() + " (" + e.getMessage() + ")");
        }
    }

    public List<Main.Transaction> getHistory() { return history; }
}
