package battle.events;

import entities.Monster;
import entities.Player;
import java.util.ArrayList;
import java.util.List;
import entities.ChimeraPart;

public final class BattleEvents {
    /*
    Summary:
    Tells every BattleListener what happened in a fight (Observer).
    Battle and EditRules report through this one object, so neither of them
    loops over the listeners or knows who is listening (the console runner, the GUI).

    Only Battle uses this class. It's public only because Battle sits in the parent package
    (Java has no "parent package only" access). Outside battle/, add listeners with Battle.addListener.
     */
    private final List<BattleListener> listeners = new ArrayList<>();

    public void add(BattleListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener can't be null");
        }
        listeners.add(listener);
    }

    public void monsterChanged(Monster monster) {
        for (BattleListener listener : listeners) {
            listener.onMonsterChanged(monster);
        }
    }

        public void partChanged(ChimeraPart part, Monster monster) {
        for (BattleListener listener : listeners) {
            listener.onPartChanged(part, monster);
        }
    }

    public void playerChanged(Player player) {
        for (BattleListener listener : listeners) {
            listener.onPlayerChanged(player);
        }
    }

    public void message(String text) {
        for (BattleListener listener : listeners) {
            listener.onMessage(text);
        }
    }

    public void warning(String reason) {
        for (BattleListener listener : listeners) {
            listener.onWarning(reason);
        }
    }

    public void battleEnded(BattleResult result) {
        for (BattleListener listener : listeners) {
            listener.onBattleEnded(result);
        }
    }
}
