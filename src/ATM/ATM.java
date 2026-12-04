package ATM;

import Account.Account;
import com.sun.tools.javac.Main;

public class ATM{
    private Main.ATMState state;
    private Main.Card currentCard;
    private final Main.Bank assignedBank;
    private Account account;
    private Main.Session session;
    private int pinAttempts;

    private final Main.CashDispenser dispenser;
    private final Main.TransactionProcessor processor;
    private static final int MAX_PIN_ATTEMPTS = 3;

    public ATM(Main.Bank assignedBank){
        this.assignedBank = assignedBank;
        this.state = new Main.NoCardState(this);
        processor = new Main.TransactionProcessor();

        dispenser = new Main.CashDispenser(200, 10);
        dispenser.setNext(new Main.CashDispenser(100, 10))
                .setNext(new Main.CashDispenser(50, 10))
                .setNext(new Main.CashDispenser(20, 10))
                .setNext(new Main.CashDispenser(10, 10))
                .setNext(new Main.CashDispenser(5, 10))
                .setNext(new Main.CashDispenser(1, 20));
    }



    public Account getAccount(){
        return account;
    }
    public Main.Bank getBank(){
        return assignedBank;
    }
    public Main.Card getCard(){
        return currentCard;
    }
    public int getPinAttempts(){
        return pinAttempts;
    }
    public int getMaxPinAttempts(){
        return MAX_PIN_ATTEMPTS;
    }
    public Main.TransactionProcessor getProcessor(){
        return processor;
    }
    public Main.CashDispenser getDispenser() {
        return dispenser;
    }



    public void setState(Main.ATMState state){
        this.state = state;
    }

    public void setCard(Main.Card card){
        this.currentCard = card;
    }

    public void insertCard(Main.Card currentCard){
        state.insertCard(currentCard);
    }

    public void ejectCard(){
        state.ejectCard();
    }

    public boolean checkPin(String pin){
        return assignedBank.verifyPin(currentCard, pin);
    }

    public void selectTransaction(Main.TransactionType type, int amount) {
        state.selectTransaction(type, amount);
    }

    public void resetAttempts(){
        this.pinAttempts = 0;
    }

    public void incrementAttempts(){
        this.pinAttempts++;
    }


    public void enterPin(String pin){
        state.enterPin(pin);
    }

    public void startSession(){
        session = new Main.Session(currentCard);
        account = assignedBank.getAccount(currentCard, session);
    }

    public void endSession(){
        if(session != null){
            session.invalidate();
        }
        session = null;
        account = null;
        setCard(null);
        resetAttempts();
    }

    public boolean isAuthenticated(){
        return session != null;
    }

    public void printHistory() {
        String accNum = account.getAccountNumber();
        System.out.println("--- Transaction history for " + accNum + " ---");
        boolean any = false;
        for (Main.Transaction t : processor.getHistory()) {
            if (t.getAccountNumber().equals(accNum)) {
                System.out.println("  " + t.getDescription());
                any = true;
            }
        }
        if (!any) System.out.println("  No transactions yet");
    }


}
