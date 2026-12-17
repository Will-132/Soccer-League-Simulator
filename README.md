# Soccer-League-Simulator

A soccer league simulator written in Java that predicts season outcomes using Elo ratings,
Poisson-distributed goal scoring, and Monte Carlo simulation. Users build a custom league
of any size, and the program plays thousands of simulated seasons to report each team's
long-run fortunes: championship probability, playoff and relegation odds, average points,
goal difference, and goals scored/conceded. A head-to-head mode simulates a single matchup
thousands of times for quick "what happens when these two meet?" questions.

![Monte Carlo standings output with a sample of Premier League teams](screenshots/standings.png)

## Features

- **Elo-based team ratings** — each team carries a 0–100 rating; win expectations are
  computed with the standard Elo formula, scaled for the compact rating range
- **Poisson goal engine** — each team's expected goals derive from the rating gap between
  the two sides, then actual goals are drawn from a truncated Poisson distribution, so
  scorelines like 1–0 grinds and 4–3 shootouts emerge naturally with correct frequencies
- **Configurable model parameters** — every model constant (rating scale, K-factor, base
  expected goals, goal-gap sensitivity, home advantage) lives in a single `LeagueConfig`
  class rather than being hardcoded, so the model can be tuned without touching the engine
- **Home advantage** — the home side receives an Elo bonus when computing win expectations
  and expected goals; a balanced home-and-away schedule means the effect is fair league-wide
  while individual matches gain realistic home/away asymmetry
- **Full league play** — configurable round-robin (1 = single, 2 = home-and-away) with
  in-season Elo updates using win/draw/loss expectations
- **Monte Carlo season simulation** — thousands of independent seasons with per-season
  stats reset and cross-season tallies accumulated (titles, playoff appearances,
  relegations, average points/GD/goals)
- **Real-table tiebreakers** — standings and champion detection resolve ties by points →
  goal difference → goals scored, matching real league rules
- **Full season-preview table** — formatted output showing Elo, average points, average
  goal difference, average goals for/against, title %, playoff %, and relegation % for
  every team
- **Head-to-head matchup tool** — enter any two teams (with a designated home side) and
  simulate their fixture N times; reports win/draw/loss percentages and the average scoreline

## How It Works

The project separates responsibilities across four classes. `Team` holds one club's
state — ratings, season stats (points, W/D/L, goals), and cross-season Monte Carlo
accumulators. `LeagueSimulator` orchestrates everything league-level: user input, the
round-robin schedule, per-season simulation, and the final reporting table. `Maths` is a
pure-math utility class containing the Poisson goal sampler. `LeagueConfig` is the model:
all tunable parameters plus the formulas that use them (Elo win expectancy, the
expected-goals model, and the rating-update rule).

Goal generation works in two layers: a *distribution* layer converts each team's effective
rating (including the home bonus) into an expected-goals value λ — stronger teams attack
more, and facing a stronger defense suppresses your λ — while a *sampling* layer draws
actual goals from the Poisson probabilities P(0) through P(5) using a weighted number-line
roll. Match results then fall out of the scoreline, and Elo ratings update by
K × (actual − expected), so upsets move ratings far more than expected results.

The Monte Carlo loop resets every team before each simulated season, captures season
totals for averaging, and tallies championships, playoff spots (top N), and relegation
(bottom N) — so each percentage column reflects thousands of independent seasons played
from the same starting ratings.

## Calibration

Model parameters were calibrated against the 2025–26 Premier League season. The baseline
expected-goals value (`baseGoals = 1.375`) was taken directly from the season's average
goals per team per match. Home advantage was then tuned so the simulator reproduces the
season's observed home/away asymmetry: average home goals of 1.52 vs away goals of 1.22,
and home win rates of 42% vs 27% away. The remaining parameters (`goalScale`, `eloScale`,
K-factor) were adjusted until simulated league tables matched the shape of the real
standings — points spread, goal-difference ranges, and title/relegation distributions.

## Project Structure

| File | Purpose |
|---|---|
| `Runner.java` | Program entry point: mode selection (full league / head-to-head) |
| `LeagueSimulator.java` | League orchestration: input, schedule, season simulation, Monte Carlo loop, standings table |
| `LeagueConfig.java` | The model: all tunable parameters and the formulas that use them |
| `Team.java` | Team model: ratings, match recording, season stats, cross-season accumulators |
| `Maths.java` | Math engine: Poisson goal sampler |
| `README.md` | This file |

## Getting Started

Compile and run:

```bash  
javac -d bin *.java  
java -cp bin Runner  
```
## Future Work

- **Gap-sensitive draw probability** — real leagues see more draws between evenly matched
  teams and fewer in mismatches. Replace the implicit draw rate with a formula that narrows
  as the rating gap widens, and condition
  the Poisson goal draws on the decided outcome so scorelines always match the result.
- **Dynasty mode** — an optional mode where Elo ratings persist across seasons instead of
  resetting to their initial values. Strong teams would snowball as wins compound into
  rating gains, letting users watch dynasties form over hundreds of simulated years —
  trading clean Monte Carlo independence for long-run evolution.
- **Postseason tournament** — a knockout bracket for playoff seeds, decided by neutral-site
  games with no draws.
- **Scoreline histogram** — reporting the most common exact scorelines in head-to-head mode
  (e.g. "1–1: 18% of games"), to show whether a matchup tends toward grinds or shootouts.
- **Historically derived Elo ratings** — replay previous seasons' results match-by-match to 
  generate starting ratings automatically, instead of entering them by hand.
