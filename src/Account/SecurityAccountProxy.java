package Account;

import com.sun.tools.javac.Main;

public class SecurityAccountProxy implements Account{
    private static final int SESSION_WITHDRAW_LIMIT = 2000;

    private final Account realAccount;
    private final Main.Session session;

    public SecurityAccountProxy(Main.Session session, Account realAccount){
        this.session = session;
        this.realAccount = realAccount;
    }

    private void checkAccess(String action){
        if(!session.isActive()){
            throw new SecurityException("Access Denied: session has ended");
        }
        System.out.println("AUDIT: " + action + " on account " + realAccount.getAccountNumber());
    }

    @Override
    public String getAccountNumber(){
        return realAccount.getAccountNumber();
    }
    @Override
    public int getBalance(){
        checkAccess("Balance inquiry");
        return realAccount.getBalance();
    }
    @Override
    public void withdraw(int amount){
        checkAccess("Withdraw " + amount);
        if(session.getWithdrawnThisSession() + amount > SESSION_WITHDRAW_LIMIT){
            throw new IllegalStateException("Withdrawal limit exceeded for this session");
        }
        realAccount.withdraw(amount);
        session.addWithdrawnThisSession(amount);
    }

    @Override
    public void deposit(int amount){
        checkAccess("Deposit " + amount);
        realAccount.deposit(amount);
    }

    @Override
    public void reverseWithdrawal(int amount) {
        checkAccess("Reverse withdrawal " + amount);
        realAccount.reverseWithdrawal(amount);
        session.addWithdrawnThisSession(-amount);
    }

    @Override
    public void reverseDeposit(int amount) {
        checkAccess("Reverse deposit " + amount);
        realAccount.reverseDeposit(amount);
    }

}
