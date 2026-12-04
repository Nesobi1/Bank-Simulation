package Bank;

import ATM.Session;
import Account.Account;

public interface Bank{
    Account getAccount(Card card, Session session);
    void registerCard(Card card, String pin);
    void registerAccount(Card card, Account account);
    boolean verifyPin(Card card, String pin);
    boolean isCardBlocked(Card card);
    void blockCard(Card card);
    boolean hasAccount(Card card);
}
