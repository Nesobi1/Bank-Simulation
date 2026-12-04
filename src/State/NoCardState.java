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
        if(atm.getBank().isCardBlocked(card)){
            System.out.println("Given card was blocked by your bank");
            return;
        }
        if (!atm.getBank().hasAccount(card)) {
            System.out.println("This card is not linked to an account");
            return;
        }

        atm.setCard(card);
        atm.setState(new CardInsertedState(atm));
        System.out.println("Card has been successfully inserted");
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
