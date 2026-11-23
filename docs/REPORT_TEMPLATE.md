# Final report template – TallyHo

Fill each section with your own words, screenshots and evidence. Check your module brief for the required structure and word limit.

1. **Introduction** – problem, target users, objectives (reuse and expand your proposal).
2. **Requirements** – from `docs/REQUIREMENTS.md`; say which were met (Must/Should/Could table with a tick).
3. **Design** – wireframes (week 1) vs final screenshots; architecture diagram + data model (`docs/ARCHITECTURE.md`); justify MVVM, Room,
   Compose, WorkManager, Retrofit and Firebase.
4. **Implementation** – one short subsection per week: what you built, one code snippet, one challenge. Good snippets:
   `StreakCalculator.currentStreak`, `XpCalculator.award`, the `combine` in `HabitViewModel`, `WeatherRepository.weatherFor`
   (offline-first), `Leaderboard.rank`.
5. **Networking and cloud** – Open-Meteo REST calls with Retrofit (two endpoints, caching, error handling); Firebase anonymous auth and
   Firestore (data model, security rules, privacy decisions). Credit Open-Meteo.
6. **Gamification** – why XP/levels/badges motivate (habit-formation research, variable rewards, social comparison), your formulas, and the weather bonus.
7. **Testing** – results from `docs/TESTING.md`, screenshots of passing tests, bugs found and fixed.
8. **Ethics, privacy and security** – what is shared with friends, anonymous sign-in, Firestore rules trade-off, leave/delete option.
9. **Evaluation / critical reflection** – what went well, what was hard, what you would change; planned vs actual schedule.
10. **Limitations and future work** – see `docs/ARCHITECTURE.md`.
11. **References** – Android docs, Google codelabs, Open-Meteo, Firebase docs; cite in the required style.
12. **Appendix** – link to the Git repository, user guide, extra screenshots.
