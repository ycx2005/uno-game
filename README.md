# UNO - two-player terminal game

University project for *Test i Qualitat del Software* (UAB, 2026-2027): a two-player version of UNO
with the official rules, developed with **test-driven development** in a **Model-View-Controller**
architecture.

## Run

Requires JDK 17+. Gradle is not needed: the wrapper (`gradlew`) downloads it.

```bash
./gradlew build                               # compiles, runs the tests, checks coverage, builds the jar
java -jar build/libs/uno-game-1.0.0.jar       # plain text
java -jar build/libs/uno-game-1.0.0.jar --color   # with ANSI colours (Windows Terminal, macOS, Linux)
java -jar build/libs/uno-game-1.0.0.jar --gui     # graphical window (Swing)
./gradlew run --console=plain --args=--color  # or run it straight from Gradle
```

On Windows use `gradlew.bat` instead of `./gradlew`.

`./gradlew check` (part of `build`) also checks that line coverage of Model + Controller is at least
80 % and writes the JaCoCo report to `build/reports/jacoco/test/html/index.html`.

## How to play

**Window (`--gui`):** click a card to play it (only playable cards are enabled), use *Draw*, *Pass*
and *UNO!*, and choose the colour of wild cards in the dialog. When the turn changes the hand is
hidden until the next player clicks *show my hand*.

**Terminal:**

Both players share the keyboard. When the turn changes the screen scrolls away and the next player
presses Enter, so nobody sees the other hand.

| Command             | Meaning                                                    |
|---------------------|------------------------------------------------------------|
| `play <n> [colour]` | play the n-th card of your hand (`play 3`, `play 5 red`)   |
| `draw`              | draw a card                                                |
| `pass`              | keep the card you just drew                                |
| `uno`               | say UNO before playing your second-to-last card            |
| `help`              | list the commands                                          |
| `quit`              | leave the game                                             |

Short forms: `p`, `d`, `h`, `q`; colours `r`, `y`, `g`, `b`. If you play a wild card without a colour
you are asked for one.

## Rules implemented

All 108 official cards and the official rules for two players:

- A card matches the active colour, the number (number cards) or the symbol (action cards). Wild
  cards can always be played.
- **Skip** and **Reverse** (Reverse acts as Skip with two players): the same player plays again.
- **Draw Two**: the opponent draws two and loses the turn.
- **Wild**: the player declares the colour.
- **Wild Draw Four**: the player declares the colour; it is only legal without a card of the active
  colour. The opponent may **challenge**: if it was illegal the player draws 4, otherwise the
  challenger draws 6 and loses the turn. If not challenged the opponent draws 4 and loses the turn.
- **Drawing**: allowed at any time. If the drawn card can be played it may be played straight away
  (only that card) or kept with `pass`.
- **UNO**: say `uno` before playing your second-to-last card. If you forget, the opponent can catch
  you until they start their turn, and you draw 2.
- **First card**: Wild Draw Four goes back into the deck; Skip/Reverse skip the first player; Draw
  Two makes the first player draw two and lose the turn; Wild lets the first player choose the colour.
- **Empty draw pile**: the discard pile (except its top card) is shuffled into a new draw pile.
- A single round: the first player to empty their hand wins.

## Architecture

```
uno.model       Card, Color, CardType, Deck, DiscardPile, Hand, Player, Shuffler, RandomShuffler,
                Game (rules state machine), GamePhase, GameState, IllegalMoveException
uno.controller  CommandParser, Command, CommandType, InvalidCommandException,
                GameController (game loop), GameView (port implemented by the view)
uno.view        ConsoleView, CardRenderer
uno.Main        wiring
```

- `Game` is a state machine (`GamePhase`). Each action validates before changing anything and
  throws `IllegalMoveException` for rule violations, so the controller can report them.
- Randomness is injected through `Shuffler`. Tests use a Mockito mock or a no-op lambda with
  `TestDecks`, which builds decks in a known order.
- `GameController` only depends on the `GameView` interface and is tested with a Mockito mock.

## Tests

| Technique | Where |
|-----------|-------|
| Equivalence partitioning | card kinds, matching rules, commands, Wild Draw Four legality |
| Boundary values | numbers 0/9 vs -1/10, hand positions, name length 1/20/21, UNO with 1/2/3 cards, positions 0/1 in commands, empty piles |
| White box (decision/branch coverage) | `canBePlayedOn`, draw-pile refill, first-card loop guard |
| Mock objects (Mockito) | `Shuffler` in `DeckTest`/`GameStartTest`/`GameDrawTest`, `GameView` in `GameControllerTest` |
| Fakes | no-op and reversing shuffler lambdas |
| Parameterized tests | `@EnumSource`, `@ValueSource`, `@CsvSource`, `@NullAndEmptySource` |

## Continuous integration

`.github/workflows/ci.yml` runs `./gradlew build` (tests + coverage check) on every pull request to `main`
and every push to `main`, and uploads the JaCoCo report as an artifact. With branch protection
("Require status checks to pass before merging") a red PR cannot be merged.
