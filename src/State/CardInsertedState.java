package State;

import com.sun.tools.javac.Main;

public class CardInsertedState implements Main.ATMState {
    private final Main.ATM atm;

    public CardInsertedState(Main.ATM atm){
        this.atm = atm;
    }

    @Override
    public void insertCard(Main.Card card){
        System.out.println("Card was already inserted");
    }

    @Override
    public void ejectCard(){
        atm.endSession();
        atm.setState(new Main.NoCardState(atm));
        System.out.println("Card is successfully ejected");
    }

    @Override
    public void enterPin(String pin){
        if(atm.checkPin(pin)){
            atm.resetAttempts();
            atm.startSession();
            atm.setState(new Main.CorrectPinState(atm));
            System.out.println("PIN is successfully verified");
        }else{
            atm.incrementAttempts();
            if(atm.getPinAttempts() < atm.getMaxPinAttempts()){
                System.out.println("PIN was not correct, Attempts left " + (atm.getMaxPinAttempts() - atm.getPinAttempts()));
            }else{
                System.out.println("Too many wrong attempts, card blocked, contact your bank");
                atm.getBank().blockCard(atm.getCard());
                atm.endSession();
                atm.setState(new Main.NoCardState(atm));
            }
        }

    }

    @Override
    public void selectTransaction(Main.TransactionType transaction, int amount){
        System.out.println("PIN not verified");
    }

    @Override
    public String getDescription(){
        return "Card Inserted State";
    }
}
