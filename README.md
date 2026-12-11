# Re:Drop

*“Re:Drop”—I Was a Second-Year CS Student Trying to Drop Calculus, but I Slipped on the Stairs and Got Transported to Another World — Now My Magical Encyclopedia Lets Me Edit Any Living Being at Will?! and I have a beautiful girl to guide me in this brand new world - How much luck can I get?*

## Group Members

- Gerald Arambulo
- Royce Albolote
- Steven Arcallo
- Keniel De Guzman
- Josh Abraham Panoy

## Project Description

“Re:Drop” is an interactive turn-based RPG game. It follows the story of a 2nd year BSCS student, trying to drop Math 54 in CAS, then got thrown into another world after slipping on the stairs. The main character has a talking encyclopedia that shows the traits or the ‘inner code’ of a monster. The main character can modify a monster’s ‘code’ before attacking, so they can battle the monster effectively. But putting in the wrong code can make monsters bugged which makes them overpowered and ends the battle with a failure. Through this, the game helps players understand OOP concepts like inheritance and interfaces by actually using them in battle instead of just memorizing them.

## Key Features

- **Isekai Storyline**: four acts: CAS, Dungeon, Forest, and City
- **Turn-based Combat**: attack the monster, then it attacks back
- **Encyclopedia**: click Omnis during a battle to open its page
- **Code Editing**: change a monster’s variant, and change, add or remove its abilities
- **Glitched Entities**: the game warns you about a wrong edit, and going ahead makes the monster overpowered
- **Code Blocks**: each edit costs one, but doesn’t use a turn
- **Linear Maps and Cutscenes**
- **2D Pixel Art**

## Program Structure

| Class | Role |
| --- | --- |
| `Entity` | base class for the player and the monsters |
| `Player` | the main character |
| `Monster` | an enemy made of a variant and abilities |
| `Variant` | a monster type's element and stats |
| `Ability` | a monster's buff or debuff |
| `Weapon` | base class for the player's weapons |
| `GlitchDecorator` | turns a monster into its glitched form |
| `MonsterFactory` | creates monsters |
| `AbilityFactory` | creates abilities by name |
| `Battle` | handles turns, edits and retries |
| `Quiz` | the questions that lock a chest |
| `StoryProgress` | tracks how far the player is in the story |
| `GameState` | what the game is doing: title, exploring or battle |
| `GameController` | switches between the game states |

## Design Patterns

### 1. Factory

The Factory method is a creational design pattern that provides an interface for creating objects in a superclass, while also allowing subclasses to alter the type of objects created. Thus, also allowing object creation to be done in one place.

`MonsterFactory` creates every monster and `AbilityFactory` creates every ability, so the rest of the game doesn't need to know how they're made.

### 2. Observer

The Observer design pattern lets an object tell other objects when something happens to it.

`Battle` reports hits, edits and results to its listeners. The game screen and the console version both listen to the same battle.

### 3. Singleton

The Singleton design pattern is a creational design pattern that ensures a class has only one instance and provides a global point of access to it.

There is only one `Player`, so every part of the game sees the same HP, Code Blocks and weapons.

### 4. Decorator

The Decorator design pattern is a structural design pattern that lets you attach new behavior or state to an object by wrapping it in another object that shares the same interface, without altering the original class.

`GlitchDecorator` wraps a monster when the player makes a wrong edit. The glitched monster has its own HP and attack, and the monster inside handles the rest.

### 5. State

The State design pattern is a behavioral design pattern that lets an object change its behavior when its internal state changes, appearing as if it changed its class.

The title, exploration and battle are each a `GameState`. Each one has its own screen and decides what the keys do.

## Running the Tests

The JUnit 5 tests are in the `tests/` folder, and JUnit itself is in `lib/`. From the project folder, in PowerShell:

```
javac -d out -cp lib\junit-platform-console-standalone-1.11.4.jar (Get-ChildItem abilities,battle,entities,exceptions,items,quiz,rewards,variants,tests -Recurse -Filter *.java).FullName
java -jar lib\junit-platform-console-standalone-1.11.4.jar execute -cp out --scan-classpath
```

| Test class | What it checks |
| --- | --- |
| `ElementTest` | each element's weakness and resistance |
| `PlayerTest` | stats, Code Blocks and weapons |
| `MonsterTest` | creating monsters, editing them, start-of-turn effects |
| `DamageCalculatorTest` | damage with each element and ability |
| `BattleTest` | edits, warnings, glitches, retries and winning |
| `ChimeraBattleTest` | the Chimera's parts and turn order |
| `QuizTest` | passing and failing a chest's quiz |
| `ChestTest` | a chest's reward and bonus |
