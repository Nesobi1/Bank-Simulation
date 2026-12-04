package Dispenser;

import com.sun.tools.javac.Main;

import java.util.Map;

public class CashDispenser {
    private final int denomination;
    private int count;
    private Main.CashDispenser next;

    public CashDispenser(int denomination, int count) {
        this.denomination = denomination;
        this.count = count;
    }

    public Main.CashDispenser setNext(Main.CashDispenser next) {
        this.next = next;
        return next;
    }


    public boolean plan(int amount, Map<Integer, Integer> plan) {
        if (amount == 0) return true;
        if(getTotalCash() < amount) return false;
        int max = Math.min(amount / denomination, count);
        for (int use = max; use >= 0; use--) {
            int rest = amount - use * denomination;
            if (rest == 0 || (next != null && next.plan(rest, plan))) {
                if (use > 0) plan.put(denomination, use);
                return true;
            }
        }
        return false;
    }

    public void dispense(Map<Integer, Integer> plan) {
        int use = plan.getOrDefault(denomination, 0);
        if (use > 0) {
            count -= use;
            System.out.println("Dispensing " + use + " x " + denomination);
        }
        if (next != null) next.dispense(plan);
    }

    public int getTotalCash() {
        return denomination * count + (next == null ? 0 : next.getTotalCash());
    }
}
