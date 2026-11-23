# Week 2 (2–6 Nov): Room database, DAO, Repository, unit tests

## Steps
1. Copy the `data/` files into `app/src/main/java/com/example/tallyho/data/`.
2. Copy the tests:
   - `FakeHabitDao.kt` and `HabitRepositoryTest.kt` -> `app/src/test/.../data/`  (JVM tests, no device)
   - `HabitDaoTest.kt` -> `app/src/androidTest/.../data/`  (needs an emulator/device)
3. Run the JVM tests: right-click `HabitRepositoryTest` > Run.
4. Run `HabitDaoTest` on an emulator.
5. Commit:
   ```
   git add .
   git commit -m "Week 2: Room database, DAO, repository and tests"
   ```

## How it works
- **Entities** `Habit` and `Completion` become the two tables. A completion row means "habit X was done on
  day Y". Dates are stored as epoch-day numbers (`LocalDate.toEpochDay()`), which makes streak maths simple.
- **Foreign key + CASCADE:** deleting a habit automatically deletes its completions.
- **XP columns:** each completion also stores `xp` (points earned) and `weatherBonus`. Adding them now means the
  gamification system (weeks 4 and 6) needs no database change later, and total XP is just the sum of the column.
- **Composite primary key** (habitId, epochDay) plus `OnConflictStrategy.IGNORE` means ticking the same habit
  twice on the same day can never create duplicates.
- **DAO:** the `observe...` queries return `Flow`, which re-emits whenever the table changes. This is why the
  UI will update by itself later.
- **Repository:** the single access point; ViewModels never see the DAO.
- **Two kinds of test:**
  - `FakeHabitDao` is a fake in-memory DAO, so the repository logic is tested quickly on the JVM.
  - `HabitDaoTest` tests the real Room queries (including the CASCADE) on a device.

## Done when
- All 5 repository tests and 4 DAO tests pass. Screenshot them for the report.
