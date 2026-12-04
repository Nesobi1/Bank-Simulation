package State;

import com.sun.tools.javac.Main;

public class CorrectPinState implements Main.ATMState {
    private final Main.ATM atm;

    public CorrectPinState(Main.ATM atm){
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
        System.out.println("PIN already verified");
    }

    @Override
    public void selectTransaction(Main.TransactionType type, int amount){
        Main.Transaction t = switch (type) {
            case WITHDRAW -> new Main.WithdrawCommand(atm.getAccount(), atm.getDispenser(),  amount);
            case DEPOSIT  -> new Main.DepositCommand(atm.getAccount(), amount);
            case BALANCE  -> new Main.BalanceInquiryCommand(atm.getAccount());
            case HISTORY  -> { atm.printHistory(); yield null; }
        };
        if (t != null) atm.getProcessor().execute(t);
    }



    @Override
    public String getDescription(){
        return "PIN Verified State";
    }
}
