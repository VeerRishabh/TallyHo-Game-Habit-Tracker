# TallyHo – Requirements

## Problem
People struggle to stay consistent with daily habits. Many habit apps are cluttered, need accounts or
subscriptions, or hide basic features behind paywalls. Few make consistency feel like a game or let you share it
with friends.

## Target user
A student or young professional who wants to build 3–8 daily habits, see their progress, and stay motivated
(optionally by competing with friends), without a complicated account.

## Functional requirements
| ID | Requirement | Priority |
|----|-------------|----------|
| FR1 | Add a habit with a name and a colour | Must |
| FR2 | Edit and delete a habit (delete asks for confirmation) | Must |
| FR3 | Tick/untick a habit for today with one tap | Must |
| FR4 | Undo a completion straight after ticking it | Should |
| FR5 | Show the current streak and longest streak per habit | Must |
| FR6 | Habit detail screen showing the last 28 days | Should |
| FR7 | Progress screen: weekly/monthly completion %, 7-day chart, month calendar | Should |
| FR8 | Daily reminder notification at a user-chosen hour | Should |
| FR9 | Milestone message at 7, 30 and 100 day streaks | Could |
| FR10 | Light and dark theme switch | Could |
| FR11 | Gamification: earn XP per check-in (streak bonus), level up, unlock badges | Should |
| FR12 | Show today's weather for a user-chosen city from a web API (cached for offline use) and suggest outdoor habits when it is nice | Could |
| FR13 | Weather bonus: extra XP (and a "Storm Warrior" badge) for checking in during harsh weather | Could |
| FR14 | Friends leaderboard: join with a display name, share a friend code, add friends, compare XP/level/best streak | Could |
| FR15 | Leave the leaderboard and delete server data | Should (if FR14) |
| FR16 | Game-style interface: player card with a buddy that grows with the level, animated XP bar, confetti and haptic feedback | Should |
| FR17 | Daily quests (check in, finish half, perfect day) that add bonus XP | Should |
| FR18 | One-time level-up celebration with a rank title | Could |
| FR19 | Family-safe mode that turns off weather and friends (no internet use) | Should |
| FR20 | Home page with the rank medal image in the middle and weather at the top centre | Should |
| FR21 | Weather can be switched off (from the weather card or in Settings) | Should |
| FR22 | Habits on their own page as game cards with a 30-day percentage bar | Should |
| FR23 | Streak shown as a number whose colour changes with its length | Could |
| FR24 | A habit's colour is its category, with an in-app colour guide | Could |
| FR25 | Habits are sorted into groups by type (category) with a heading per group | Should |
| FR26 | The colour key (what each habit colour and streak colour means) is shown at the top of the Habits page | Should |
| FR28 | Progress calendar: perfect days (every habit done) shown gold with a star, other days with some habits done shown green, grey for none, with arrows to earlier months | Should |
| FR29 | The app closes in a controlled way: Back on Home and an Exit button in Settings ask for confirmation, then close the app (data is already saved) | Must |
| FR27 | Progress screen has a line chart of habits completed per day (7, 14 or 30 days) with a goal line, average, best day and trend | Should |

## Non-functional requirements
| ID | Requirement |
|----|-------------|
| NFR1 | Habit data is stored on the device (Room/SQLite); the core app works fully offline |
| NFR2 | Marking a habit done takes one tap and updates instantly |
| NFR3 | Accessible: content descriptions, 48dp touch targets, sufficient contrast |
| NFR4 | Supports Android 8.0 (API 26) and above |
| NFR5 | Internet is only used for the optional weather card and the optional friends leaderboard; both fail gracefully |
| NFR6 | Privacy: friends only see display name, level, XP and best streak – habit names and history never leave the phone; sign-in is anonymous |
| NFR7 | No ads and no tracking |
| NFR8 | Suitable for all ages: positive-only messaging, no purchases or chance-based rewards, no penalties for missed days |

## Out of scope
Email/password accounts, chat between friends, weekly/custom schedules (the frequency column is reserved for future work).
