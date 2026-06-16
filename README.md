# Java Card Legends: Card Battle

A strategic card battle game built with Java Swing. Build your deck, summon heroes, and defeat the enemy leader!

## Features

- **Hero Selection**: Choose from 12 unique hero classes as starters
- **Card Battle System**: Drag cards to summon, click to attack and use skills
- **Turn-Based Combat**: Strategic gameplay with summoning sickness and cooldown mechanics
- **Replay System**: Play again after victory/defeat without restarting the app

## Hero Classes

| Hero | Mana | HP | ATK | Role |
|------|------|-----|-----|------|
| Fighter | 3 | 100 | 30 | Damage Dealer |
| Tank | 4 | 150 | 15 | Defender |
| Mage | 5 | 70 | 45 | Spellcaster |
| Assassin | 4 | 80 | 40 | Burst Damage |
| Healer | 4 | 90 | 10 | Support |
| Archer | 3 | 70 | 35 | Ranged |
| Paladin | 5 | 120 | 25 | Tank/Heal |
| Berserker | 4 | 110 | 35 | High Risk |
| Necromancer | 5 | 80 | 25 | Summoner |
| Ninja | 3 | 60 | 40 | Evade |
| Samurai | 5 | 90 | 30 | Balanced |
| Robot | 6 | 120 | 20 | Tech |

## How to Play

1. **Select 3 Starters**: Pick your starting heroes from the selection screen
2. **Draw Phase**: Each turn you discover 1 new card (choose from 3)
3. **Summon**: Drag cards from hand to your board (costs mana)
4. **Attack**: Click your ready unit, select Attack/Skill/Ultimate, then click target
5. **End Turn**: Press End Turn when done - enemy AI will summon and attack

## Controls

- **Drag & Drop**: Summon heroes by dragging from hand to board
- **Click Unit**: Select your unit to view options
- **Click Enemy**: Attack during targeting mode
- **Click Leader**: Attack enemy leader (when board is clear)
- **Hand Full**: Discard a card when prompted

## Game Mechanics

- **Summoning Sickness**: Newly summoned units can't attack for 1 turn
- **Cooldown**: Skills and Ultimates have cooldown periods (shown on buttons)
- **Mana Growth**: Max mana increases each round (max 15)
- **Leader HP**: Both leaders start with 30 HP

## Project Structure

```
src/
├── Main.java              # Entry point
├── controller/
│   └── GameController.java  # Game logic & input handling
├── view/
│   ├── GameView.java      # UI components (JFrame, panels)
│   ├── HeroCard.java      # Card UI component
│   └── Theme.java         # UI styling & colors
└── model/
    ├── Champion.java      # Base hero class
    ├── Team.java          # Player/enemy team management
    ├── TeamSelectPanel    # Hero selection logic
    └── [Hero classes]     # Fighter.java, Mage.java, etc.
```

## Requirements

- Java JDK 8+
- No external dependencies (uses only Swing/AWT)

## Running the Game

```bash
javac -d bin src/*.java src/*/*.java
java -cp bin Main
```

Or use VS Code Java extension to run directly.