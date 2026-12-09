package State;

import ATM.ATM;
import Bank.Card;
import Transaction.TransactionType;

public class CardInsertedState implements ATMState{
    private final ATM atm;

    public CardInsertedState(ATM atm){
        this.atm = atm;
    }

    @Override
    public void insertCard(Card card){
        System.out.println("Card was already inserted");
    }

    @Override
    public void ejectCard(){
        atm.finishCardSession();
        System.out.println("Card is successfully ejected");
    }

    @Override
    public void enterPin(String pin){
        atm.authenticateCard(pin);
    }

    @Override
    public void selectTransaction(TransactionType transaction, int amount){
        System.out.println("PIN not verified");
    }

    @Override
    public String getDescription(){
        return "Card Inserted State";
    }
}
