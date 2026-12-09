package ATM;

import Account.Account;
import Bank.Bank;
import Bank.Card;
import Dispenser.CashDispenser;
import State.ATMState;
import State.CardInsertedState;
import State.CorrectPinState;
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
    public Card getCard(){
        return currentCard;
    }
    public TransactionProcessor getProcessor(){
        return processor;
    }
    public CashDispenser getDispenser() {
        return dispenser;
    }



    public void insertCard(Card currentCard){
        state.insertCard(currentCard);
    }

    public void ejectCard(){
        state.ejectCard();
    }

    public void selectTransaction(TransactionType type, int amount) {
        state.selectTransaction(type, amount);
    }

    public void enterPin(String pin){
        state.enterPin(pin);
    }

    public void acceptCard(Card card) {
        if (currentCard != null) {
            System.out.println("Card was already inserted");
            return;
        }
        if (assignedBank.isCardBlocked(card)) {
            System.out.println("Given card was blocked by your bank");
            return;
        }
        if (!assignedBank.hasAccount(card)) {
            System.out.println("This card is not linked to an account");
            return;
        }

        currentCard = card;
        state = new CardInsertedState(this);
        System.out.println("Card has been successfully inserted");
    }

    public void authenticateCard(String pin) {
        if (currentCard == null) {
            System.out.println("No card is inserted");
            return;
        }
        if (isAuthenticated()) {
            System.out.println("PIN already verified");
            return;
        }
        if (!assignedBank.verifyPin(currentCard, pin)) {
            pinAttempts++;
            int attemptsLeft = MAX_PIN_ATTEMPTS - pinAttempts;
            if (attemptsLeft > 0) {
                System.out.println("PIN was not correct, Attempts left " + attemptsLeft);
            } else {
                assignedBank.blockCard(currentCard);
                finishCardSession();
                System.out.println("Too many wrong attempts, card blocked, contact your bank");
            }
            return;
        }

        Session newSession = new Session(currentCard);
        Account newAccount = assignedBank.getAccount(currentCard, newSession);
        session = newSession;
        account = newAccount;
        pinAttempts = 0;
        state = new CorrectPinState(this);
        System.out.println("PIN is successfully verified");
    }

    public void finishCardSession() {
        if (session != null) {
            session.invalidate();
        }
        session = null;
        account = null;
        currentCard = null;
        pinAttempts = 0;
        state = new NoCardState(this);
    }

    public boolean isAuthenticated(){
        return session != null && session.isActive();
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
