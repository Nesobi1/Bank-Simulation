package State;

import com.sun.tools.javac.Main;

public interface ATMState{
    void insertCard(Main.Card card);
    void ejectCard();
    void enterPin(String pin);
    void selectTransaction(Main.TransactionType transaction, int amount);
    String getDescription();
}
