package Account;

public class BankAccount implements Account{
    private final String accountNumber;
    private int balance;

    public BankAccount(String accountNumber, int initialBalance){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    @Override
    public String getAccountNumber(){
        return accountNumber;
    }
    @Override
    public int getBalance(){
        return balance;
    }

    @Override
    public void withdraw(int amount){
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (amount > balance) throw new IllegalStateException("Insufficient funds");
        balance -= amount;
    }

    @Override
    public void deposit(int amount){
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        try {
            balance = Math.addExact(balance, amount);
        } catch (ArithmeticException e) {
            throw new IllegalStateException("Deposit exceeds the maximum account balance", e);
        }
    }

    @Override
    public void reverseWithdrawal(int amount){
        deposit(amount);
    }

    @Override
    public void reverseDeposit(int amount) {
        withdraw(amount);
    }

}
