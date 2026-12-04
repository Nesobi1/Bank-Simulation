package State;

import ATM.ATM;
import Bank.Card;
import Transaction.BalanceInquiryCommand;
import Transaction.DepositCommand;
import Transaction.Transaction;
import Transaction.TransactionType;
import Transaction.WithdrawCommand;

public class CorrectPinState implements ATMState {
    private final ATM atm;

    public CorrectPinState(ATM atm){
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
        System.out.println("PIN already verified");
    }

    @Override
    public void selectTransaction(TransactionType type, int amount){
        Transaction t = switch (type) {
            case WITHDRAW -> new WithdrawCommand(atm.getAccount(), atm.getDispenser(),  amount);
            case DEPOSIT  -> new DepositCommand(atm.getAccount(), amount);
            case BALANCE  -> new BalanceInquiryCommand(atm.getAccount());
            case HISTORY  -> { atm.printHistory(); yield null; }
        };
        if (t != null) atm.getProcessor().execute(t);
    }



    @Override
    public String getDescription(){
        return "PIN Verified State";
    }
}
