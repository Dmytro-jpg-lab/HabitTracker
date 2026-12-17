# Návyky – Habit Tracker

Semestrální projekt do předmětu **KIT/BMTA – Mobile technologies and applications** (ZS 2026/2027).

**Autoři:** Dmytro Hladkevych, Kyrylo
**Platforma:** Android (Kotlin, Jetpack Compose, Material 3), minSdk 26

## O aplikaci
Jednoduchá aplikace pro sledování denních návyků (cvičení, čtení, pitný režim…).
Uživatel si vytvoří návyky, každý den je odškrtává a aplikace mu ukazuje průběh,
aktuální a nejdelší sérii, statistiky a kalendář celé historie.

### Funkce
- obrazovka **Dnes**: kroužek průběhu dne („splněno X z Y“), nejlepší aktuální série a malé kroužky pro každý den týdne
- návyky jako **dlaždice 2 × 2** (na šířku 4 vedle sebe): ikona, odškrtnutí, série a čtverečky aktuálního týdne s popisky Po–Ne
- přidání, úprava a smazání návyku (název, popis, ikona, barva) s živým náhledem
- **statistiky návyku**: úspěšnost za 30 dní (kroužek), aktuální a nejdelší série, celkem, tento týden,
  graf posledních 8 týdnů, úspěšnost podle dnů v týdnu
- **měsíční kalendář** se šipkami – celá historie od vytvoření návyku, klepnutím lze den přidat/zrušit
- volba vzhledu: podle systému / světlý / noční režim
- design inspirovaný iOS (aplikace Fitness): systémové barvy iOS, zaoblené karty, písmo Inter
- při prvním spuštění se vytvoří 4 ukázkové návyky

### Design
- barvy: systémová paleta iOS (tmavý režim = černé pozadí + tmavě šedé karty, světlý = šedé pozadí + bílé karty)
- písmo **Inter** (`res/font`, licence SIL Open Font License – `docs/Inter-OFL.txt`)
- ikony: Material Symbols Rounded (`material-icons-extended`), do JSON se ukládá jen klíč ikony

## Splnění požadavků předmětu
| Požadavek | Kde a jak je splněn |
|---|---|
| Architektura **MVVM** | `data/` = Model (Habit, HabitRepository), `ui/HabitViewModel.kt` = ViewModel, `ui/screens/` = View (Compose). Obrazovky jen zobrazují `StateFlow` z ViewModelu a volají jeho metody. |
| **Otočení** obrazovky | Stav je ve ViewModelu (přežije rotaci), hodnoty formuláře, dialog i zobrazený měsíc v `rememberSaveable`. Na šířku se mění rozložení: dlaždice ve 4 sloupcích místo 2, statistiky ve dvou sloupcích. |
| **Noční režim** | `ui/theme/Theme.kt` – světlá i tmavá sada barev (paleta iOS). Řídí se systémem, nebo ručně přes ikonu ⚙ v horní liště (volba se ukládá do SharedPreferences). |
| **Recycler / Lazy view** | Hlavní obrazovka je `LazyVerticalGrid` (hlavička, souhrn a dlaždice návyků jako položky mřížky, 2/4 sloupce). |
| **Ukládání dat do JSON** | `data/HabitRepository.kt` + `data/HabitJson.kt` – návyky se ukládají do souboru `habits.json` ve vnitřním úložišti aplikace, čtení/zápis v korutině na `Dispatchers.IO`. |
| Navigace (navíc) | Navigation Compose – seznam → detail → formulář (`ui/HabitApp.kt`). |
| Testy (navíc) | `app/src/test/.../HabitStatsTest.kt` – 7 unit testů výpočtu sérií, úspěšnosti a týdenních součtů (JUnit). |

## Architektura
```
View (Compose obrazovky)  ──akce──▶  HabitViewModel  ──▶  HabitRepository  ──▶  habits.json
        ▲                               │  StateFlow<List<HabitUiState>>            (org.json)
        └────────────stav───────────────┘
```
- **HabitRepository** drží seznam návyků ve `StateFlow` a po každé změně ho uloží do JSON (Mutex brání souběžnému zápisu).
- **HabitStats** obsahuje čisté funkce pro statistiky (série, úspěšnost za 30 dní, týdenní součty, dny v týdnu).
- **HabitViewModel** z dat počítá stav pro UI (`HabitUiState`: splněno dnes, série, celkem) a nabízí akce
  `toggleToday`, `toggleDay`, `saveHabit`, `deleteHabit`, `setThemeMode`.
- **HabitApplication** vytvoří repozitáře jednou pro celou aplikaci; ViewModel je dostane přes `HabitViewModel.Factory`.

## Struktura projektu
```
app/src/main/java/com/example/habittracker/
├── HabitApplication.kt        – vytvoření repozitářů
├── MainActivity.kt            – vstupní bod, motiv (světlý/tmavý)
├── data/
│   ├── Habit.kt               – datový model návyku
│   ├── HabitJson.kt           – převod do/z JSON
│   ├── HabitRepository.kt     – načítání a ukládání habits.json
│   ├── HabitStats.kt          – výpočet sérií
│   └── SettingsRepository.kt  – uložená volba vzhledu
└── ui/
    ├── HabitViewModel.kt      – ViewModel + UI state
    ├── HabitApp.kt            – navigace mezi obrazovkami
    ├── components/Components.kt      – karta, kroužek průběhu, ikona, týdenní čtverečky
    ├── screens/HabitListScreen.kt    – obrazovka Dnes (souhrn + dlaždice)
    ├── screens/HabitDetailScreen.kt  – statistiky, grafy, měsíční kalendář
    ├── screens/HabitEditScreen.kt    – formulář nový/úprava s náhledem
    └── theme/                 – barvy (iOS), písmo Inter, ikony, motiv
```

## Formát dat (habits.json)
Dny se ukládají jako *epoch day* (počet dní od 1. 1. 1970):
```json
[
  { "id": 1, "name": "Cvičení", "description": "Aspoň 30 minut pohybu", "icon": "fitness",
    "colorIndex": 0, "createdDay": 20400, "doneDays": [20401, 20402, 20404] }
]
```
Soubor lze zobrazit v Android Studiu: *View → Tool Windows → Device Explorer →
/data/data/com.example.habittracker/files/habits.json*.

## Spuštění
1. Android Studio → **File → Open** → složka projektu.
2. Počkat na Gradle Sync.
3. Vybrat emulátor nebo telefon → **Run ▶**.
4. Pro otočení obrazovky v emulátoru zapnout *Auto-rotate* v rychlém nastavení.

Testy: `app/src/test/.../HabitStatsTest` → pravým tlačítkem → *Run*.

## Použité technologie
Kotlin 2.1, Jetpack Compose (BOM 2024.12), Material 3 + Material Icons Extended, písmo Inter, Lifecycle ViewModel 2.8, Navigation Compose 2.8, Kotlin Coroutines + StateFlow, org.json, JUnit 4.
