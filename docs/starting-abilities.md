# Starting abilities (moved out of the variant classes)

Starting abilities used to be hardcoded in each variant class. They are now passed in
when a monster is created, so each scripted encounter decides its own:

```java
Monster wolf = MonsterFactory.createMonster("TidalWolf", new Empower(), new Guard(), new Counter());
```

They follow the same rules as edits: allowed for the species, no duplicates, and no more than the slot count.

These were the lists each variant had before the change, kept here for reference:

| Variant | Starting abilities | Code |
|---|---|---|
| NormalSlime | DoubleStrike | `createMonster("NormalSlime", new DoubleStrike())` |
| MagmaSlime | Reflect | `createMonster("MagmaSlime", new Reflect())` |
| BrineSlime | DoubleStrike | `createMonster("BrineSlime", new DoubleStrike())` |
| MudSlime | Guard | `createMonster("MudSlime", new Guard())` |
| AirSlime | Regeneration | `createMonster("AirSlime", new Regeneration())` |
| NormalWolf | Empower, DoubleStrike, Counter | `createMonster("NormalWolf", new Empower(), new DoubleStrike(), new Counter())` |
| CinderWolf | Empower, DoubleStrike, Counter | `createMonster("CinderWolf", new Empower(), new DoubleStrike(), new Counter())` |
| TidalWolf | Empower, Guard, Counter | `createMonster("TidalWolf", new Empower(), new Guard(), new Counter())` |
| StoneWolf | Empower, DoubleStrike, Guard | `createMonster("StoneWolf", new Empower(), new DoubleStrike(), new Guard())` |
| GaleWolf | Guard, DoubleStrike, Counter | `createMonster("GaleWolf", new Guard(), new DoubleStrike(), new Counter())` |
| NormalGhoul | Regeneration, Weaken | `createMonster("NormalGhoul", new Regeneration(), new Weaken())` |
| EmberGhoul | DoubleStrike, Weaken | `createMonster("EmberGhoul", new DoubleStrike(), new Weaken())` |
| DrownedGhoul | Regeneration, Weaken | `createMonster("DrownedGhoul", new Regeneration(), new Weaken())` |
| GraveGhoul | Revive, Weaken | `createMonster("GraveGhoul", new Revive(), new Weaken())` |
| WailingGhoul | Revive, DoubleStrike | `createMonster("WailingGhoul", new Revive(), new DoubleStrike())` |
| NormalGolem | Guard, Reflect, Restore, Endure | `createMonster("NormalGolem", new Guard(), new Reflect(), new Restore(), new Endure())` |
| ForgeGolem | Guard, Reflect, Restore, Endure | `createMonster("ForgeGolem", new Guard(), new Reflect(), new Restore(), new Endure())` |
| CoralGolem | Guard, Reflect, Restore, Endure | `createMonster("CoralGolem", new Guard(), new Reflect(), new Restore(), new Endure())` |
| GraniteGolem | Guard, Reflect, Restore, Endure | `createMonster("GraniteGolem", new Guard(), new Reflect(), new Restore(), new Endure())` |
| StormGolem | Guard, Reflect, Restore, Endure | `createMonster("StormGolem", new Guard(), new Reflect(), new Restore(), new Endure())` |
