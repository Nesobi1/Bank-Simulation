package State;

import ATM.ATM;
import Bank.Card;
import Transaction.TransactionType;

public class NoCardState implements ATMState{
    private final ATM atm;

    public NoCardState(ATM atm){
        this.atm = atm;
    }

    @Override
    public void insertCard(Card card){
        atm.acceptCard(card);
    }

    @Override
    public void ejectCard(){
        System.out.println("No card is inserted");
    }

    @Override
    public void enterPin(String pin){
        System.out.println("No card is inserted");
    }

    @Override
    public void selectTransaction(TransactionType transaction, int amount){
        System.out.println("No card is inserted");
    }

    @Override
    public String getDescription(){
        return "No Card State";
    }
}
