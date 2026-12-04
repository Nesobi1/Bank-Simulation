package Bank;

import Account.Account;
import com.sun.tools.javac.Main;

public interface Bank{
    Account getAccount(Main.Card card, Main.Session session);
    void registerCard(Main.Card card, String pin);
    void registerAccount(Main.Card card, Account account);
    boolean verifyPin(Main.Card card, String pin);
    boolean isCardBlocked(Main.Card card);
    void blockCard(Main.Card card);
    boolean hasAccount(Main.Card card);
}
