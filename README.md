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

## Download

Get `Re-Drop-windows.zip` from the [latest release](https://github.com/Sol-19/Re-Drop/releases/latest), unzip it, and open `Re-Drop.exe`. Nothing else needs to be installed. It only runs on Windows.

The first time, Windows may say "Windows protected your PC". Click **More info**, then **Run anyway**.

## Key Features

- **Isekai Storyline**: four acts: CAS, the Dungeon, the Forest, and the city of Valtoria
- **Turn-based Combat**: attack the monster, then it attacks back
- **Code Editing**: a monster is shown as a Java class. Change its variant (`extends`), and add, change or remove its abilities (`implements`)
- **Omnis**: the encyclopedia. Click it during a battle to read the monster's page
- **Code Blocks**: each edit costs one, but doesn't use a turn
- **Glitched Monsters**: the game warns you about a wrong edit, and going ahead makes the monster overpowered
- **Weapons and Elements**: four weapons, and four elements that are strong or weak against each other
- **Chests**: answer an OOP question to open one and get a bonus Code Block
- **The Chimera**: a final boss with three parts, each with its own element and abilities
- **2D Pixel Art, Music and Cutscenes**

## How to Run

### What you need

- JDK 26
- JavaFX SDK 26, from https://gluonhq.com/products/javafx/ (unzip it anywhere)

### In VS Code

1. Install the Extension Pack for Java.
2. Open the project folder.
3. In `.vscode/settings.json` and `.vscode/launch.json`, change `C:/path/to/javafx-sdk-26/lib` to the `lib` folder of your JavaFX SDK.
4. Open Run and Debug and start **Run Re:Drop**.

### In PowerShell

From the project folder, with your JavaFX path in the first line:

```
$fx = "C:\path\to\javafx-sdk-26\lib"
javac -d out --module-path $fx --add-modules javafx.controls,javafx.media (Get-ChildItem -Recurse -Filter *.java -Exclude *Test.java).FullName
java --module-path $fx --add-modules javafx.controls,javafx.media --enable-native-access=javafx.graphics,javafx.media -cp "out;." Main
```

There is also a text version of the battles that runs without JavaFX: `java -cp out Check`.

For testing, add `-Dredrop.dev=true` after `java` to get a SKIP BATTLE button in every fight. VS Code's **Run Re:Drop** already does this.

### Making the download

Run `package.ps1` with a JDK that has JavaFX built in, like Liberica JDK 26 Full. It makes `dist/Re-Drop-windows.zip`.

## Controls

| Where | Key | What it does |
| --- | --- | --- |
| Title screen | Enter | start the game |
| Exploring | Left / Right or A / D | walk |
| Exploring | Z, Space or Enter | next line of dialogue |
| Exploring | I | open or close the inventory |
| Anywhere | Esc | close a window |
| Battle | Mouse | attack, drag Code Blocks onto the monster's code, open Omnis |
| Omnis | Left / Right | turn the page |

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
| `Chimera` | the final boss, made of three monsters |
| `MonsterFactory` | creates monsters |
| `AbilityFactory` | creates abilities by name |
| `Fight` | the turn order shared by every battle |
| `Battle` | a battle against one monster |
| `ChimeraBattle` | the battle against the Chimera |
| `Encounter` | one of the story's battles and the monster in it |
| `Quiz` | the questions that lock a chest |
| `StoryProgress` | tracks how far the player is in the story |
| `GameState` | what the game is doing: title, exploring or battle |
| `GameController` | switches between the game states |

## Design Patterns

### 1. Factory

`MonsterFactory` and `AbilityFactory` create every monster and ability from a name, like `MonsterFactory.createMonster("AirSlime")`. The rest of the game never calls `new` on them directly.

### 2. Singleton

There is only one `Player`, reached through `Player.getInstance()`, so every screen sees the same HP, Code Blocks and weapons.

### 3. Observer

A battle tells its listeners about every hit, edit and result. The game screen and the text version listen to the same battle, and the battle doesn't know which one is listening.

### 4. Decorator

`GlitchDecorator` wraps a monster after a wrong edit. It has its own huge HP and attack, and the monster inside keeps its variant and abilities.

### 5. State

The title, exploring, battle and ending are each a `GameState`. Each one has its own screen and decides what the keys do.

### 6. Template Method

`Fight` sets the order of a turn once, and its steps are `final`. `Battle` and `ChimeraBattle` only fill in what's different, like how the enemy is made and who attacks.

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
