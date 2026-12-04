package Account;

public interface Account{

    String getAccountNumber();
    int getBalance();
    void withdraw(int amount);
    void deposit(int amount);
    void reverseWithdrawal(int amount);
    void reverseDeposit(int amount);
}
