package ATM;

import com.sun.tools.javac.Main;

public class Session{
    private final Main.Card card;
    private boolean active;
    private int withdrawnThisSession;

    public Session(Main.Card card){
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

    public Main.Card getCard(){
        return card;
    }
}
