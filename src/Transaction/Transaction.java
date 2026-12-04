package Transaction;

public interface Transaction{
    void execute();
    void undo();
    String getDescription();
    String getAccountNumber();
}
