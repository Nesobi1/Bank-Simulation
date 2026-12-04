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
        atm.endSession();
        atm.setState(new NoCardState(atm));
        System.out.println("Card is successfully ejected");
    }

    @Override
    public void enterPin(String pin){
        if(atm.checkPin(pin)){
            atm.resetAttempts();
            atm.startSession();
            atm.setState(new CorrectPinState(atm));
            System.out.println("PIN is successfully verified");
        }else{
            atm.incrementAttempts();
            if(atm.getPinAttempts() < atm.getMaxPinAttempts()){
                System.out.println("PIN was not correct, Attempts left " + (atm.getMaxPinAttempts() - atm.getPinAttempts()));
            }else{
                System.out.println("Too many wrong attempts, card blocked, contact your bank");
                atm.getBank().blockCard(atm.getCard());
                atm.endSession();
                atm.setState(new NoCardState(atm));
            }
        }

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
