package entities;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Chimera {
    /*
    Summary:
    The final boss: three Monsters that fight as one (Head, Upper body, Lower body).
    Chimera only keeps the parts and the order they attack in. It never prints
    anything and never does damage: ChimeraBattle runs the fight, the same way Battle does.

    A part at 0 HP is destroyed: it can't be attacked or edited, it is skipped when
    the Chimera picks who attacks, and its abilities stop (ChimeraBattle only runs
    start-of-turn effects for living parts).

    The attack order is a fixed rotation (nothing is random, BR-6): after a part attacks,
    the next living part in the order HEAD, UPPER_BODY, LOWER_BODY goes next.

    The Chimera is defeated when every part is destroyed.
     */
    private final Map<ChimeraPart, Monster> parts = new EnumMap<>(ChimeraPart.class);
    private ChimeraPart lastAttacker = null; // null until the first attack

    public Chimera(Monster head, Monster upperBody, Monster lowerBody) {
        if (head == null || upperBody == null || lowerBody == null) {
            throw new IllegalArgumentException("The Chimera needs a head, an upper body and a lower body");
        }
        parts.put(ChimeraPart.HEAD, head);
        parts.put(ChimeraPart.UPPER_BODY, upperBody);
        parts.put(ChimeraPart.LOWER_BODY, lowerBody);
    }

    public Monster getPart(ChimeraPart part) {
        return parts.get(part);
    }

    // Swaps in a different monster for a part (a glitch wraps the part in a GlitchDecorator)
    public void replacePart(ChimeraPart part, Monster monster) {
        if (monster == null) {
            throw new IllegalArgumentException("A part can't be null");
        }
        parts.put(part, monster);
    }

    public boolean isAlive(ChimeraPart part) {
        return parts.get(part).isAlive();
    }

    // The living parts, in attack order
    public List<ChimeraPart> aliveParts() {
        List<ChimeraPart> alive = new ArrayList<>();
        for (ChimeraPart part : ChimeraPart.values()) {
            if (isAlive(part)) {
                alive.add(part);
            }
        }
        return alive;
    }

    public boolean isDefeated() {
        return aliveParts().isEmpty();
    }

    // The first living part in order, or null if it is defeated
    public ChimeraPart firstAlive() {
        List<ChimeraPart> alive = aliveParts();
        return alive.isEmpty() ? null : alive.get(0);
    }

    // The part that attacks next: the next living part after the last attacker. Null if defeated.
    public ChimeraPart nextAttacker() {
        ChimeraPart[] order = ChimeraPart.values();
        int start = lastAttacker == null ? 0 : lastAttacker.ordinal() + 1;
        for (int i = 0; i < order.length; i++) {
            ChimeraPart candidate = order[(start + i) % order.length];
            if (isAlive(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    // Remembers who attacked, so the rotation moves on
    public void recordAttack(ChimeraPart part) {
        lastAttacker = part;
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        for (ChimeraPart part : ChimeraPart.values()) {
            Monster monster = parts.get(part);
            text.append(part.getLabel()).append(": ").append(monster.getVariant().getName())
                .append(" ").append(monster.getHealthPoints()).append("/").append(monster.getMaxHealthPoints())
                .append(" HP, ATK ").append(monster.getAttackPoints()).append("\n");
        }
        return text.toString();
    }
}