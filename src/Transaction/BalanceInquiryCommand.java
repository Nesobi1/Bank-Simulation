package Transaction;

import Account.Account;
import com.sun.tools.javac.Main;

public class BalanceInquiryCommand implements Main.Transaction {
    private final Account account;

    public BalanceInquiryCommand(Account account){
        this.account = account;
    }

    @Override
    public void execute(){
        System.out.println("Account balance: " + account.getBalance());
    }

    @Override
    public void undo(){}


    @Override
    public String getAccountNumber() {
        return account.getAccountNumber();
    }

    @Override
    public String getDescription(){
        return "Checked balance";
    }
}