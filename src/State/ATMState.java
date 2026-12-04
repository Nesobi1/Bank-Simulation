package State;

import Bank.Card;
import Transaction.TransactionType;

public interface ATMState{
    void insertCard(Card card);
    void ejectCard();
    void enterPin(String pin);
    void selectTransaction(TransactionType transaction, int amount);
    String getDescription();
}
