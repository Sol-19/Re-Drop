package console;

import abilities.Ability;
import abilities.AbilityFactory;
import abilities.Buff;
import battle.Battle;
import battle.edits.EditResult;
import battle.encounters.Encounter;
import battle.encounters.Encounters;
import battle.events.BattleResult;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import items.weapons.Dagger;
import items.weapons.EarthHammer;
import items.weapons.WaterBow;
import items.weapons.Weapon;
import items.weapons.WindGauntlet;
import variants.Element;
import variants.Variant;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleGame {
    /*
    Summary:
    Plays the fights of Acts 1 and 2 in the terminal (roadmap B5): E1 to E4 in order,
    with each chest's reward in between, and a retry after a loss.
    Weapons are equipped only between fights, before the next one starts (BR-12).

    It's the console's View and Controller: it reads the player's choices, calls Battle,
    and shows the state. Every rule lives in Battle; this class only asks and prints.
    The JavaFX screens (roadmap C) will do the same job with buttons.
     */
    private static final int OMNIS_CODE_BLOCKS = 1; // Omnis's gift before E1
    private static final List<Encounter> FIGHTS = Encounters.ACTS_1_AND_2;
    private static final Chest[] CHESTS = {         // opened after each fight (battle-rules §9)
        new Chest(new EarthHammer(), 3),
        new Chest(new WaterBow(), 2),
        new Chest(new WindGauntlet(), 3),
        new Chest(null, 3)                          // E4's chest: Code Blocks only ("MALAS!")
    };

    private final Scanner input;
    private final Player player = Player.getInstance();

    public ConsoleGame(Scanner input) {
        if (input == null) {
            throw new IllegalArgumentException("The console game needs a Scanner");
        }
        this.input = input;
    }

    public void play() {
        try {
            checkStartingElements();
            System.out.println("=== Re:Drop (console) ===");
            int start = askNumber("Start at which fight? (1-" + FIGHTS.size() + ")", 1, FIGHTS.size());
            player.addCodeBlocks(OMNIS_CODE_BLOCKS);
            for (int i = 0; i < start - 1; i++) {
                openChest(CHESTS[i]); // skipping ahead still gives the earlier rewards
            }
            for (int i = start - 1; i < FIGHTS.size(); i++) {
                chooseWeapon();
                if (!fight(FIGHTS.get(i))) {
                    System.out.println("You quit. Thanks for playing!");
                    return;
                }
                openChest(CHESTS[i]);
            }
            System.out.println("To be continued... (Act 3)");
        } catch (NoSuchElementException e) {
            System.out.println("\nNo more input. Bye!"); // the input ended (e.g. Ctrl+Z)
        }
    }

    // ---- One fight ----

    // Plays one encounter until it's won. Returns false if the player quits.
    private boolean fight(Encounter encounter) {
        Battle battle = new Battle(player, encounter);
        battle.addListener(new ConsoleListener());
        System.out.println("\n=== " + encounter.getTitle() + " ===");
        while (true) {
            if (battle.isOver()) {
                if (battle.getResult() == BattleResult.VICTORY) {
                    return true;
                }
                if (!askYesNo("Retry? (y/n)")) {
                    return false;
                }
                battle.retry();
                System.out.println("\n=== " + encounter.getTitle() + " (retry) ===");
            }
            showState(battle);
            String attack = battle.canAttack() ? "1) Attack" : "1) Attack (out of reach)";
            int choice = askNumber(attack + "  2) Edit  3) Omnis  4) Retry  5) Quit", 1, 5);
            switch (choice) {
                case 1 -> attack(battle);
                case 2 -> edit(battle);
                case 3 -> showOmnis(battle.getMonster());
                case 4 -> battle.retry();
                default -> {
                    return false;
                }
            }
        }
    }

    private void attack(Battle battle) {
        if (!battle.canAttack()) {
            System.out.println("  It's floating out of reach! Omnis might know a way...");
            return;
        }
        battle.playerAttack();
        if (!battle.isOver()) {
            battle.monsterTurn();
        }
    }

    private void edit(Battle battle) {
        if (player.getCodeBlocks() == 0) {
            System.out.println("  No Code Blocks left. You can only attack."); // BR-4
            return;
        }
        int kind = askNumber("Edit: 1) Change variant  2) Add ability  3) Change ability  4) Remove ability  5) Back", 1, 5);
        if (kind == 5) {
            return;
        }
        int slots = battle.getMonster().getSlotCount();
        EditResult result = switch (kind) {
            case 1 -> battle.changeVariant(askText("New variant (exact name, e.g. TidalWolf)"));
            case 2 -> battle.addAbility(askNumber("Slot (1-" + slots + ")", 1, slots), askText("Ability (exact name)"));
            case 3 -> battle.changeAbility(askNumber("Slot (1-" + slots + ")", 1, slots), askText("New ability (exact name)"));
            default -> battle.removeAbility(askNumber("Slot (1-" + slots + ")", 1, slots));
        };
        if (result == EditResult.APPLIED) {
            System.out.println("  Edit applied (-1 Code Block)");
        }
        if (!battle.isPlayerTurn()) { // the edit was applied or glitched the monster
            battle.monsterTurn();
        }
    }

    // ---- What the player sees ----

    private void showState(Battle battle) {
        Monster monster = battle.getMonster();
        System.out.println();
        System.out.println("You: HP " + player.getHealthPoints() + "/" + player.getMaxHealthPoints()
                + " | Code Blocks " + player.getCodeBlocks() + " | Weapon " + describe(battle.getWeapon()));
        System.out.println(codeOf(monster));
        StringBuilder slots = new StringBuilder("  Slots:");
        for (int slot = 1; slot <= monster.getSlotCount(); slot++) {
            Ability ability = monster.getAbility(slot);
            slots.append("  [").append(slot).append("] ").append(ability == null ? "(empty)" : ability.getName());
        }
        System.out.println(slots);
        System.out.println("  HP " + monster.getHealthPoints() + "/" + monster.getMaxHealthPoints()
                + " | ATK " + monster.getAttackPoints() + " | " + monster.getElement());
    }

    // The monster as code: generated from its state every time, never stored (roadmap C3)
    private static String codeOf(Monster monster) {
        StringBuilder code = new StringBuilder("class Monster extends " + monster.getVariant().getName());
        List<String> names = new ArrayList<>();
        for (Ability ability : monster.getAbilities()) {
            names.add(ability.getName());
        }
        if (!names.isEmpty()) {
            code.append(" implements ").append(String.join(", ", names));
        }
        return code.toString();
    }

    // A plain-text page of the Book; roadmap C4 builds the real one
    private static void showOmnis(Monster monster) {
        System.out.println("\n--- Omnis: the " + monster.getSpecies() + " ---");
        System.out.println("Slots: " + monster.getSlotCount());
        List<String> kinds = new ArrayList<>();
        for (Variant variant : MonsterFactory.variantsOf(monster.getSpecies())) {
            kinds.add(variant.getName() + " (" + variant.getElement() + ")");
        }
        System.out.println("Of its kinds: " + String.join(", ", kinds));
        // Gifts are the Buffs it may have, flaws the Debuffs (each species lists 4 of each)
        List<String> gifts = new ArrayList<>();
        List<String> flaws = new ArrayList<>();
        for (Class<? extends Ability> type : monster.getAllowedAbilities()) {
            Ability ability = AbilityFactory.create(type.getSimpleName());
            String line = "  " + ability.getName() + ": " + ability.getDescription();
            if (ability instanceof Buff) {
                gifts.add(line);
            } else {
                flaws.add(line);
            }
        }
        System.out.println("Of its gifts:");
        gifts.forEach(System.out::println);
        System.out.println("Of its flaws:");
        flaws.forEach(System.out::println);
        for (Element element : Element.values()) {
            if (monster.getElement().isWeakTo(element)) {
                System.out.println("This one is " + monster.getElement() + ": weak to " + element);
            }
            if (monster.getElement().resists(element)) {
                System.out.println("It shrugs off " + element);
            }
        }
    }

    // Between fights only: the weapon is locked once a fight starts (BR-12)
    private void chooseWeapon() {
        List<Weapon> weapons = player.getWeapons();
        if (weapons.size() == 1) {
            return; // nothing to choose
        }
        StringBuilder menu = new StringBuilder("\nEquip which weapon for the next fight?");
        for (int i = 0; i < weapons.size(); i++) {
            menu.append("  ").append(i + 1).append(") ").append(describe(weapons.get(i)));
        }
        Weapon weapon = weapons.get(askNumber(menu.toString(), 1, weapons.size()) - 1);
        player.equip(weapon);
        System.out.println("You equip the " + weapon + ".");
    }

    // "Earth Hammer (+5, EARTH)"
    private static String describe(Weapon weapon) {
        return weapon + " (+" + weapon.getPower() + (weapon.hasElement() ? ", " + weapon.getElement() : "") + ")";
    }

    // BR-11's design rule: no fight may start weak to a weapon the player owns by then,
    // so the variant edit is always needed. Fails at once if a new fight or chest breaks it.
    private static void checkStartingElements() {
        List<Weapon> owned = new ArrayList<>(List.of(new Dagger()));
        for (int i = 0; i < FIGHTS.size(); i++) {
            Element start = FIGHTS.get(i).createMonster().getElement();
            for (Weapon weapon : owned) {
                if (weapon.hasElement() && start.isWeakTo(weapon.getElement())) {
                    throw new IllegalStateException(FIGHTS.get(i).getTitle()
                            + " starts weak to the " + weapon + " (breaks BR-11's design rule)");
                }
            }
            if (CHESTS[i].weapon != null) {
                owned.add(CHESTS[i].weapon);
            }
        }
    }

    private void openChest(Chest chest) {
        StringBuilder found = new StringBuilder("You open a chest:");
        if (chest.weapon != null) {
            player.addWeapon(chest.weapon);
            found.append(" ").append(chest.weapon).append(" +");
        }
        player.addCodeBlocks(chest.codeBlocks);
        System.out.println(found.append(" ").append(chest.codeBlocks).append(" Code Blocks"));
    }

    // ---- Reading input (asks again until the answer makes sense) ----

    private int askNumber(String prompt, int min, int max) {
        while (true) {
            String answer = askText(prompt);
            try {
                int number = Integer.parseInt(answer);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // not a number: ask again below
            }
            System.out.println("  Please type a number from " + min + " to " + max + ".");
        }
    }

    private String askText(String prompt) {
        while (true) {
            System.out.print(prompt + " > ");
            String answer = input.nextLine().trim();
            if (!answer.isEmpty()) {
                return answer;
            }
        }
    }

    private boolean askYesNo(String prompt) {
        while (true) {
            String answer = askText(prompt).toLowerCase();
            if (answer.equals("y") || answer.equals("n")) {
                return answer.equals("y");
            }
        }
    }

    // A chest's reward: a weapon (or none) and some Code Blocks
    private static final class Chest {
        private final Weapon weapon;
        private final int codeBlocks;

        private Chest(Weapon weapon, int codeBlocks) {
            this.weapon = weapon;
            this.codeBlocks = codeBlocks;
        }
    }
}
