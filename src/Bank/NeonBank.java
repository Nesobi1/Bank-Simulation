package Bank;

import ATM.Session;
import Account.Account;
import Account.SecurityAccountProxy;

import java.util.HashMap;
import java.util.Map;

public class NeonBank implements Bank{
    private final Map<String, String> cardPinMap;
    private final Map<String, Boolean> cardBlockMap;
    private final Map<String, String> cardAccountNumberMap;
    private final Map<String, Account> numberAccountMap;

    public NeonBank(){
        this.cardPinMap = new HashMap<>();
        this.cardBlockMap = new HashMap<>();
        this.cardAccountNumberMap = new HashMap<>();
        this.numberAccountMap = new HashMap<>();
    }

    @Override
    public Account getAccount(Card card, Session session){
        Account realAccount = numberAccountMap.get(cardAccountNumberMap.get(card.getCardNumber()));
        if (realAccount == null) {
            throw new IllegalStateException("No account linked to this card");
        }
        return new SecurityAccountProxy(session, realAccount);
    }

    @Override
    public void registerCard(Card card, String pin){
        cardPinMap.put(card.getCardNumber(), pin);
    }

    @Override
    public void blockCard(Card card){
        cardBlockMap.put(card.getCardNumber(), true);
    }

    @Override
    public boolean isCardBlocked(Card card){
        return cardBlockMap.getOrDefault(card.getCardNumber(), false);
    }

    @Override
    public boolean verifyPin(Card card, String pin){
        if(cardPinMap.get(card.getCardNumber()) == null){
            return false;
        }
        return cardPinMap.get(card.getCardNumber()).equals(pin);
    }

    @Override
    public void registerAccount(Card card, Account account){
        String cardNum = card.getCardNumber();
        String accountNum = account.getAccountNumber();
        cardAccountNumberMap.put(cardNum, accountNum);
        numberAccountMap.put(accountNum, account);
    }

    @Override
    public boolean hasAccount(Card card){
        return cardAccountNumberMap.get(card.getCardNumber()) != null;
    }



}
