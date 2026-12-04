package Transaction;

import Account.Account;
import com.sun.tools.javac.Main;

public class DepositCommand implements Main.Transaction {
    private final Account account;
    private final int amount;
    private boolean executed;

    public DepositCommand(Account account, int amount){
        this.account = account;
        this.amount = amount;
        this.executed = false;
    }

    @Override
    public void execute(){
        account.deposit(amount);
        executed = true;
    }

    @Override
    public void undo() {
        if (executed) {
            account.reverseDeposit(amount);
            executed = false;
        }
    }

    @Override
    public String getAccountNumber() {
        return account.getAccountNumber();
    }

    @Override
    public String getDescription(){
        return "Deposited " + amount;
    }
}
