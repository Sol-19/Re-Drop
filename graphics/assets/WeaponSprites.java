package graphics.assets;

import items.weapons.Weapon;
import java.util.List;

/*
Summary:
Which of the player's sprites go with a weapon. The last attack sprite is the hit.
With a ranged weapon, she attacks from where she is.
 */
record WeaponSprites(String idle, List<String> attack, boolean ranged) {
    static WeaponSprites of(Weapon weapon) {
        return switch (weapon.getName()) {
            case "EarthHammer" -> new WeaponSprites("hammer-idle",
                    List.of("hammer-idle", "hammer-idle", "hammer-attack1", "hammer-attack2"), false);
            case "WaterBow" -> new WeaponSprites("bow-idle",
                    List.of("bow-attack", "bow-attack", "bow-attack", "bow-attack"), true);
            case "WindGauntlet" -> new WeaponSprites("gauntlet-idle",
                    List.of("gauntlet-idle", "gauntlet-idle", "gauntlet-idle", "gauntlet-attack"), false);
            // She runs in with the dagger. Its idle has one frame, saved twice so she can still breathe
            case "Dagger" -> new WeaponSprites("dagger-idle",
                    List.of("dagger-run1", "dagger-run2", "dagger-run1", "dagger-run2"), false);
            // A weapon without sprites: she tackles
            default -> new WeaponSprites("idle", List.of("run1", "run2", "run1", "run2"), false);
        };
    }
}
