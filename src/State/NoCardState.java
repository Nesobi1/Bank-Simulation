package State;

import com.sun.tools.javac.Main;

public class NoCardState implements Main.ATMState {
    private final Main.ATM atm;

    public NoCardState(Main.ATM atm){
        this.atm = atm;
    }

    @Override
    public void insertCard(Main.Card card){
        if(atm.getBank().isCardBlocked(card)){
            System.out.println("Given card was blocked by your bank");
            return;
        }
        if (!atm.getBank().hasAccount(card)) {
            System.out.println("This card is not linked to an account");
            return;
        }

        atm.setCard(card);
        atm.setState(new Main.CardInsertedState(atm));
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
    public void selectTransaction(Main.TransactionType transaction, int amount){
        System.out.println("No card is inserted");
    }

    @Override
    public String getDescription(){
        return "No Card State";
    }
}
