package Transaction;

import Account.Account;
import Dispenser.CashDispenser;

import java.util.HashMap;
import java.util.Map;

public class WithdrawCommand implements Transaction{
    private final Account account;
    private final int amount;
    private boolean executed;
    private final CashDispenser dispenser;

    public WithdrawCommand(Account account, CashDispenser dispenser, int amount){
        this.account = account;
        this.amount = amount;
        this.executed = false;
        this.dispenser = dispenser;
    }

    @Override
    public void execute(){
        account.withdraw(amount);
        executed = true;

        Map<Integer, Integer> plan = new HashMap<>();
        if (!dispenser.plan(amount, plan)) {
            undo();
            throw new IllegalStateException("ATM cannot dispense this amount, account not charged");
        }
        dispenser.dispense(plan);
    }

    @Override
    public void undo() {
        if (executed) {
            account.reverseWithdrawal(amount);
            executed = false;
        }
    }

    @Override
    public String getAccountNumber() {
        return account.getAccountNumber();
    }

    @Override
    public String getDescription(){
        return "Withdrawn " + amount;
    }
}
