package ATM;

import Account.Account;
import Bank.Bank;
import Bank.Card;
import Dispenser.CashDispenser;
import State.ATMState;
import State.NoCardState;
import Transaction.Transaction;
import Transaction.TransactionProcessor;
import Transaction.TransactionType;

public class ATM{
    private ATMState state;
    private Card currentCard;
    private final Bank assignedBank;
    private Account account;
    private Session session;
    private int pinAttempts;

    private final CashDispenser dispenser;
    private final TransactionProcessor processor;
    private static final int MAX_PIN_ATTEMPTS = 3;

    public ATM(Bank assignedBank){
        this.assignedBank = assignedBank;
        this.state = new NoCardState(this);
        processor = new TransactionProcessor();

        dispenser = new CashDispenser(200, 10);
        dispenser.setNext(new CashDispenser(100, 10))
                .setNext(new CashDispenser(50, 10))
                .setNext(new CashDispenser(20, 10))
                .setNext(new CashDispenser(10, 10))
                .setNext(new CashDispenser(5, 10))
                .setNext(new CashDispenser(1, 20));
    }



    public Account getAccount(){
        return account;
    }
    public Bank getBank(){
        return assignedBank;
    }
    public Card getCard(){
        return currentCard;
    }
    public int getPinAttempts(){
        return pinAttempts;
    }
    public int getMaxPinAttempts(){
        return MAX_PIN_ATTEMPTS;
    }
    public TransactionProcessor getProcessor(){
        return processor;
    }
    public CashDispenser getDispenser() {
        return dispenser;
    }



    public void setState(ATMState state){
        this.state = state;
    }

    public void setCard(Card card){
        this.currentCard = card;
    }

    public void insertCard(Card currentCard){
        state.insertCard(currentCard);
    }

    public void ejectCard(){
        state.ejectCard();
    }

    public boolean checkPin(String pin){
        return assignedBank.verifyPin(currentCard, pin);
    }

    public void selectTransaction(TransactionType type, int amount) {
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
        session = new Session(currentCard);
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
        for (Transaction t : processor.getHistory()) {
            if (t.getAccountNumber().equals(accNum)) {
                System.out.println("  " + t.getDescription());
                any = true;
            }
        }
        if (!any) System.out.println("  No transactions yet");
    }


}
