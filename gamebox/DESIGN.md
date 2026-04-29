# Gamebox – Design Document

A retro-arcade-styled Java Swing application that hosts multiple games. Blackjack is
the first game; Checkers, Chess, and Tetris are planned. The design treats Gamebox as
a small **arcade shell** so that adding a new game is *plug-in style*: implement one
interface and register it.

## 1. Goals & Non-Goals

| Goal | Non-Goal (for v1) |
| --- | --- |
| Java 17 + Swing only (no third-party UI libs) | Networked / multiplayer play |
| Three clear managers: Screen, Money, Game | Persistent player profiles / accounts |
| Single shared wallet across games | Sound engine (stubbed for later) |
| Retro CRT/arcade visual style | Animated 3-D card flips |
| Open/Closed for future games | A full betting strategy engine |

## 2. Package & Module Layout

```
gamebox/
├── build.gradle, settings.gradle
└── src/main/java/gamebox/
    ├── GameBoxApp.java              # main(); wires managers together
    ├── core/                        # the arcade shell (game-agnostic)
    │   ├── Game.java                # interface every game implements
    │   ├── ScreenManager.java
    │   ├── MoneyManager.java
    │   ├── MoneyListener.java
    │   └── GameManager.java
    ├── ui/                          # retro look-and-feel toolkit
    │   ├── RetroTheme.java          # palette + pixel font + apply()
    │   ├── RetroPanel.java          # CRT background + scanline overlay
    │   ├── RetroButton.java         # chunky neon button
    │   └── MainMenuPanel.java       # arcade-cabinet game picker
    └── games/
        └── blackjack/               # ← FIRST game
            ├── BlackjackGame.java
            ├── BlackjackController.java
            ├── BlackjackPanel.java
            ├── model/
            │   ├── Card.java  Rank.java  Suit.java
            │   ├── Deck.java  Hand.java
            │   ├── BlackjackRound.java
            │   ├── RoundState.java  Outcome.java
            │   └── DealerStrategy.java   # standard "stand on 17"
            └── view/
                ├── TablePanel.java       # felt + cards
                ├── ControlPanel.java     # HIT / STAND / DEAL / BET±
                └── HudPanel.java         # balance, current bet, message
```

Future games slot in beside `blackjack/` (e.g. `games/checkers/`) without touching
existing code — only `GameBoxApp` registers them with `GameManager`.

## 3. Core Components

### 3.1 `ScreenManager` – owns the window
- Wraps a single `JFrame` whose content pane uses a `CardLayout`.
- `register(String name, JPanel screen)` adds a card.
- `show(String name)` flips to it on the EDT.
- The main menu, each game's view, and a "game over / out of money" screen are all
  cards. Switching games is a one-line call.

### 3.2 `MoneyManager` – owns the wallet
- Holds a single `int balance` (cents/credits — pick one and stay consistent).
- `canAfford(int)`, `bet(int)`, `award(int)` are the only mutators; they fire
  `MoneyListener.onBalanceChanged` so the HUD refreshes automatically (Observer).
- Throws `InsufficientFundsException` rather than silently failing — explicit
  failure modes are easier to reason about in unit tests.
- Designed so a `FileBackedMoneyManager` can later subclass / replace it for
  persistence; the rest of the app depends on the abstraction, not the impl.

### 3.3 `GameManager` – the arcade operator
- Holds a list of registered `Game`s and the two other managers.
- Renders `MainMenuPanel` (pixel-art tile per game, selectable with arrow keys or
  mouse — retro feel).
- `launch(Game g)` calls `g.start()`, registers `g.getView()` with the
  `ScreenManager`, and shows it. `returnToMenu()` calls `g.stop()` and flips back.
- Single point of control for "what game is active" — no game knows about another.

### 3.4 `Game` interface – the plug-in contract
```java
public interface Game {
    String  getId();          // "blackjack", "chess", ...
    String  getTitle();       // "BLACKJACK"  (shown in menu)
    JPanel  getView();        // the screen this game occupies
    void    start();          // called when launched
    void    stop();           // called when returning to menu
}
```
This is the **only** thing Checkers, Chess, and Tetris will need to implement.

## 4. Blackjack Design (MVC inside the plug-in)

**Model** (pure Java, no Swing — fully unit-testable):
- `Card`, `Rank`, `Suit` — value semantics.
- `Deck` — composable shoe of N standard decks; `shuffle()`, `draw()`.
- `Hand` — list of cards, computes best total handling soft Aces, `isBust()`,
  `isBlackjack()`.
- `BlackjackRound` — state machine driven by `RoundState`:
  `BETTING → DEALING → PLAYER_TURN → DEALER_TURN → SETTLED`. Methods (`hit`,
  `stand`, `place`, `settle`) throw if called in the wrong state, which keeps
  the controller simple.
- `DealerStrategy` (Strategy pattern) — default `StandOn17Strategy`; opens the door
  to "dealer hits soft 17" or trainer modes later.

**Controller** — `BlackjackController`:
- Translates Swing events ("HIT clicked") into `BlackjackRound` calls.
- Talks to `MoneyManager` exactly twice per round: `bet()` on DEAL, `award()` on
  SETTLED. Nothing else touches money.

**View** — `BlackjackPanel` aggregates `HudPanel`, `TablePanel`, `ControlPanel`:
- Implements `MoneyListener` so the HUD redraws on balance change.
- Listens to `BlackjackRound` state changes via a small `RoundListener` (Observer)
  so the table animates dealing without the controller hand-pumping it.

## 5. Retro Arcade Visual Style

Centralized in `ui.RetroTheme` so every game inherits the look:
- **Palette**: `BG #0B0B12`, `FG #E6E6FA`, `NEON_CYAN #29F1FF`, `NEON_MAGENTA
  #FF3DC4`, `NEON_YELLOW #F7E36B`, `FELT #1B5E20`.
- **Font**: bundled "PressStart2P" TTF loaded once via `Font.createFont`; falls
  back to `Font.MONOSPACED` bold if the resource is missing.
- **`RetroPanel`** overrides `paintComponent` to draw a dark background plus 2-px
  horizontal scanlines at low alpha — instant CRT feel without shaders.
- **`RetroButton`** is a `JButton` with flat neon border, no focus ring, and a
  blink-on-hover effect via a Swing `Timer`.
- Cards are rendered procedurally (rounded rect + pixel-style rank/suit glyphs)
  rather than using bitmap assets — keeps the repo tiny and the style consistent.

## 6. Object-Oriented Principles On Display (for the rubric)

- **SRP** — one class, one reason to change: `Deck` shuffles, `Hand` totals,
  `BlackjackRound` arbitrates rules, `MoneyManager` moves credits, `TablePanel`
  paints. None of them overlap.
- **Open/Closed** — new games extend the system by *implementing* `Game`; no edits
  to `GameManager` or `ScreenManager`.
- **Liskov** — any `DealerStrategy` is interchangeable; any `Game` is launchable.
- **Interface Segregation** — `Game`, `MoneyListener`, `RoundListener` are each
  tiny and focused.
- **Dependency Inversion** — `BlackjackController` depends on the `MoneyManager`
  type, not on a concrete file/db implementation; tests inject a fake.
- **Patterns used**: Observer (money + round listeners), State (`RoundState`
  enum), Strategy (`DealerStrategy`), Facade (`GameManager` over the shell),
  MVC (inside each game).

## 7. Application Lifecycle

1. `GameBoxApp.main` creates `ScreenManager`, `MoneyManager` (starting balance
   e.g. 500), `GameManager`.
2. Registers `new BlackjackGame(money)` (later: `new CheckersGame(...)`, etc.).
3. Shows `MainMenuPanel`.
4. User picks Blackjack → `GameManager.launch` → `BlackjackGame.start` deals
   nothing yet, just shows the table in BETTING state.
5. Player bets, plays rounds, balance updates everywhere via the listener.
6. "BACK" button → `GameManager.returnToMenu` → `BlackjackGame.stop` clears the
   round; main menu reappears with updated balance.

## 8. Testing Strategy

- **Pure-model JUnit tests** for `Hand` totals (esp. soft Aces), `Deck`
  fairness/exhaustion, and every `BlackjackRound` state transition incl. illegal
  ones.
- **`MoneyManager` tests** for listener notifications and overdraft rejection.
- **Headless controller tests** drive `BlackjackController` against a stub
  `MoneyManager` and assert balance deltas per outcome.
- View classes are kept thin (no rules logic) so they don't need unit tests; a
  smoke `main` in `BlackjackPanel` lets us eyeball the retro styling.

## 9. Roadmap Beyond v1

| Step | Adds | Touches existing code? |
| --- | --- | --- |
| Checkers | new `games/checkers/` impl of `Game` | only `GameBoxApp` registration |
| Chess    | same pattern; reuses board-grid widgets from Checkers | none in core |
| Tetris   | non-betting game → `MoneyManager` simply unused | none in core |
| Persistence | `FileBackedMoneyManager` swap-in | `GameBoxApp` wiring only |
| Sound | `ui.SoundManager` peer of `ScreenManager` | `GameBoxApp` wiring only |

