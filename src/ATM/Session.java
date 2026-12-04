package ATM;

import Bank.Card;

public class Session{
    private final Card card;
    private boolean active;
    private int withdrawnThisSession;

    public Session(Card card){
        this.card = card;
        this.active = true;
        this.withdrawnThisSession = 0;
    }

    public boolean isActive(){
        return active;
    }

    public void invalidate(){
        active = false;
    }

    public int getWithdrawnThisSession(){
        return withdrawnThisSession;
    }

    public void addWithdrawnThisSession(int amount){
        withdrawnThisSession += amount;
    }

    public Card getCard(){
        return card;
    }
}
