# Backgammon PlyGround for desktop: changelog

The bracket is the Android version this one was last brought up to date with.

## 0.7.1 (A0.11.20) — 2026-12-23

From the review of 0.7.0:

- **Fixed: the quick quiz could fail to open** ("Something went wrong", then an endless spinner). It started its first round before all of it was ready. The other views are safe from the same fault, and a test keeps them so.
- **My positions** shows the positions as the phone app does: a larger board, the play, the error and the score beside it, and all the labels in a row beneath. Tiles and the preview stay. **One Save button** for new errors, with the folder in a small list beside it, remembered.
- **Analysis lists** show a play and its error on one line; a click on a play opens both players' wins, gammons and backgammons, the level and the equity. Preferences → Analysis → Bar of the chances with every play brings the bars back.
- **Your place is kept**: a list keeps its selected rows, search, order and scrolling while another tab is on show; the list of moves in a review stays still when you click a row in it; the right button selects the row its menu is for.
- **Tabs** have visible edges, and a position's tab says its roll and score. A double-click or the right button renames one. The × comes up on another tab only where the pointer rests, so that a click meant to open a tab doesn't close it. Names are cut only when the row is full, the longest first. **File → Reopen last tabs** brings back the tabs of the last time, a match at its decision and with its name (not a quiz, a deep dive or a practice game).
- **One count of all background analysis** in the status bar ("Analyzing: 412 of 938"): imports, the game you play, queued decisions, folders. A click lists them, each with Stop.
- **Importing several files** asks once, with a list of the files and who you are in each.
- **Colours of mistakes** (Preferences → Display): PlyGround, XG, GNU or your own for inaccuracies, errors and blunders. The lists, the board's arrows and signs, and shared pictures follow them.
- **The list of moves in a review** has columns of their own for marks, luck, saved positions and the error. A mistake can colour its whole row (the Show menu, or Preferences → Display).
- **Every play open**: the analysis can show both players' chances for all plays at once (View menu, or Preferences → Analysis). A button beside Evaluate moves the analysis under the board and back.
- **Match details…** (right-click a match in the library, or the button in its preview) shows who played, when, the result and where the match came from. For an imported match the names and the date can be changed; a sync doesn't take such a change to the phone.
- **My positions can be filtered by the opponent's name**, in New errors and in the folders. A folder's positions are found through the matches in the library they come from.
- **Quiz record in the lists of positions**: after "Last quiz" the balance, and how often the answer was right, neutral and missed.
- **Dragging positions**: a label goes with the pointer and says what letting go does ("Move 2 positions to …"). New errors and marked positions can be dragged to a folder too, which saves them there.
- **Fixed: match and position files dropped on a window were refused.** This never worked before, on any window.
- **Match Library**: a Played column with the day of the match beside the day it was added, the analysis level instead of "yes", a small icon on imported matches.
- **Sub-tabs at the top of the side panel**: Review, Summary, Temperature map, Race, Practice rolls and Rolls that hit, also for a saved position and Set up position; the analysis queue joins them when it is open. They switch only what the side panel shows; the board stays. Each can be closed with its × and stays closed until a menu, the toolbar or the search opens it again. A click in the Summary's graphs goes to that decision on the board. A button takes the one on show out into a window. **Every window that came from a tab has a "Back to tab" button.** Race shows pip counts, the difference and crossovers while there is still contact.
- **The search is a field at the right end of the toolbar**, beside Preferences; both always have their room there. It (or Ctrl+K) finds settings too, and shows in grey what can't be done now, with the reason.
- **The toolbar** holds the actions of the Match Library and My positions, which saves a row. Quiz answers have Deep dive, Folders, Favourite and Delete there, with names.
- **Quiz**: while you think, the panel shows the keys and how the round has gone; a click on a mark goes back to that card.
- **Cube answers on the board**: a quiz's answers to a cube question are buttons on the board too ("No double", "Double, take", "Double, pass" and "Too good to double"; "Take" and "Pass"), as Preferences → Display → "Roll, Double, Undo and Done" has it. The keys 1 to 4 follow this order. **A click on the cube doubles**, in a quiz and in a game, where the usual question comes first.
- **The end of a quiz** shows how it went in the board's place: right, neutral and missed, every label whose share of right answers moved with this quiz (better or worse), your weak and strong labels over all quizzes, and the costliest mistakes.
- **A saved position shows its folders** at the top right corner of its row in My positions (with Tiles, in the preview), and when it is open. A click opens the folder.
- **Analyzing one decision again** asks only for the level it needs: the checker play's or the cube's. The queue does the same for several mistakes of one kind.
- **The learning tools' button in the toolbar has a name**, "Tools".
- **Fixed: a click on a label in the quiz statistics** opened My positions without filtering by it.
- **Statistics** says when imported matches are not counted and can count them with one click. A player's page names its two ratings and has two columns where there is room. Players has the same filters as Games. The dashboard shows each number once.
- **Status bar**: who is ahead in the race, the levels of the view on show with the cube's, and a hint in every view. **Fixed**: the score was turned round when the opponent was on roll; so were Bottom and Top in Race.
- **The window's title** names what is on show. The path above the side panel shows only where a view really comes from.
- **Dates** are written 2026-12-22 everywhere.
- **Right-click menus** have groups, with Delete by itself at the end. The Transcription menu shows only in Transcription. "Set up position" has one name everywhere.
- **Look**: no more lavender buttons and tooltips; Roll and Done stand out from Double and Undo; one height for text fields and one text size; point numbers and pip counts fit small boards; progress bars without the dot; short score labels under the Deep dive graph, and a grid that grows with the side panel; Summary's names no longer touch, and its views are a list where the tabs don't fit, the mouse wheel goes through its games; its colours follow the app's theme, not the system's.
- Sync with phone leaves the open lists open. The start page shows as many recent matches as fit.

## 0.7.0 (A0.11.20) — 2026-12-22

Brought up to date with Android 0.11.20 (builds 164 and 165):

- **Faster 2-ply, 3-ply and 4-ply searches with the same picks**: the networks use the processor's combined multiply-and-add instruction where it has one (AVX2 with FMA). Equities move by about 0.00001 at most. T-Roller's games are played exactly as before.
- **New option: Fast search (approximate)**, in Preferences → Advanced engine settings, off by default. A small network picks the 8 most promising plays of each roll inside the search, and the full network chooses among those. T-Roller's games use it too, on the processor: the GPU is not used while the option is on. Analyses made this way end in "prefilter".
- **The FSRS quick quiz can ask 10, 20, 30 or all positions** (Preferences → FSRS Quiz → Positions per quick quiz). Right-click the Quick quiz button in the toolbar to pick a number for one quiz.
- **Shared pictures**: a long engine description is drawn smaller when it would run into "boldblot.com".
- The GPU self-test runs once more after this update (the engine's code changed).
- **Licence notes**: the copyright holder is named as Mateusz Tunkiel, also in the notice that modified versions must show.

The interface, made for the mouse and the keyboard:

- **Tabs**: Match Library, My positions, Statistics, each match, each Deep dive, the quiz and Analyze Position open in tabs of the main window and keep their place. Ctrl+Tab steps through them, Ctrl+W or a middle click closes one. The three lists can have windows of their own (right-click the tab, or Windows → In its own window).
- **A path instead of the Back button** ("Match Library › Sage · 11 pt") above the side panel; Alt+Left goes back.
- **A start page** instead of an idle board: the unfinished match (continue or discard), a compact form for a new game with presets such as "7-point vs Expert", the recent matches, and what is due to study.
- **The toolbar** has two groups: places to go, and what can be done in the view on show. Small, medium or large icons, with or without names (Preferences → Display); the arrow at the right end of the tabs folds it away. Quick quiz shows a small red number when positions are due, instead of turning red.
- **The side panel can be dragged** wider or narrower, remembered for each kind of view; a double-click puts it back.
- **The status bar** shows the engine and level, what can be done here (View → Hints in the status bar), pip counts, score, and the XGID, which a click copies.
- **Menus**: a Go menu for all the steps with their keys, File → Open recent, clearer names under Analyze, View → Board only (Ctrl+B), and the open tabs under Windows.
- **Space** rolls and ends the turn, as Enter does, and **Backspace** takes back a checker. With "Show mistakes immediately", **Space** or **Enter** also closes the mistake and play goes on. On the start view **Enter** continues the match, or starts a new one with the last settings.
- **Page Down and Page Up** work as in XG: Page Down goes to the next decision or turn, Page Up to the previous one, and with Ctrl to the next and previous mistake (they were the other way round).
- Toolbar buttons show their shortcut when pointed at, and texts speak of clicks instead of taps.
- Match Library, My positions, Statistics and Summary no longer grow a little each time they are opened.
- **Right-click menus** on the board and the decisions of a review, on saved positions, and on the cards of My positions. In a game, the quiz and transcription the right button still takes a checker back.
- **Ctrl+K finds** a command, a match or a folder by a part of its name; **Ctrl+/ lists the shortcuts** of the view on show and the general ones.
- **Review**: the list of moves is compact and numbered by turn, with the game and a "Show" choice in one row above it. Each play in the analysis has a bar of its chances; the play picked shows them in numbers. The line between moves and analysis can be dragged, or the analysis goes under the board at full width (View → Review: analysis under the board).
- **Steps in a review**: first, previous, next and last in grey, the previous and next mistake in red, with a choice of whose. A strip under the board shows the errors of the game; a click goes there. Up and Down pick another play, Space shows the position before or after the move.
- **The summary** has its views as tabs, in a panel of the review or in its own window. A click in a graph takes the board to that decision or game. Copy puts the table on the clipboard as text.
- **Luck markers** can be chosen for good and bad luck, and the opponent's luck can be shown from your side (Preferences → Display).
- **Play from here** (Ctrl+P): a game against the computer from the position in a review, in My positions or in Analyze Position, either side, in a tab of its own. It counts in no statistics, files no errors, and leaves a match in progress as it is.
- **Analysis queue**: decisions of a review, or all your mistakes in a match, can be queued for a deeper analysis, done in the background while you play or review (right-click a decision, or the Analyze menu; Windows → Analysis queue).
- **Analyze Position**: setup and result together. The left button places the bottom player's checkers, the right button the top player's; a click on the dice, the cube, a score or a name changes it on the board. The XGID is always there to copy, type or paste. Quick scores as in XG (U, D, S, G) and your own.
- **Race window** (Study → Learning tools → Race): pip counts, effective pip counts, wastage, and the Keith, Thorp and Trice rules, for the position on the board.
- **Match Library**: a search box (Ctrl+F) and small lists instead of the filter dialog, columns that can be resized, moved and chosen, favourites and statistics with a click, and a preview of the selected match with the errors of each game and the biggest mistakes, which open the review there. The import dialog lets you choose the analysis level for each player, with an estimate of the time. A single imported match opens in a tab.
- **My positions**: a table or board tiles instead of cards, with a preview of the selected position; the actions in the toolbar and the right-click menu; filters in the sidebar with counts; positions and folders can be dragged. A click selects, a double-click opens.
- **Quiz**: Enter or Space ends the turn and goes on, Backspace takes back a checker, the number keys answer a cube question and grade the answer. The set-up is a compact form in two columns, and the header shows the question, the score and a progress bar.
- **Statistics**: a dashboard that uses the width of the window, or the cards in two columns. Filters in one row, with a choice of opponent and the last 10, 25 or 50 matches. Pointing at a graph shows the match, a click opens it. Players are a table that can be sorted.
- **Temperature map and match equity table** have windows of their own, which stay open and follow the position or the score on the board.
- **Deep dive**: the side panel as in the other views. After a run the settings fold into one line, the grid comes first, and Up and Down step through the versions on the board.
- **Preferences**: a search box (Ctrl+F) finds a setting on any page, checkboxes stand before their labels, the help is one line with the rest behind "?", and each page can go back to its defaults.
- **Clear data…** (Preferences → Data and help) has everything that can be cleared in one dialog, with how much there is of each.
- **Analysis levels** are chosen from the same list everywhere, with the time a decision takes once the speed test has run.
- **File dialogs** are the system's own, show the right file types, and remember the last folder for imports and for exports.
- **Welcome** fits its window without scrolling.
- **Transcription**: the actions are in the toolbar and the Transcription menu, with keys (Insert, Delete, Ctrl+Delete, N, G, Ctrl+I). The turns are a numbered list that uses the whole panel, and a roll can be picked from a 6×6 grid as well as typed.
- **Fixed**: "Delete all matches" also deleted the finished games of the match in progress.
- Chosen chips have an outline and stand out on every background.
- **Deleting a match can be undone** for ten seconds, with the bar below the library or Ctrl+Z.
- **All lists** work with the keyboard: arrows, Enter, Delete, Ctrl+A, and typing a name. Match and position files can be dropped on any window.
- **Playing**: the moves of the game stand beside the board, and a click looks back at one. Names, score and pips are smaller and shown once, so the board is larger. Hints take one line a play. Roll, Double, Undo and Done can be on the board, in the side panel or both, and the other buttons can move to the toolbar (Preferences → Display).
- **Smaller buttons, chips, menus and lists**, sized for the mouse, with checkboxes instead of switches. Preferences → Display → Size of buttons and lists has the larger size, for a touch screen.
- **Dialogs** have ordinary buttons at the bottom right. Enter presses the main one, Esc cancels, the first field is ready to type in, and the board's shortcuts rest while a dialog is open.
- Menus of the right button open at the mouse pointer.
- The played move of a saved position is readable in the dark theme; long choices in Preferences wrap; the last label of the Deep dive graph stays inside it.

## 0.6.4 (A0.11.18) — 2026-12-21

Brought up to date with Android 0.11.18 (build 163), and one fix:

- **Deep dive board fix**: opened from a match review, Analyze Position or My positions, the Deep dive showed no board (the name strips above and below it left the board no height). The board is sized as in the other views.
- **Faster fast searches (2-ply, 3-ply and 4-ply "fast")** for checker plays: the funnels keep fewer candidate plays, and the 4-ply stage skips the least likely branches. On 4,600 checker positions, 4-ply fast is about 2.5× faster and 2-ply and 3-ply fast about 1.5× faster, with the same pick on 98% to 99.6% of positions.
- **Fast 3-ply and 4-ply cube decisions in matches are more accurate and 4-ply is faster**: they no longer go through 2-ply, whose results were off in a way the 1-ply and 3-ply results are not.
- **Cube decisions at T-Roller 48 are about 1.4× faster** and slightly more accurate: clear decisions are settled sooner.
- **Checker plays at T-Roller 48, 144 and 288 are about 1.27× faster**: plays that are clearly behind after a batch of 36 games stop being played out.
- Games that are the same on both sides are evaluated once, which saves a few percent at every deep depth. Results are unchanged.
- The GPU self-test runs once more after this update (the engine's code changed).

## 0.6.3 (A0.11.17) — 2026-12-20

Linux and Windows. Brought up to date with Android 0.11.17 (builds 152 to 162):

- **Background analysis no longer slows foreground work**: the search's worker pool is kept per priority class, so background (lower-priority) analysis and foreground analysis each use workers at their own priority (same results).
- **Faster search with the same numbers**: tiled forward pass, level-by-level search trees, repeated positions expanded once, a shared cache of network outputs, and a persistent worker pool (bit-for-bit identical results, verified by `ptd_check` at both CPU levels).
- **T-Roller speed-ups and Fast T-Roller**: closed-form match cash point, shared first-two-turn trees, batched 3-view cubeful net evaluation, GPU group sharing and persistent GPU worker pool, plus the opt-in **Faster cube decisions with T-Roller** setting (early stopping once the decision is clear, compact-net luck term; marked in the analysis label).
- **GPU check tie fix**: the thrown roll is always played low die first on the processor and in the GPU self-test, so exact-value ties agree.
- **Align Quick Quiz & waiting count** (Settings → FSRS Quiz): Quick quiz asks the Due order while aligned; the toolbar button shows solid red (`BrandRed`) when positions are waiting, white with a green outline when clear, and can optionally show the waiting count in place of the bolt.
- **Quiz first-answer scoring & statistics**: only your first answer to each card in a round counts in the score and statistics (repeats are marked as practice; optional toggle to include repeats).
- **Quiz answers crash fix**: safe move application and answer-group lookup for earlier answers and detached/set quizzes.
- **Player profiles** (Statistics → Players, schema 16 `playedAt`): searchable two-pane list with rating, PR, statistics, alias/merge editing, and import name recognition. Sync stays on protocol 1.
- **Statistics, Training & Display**: last 100/500 XP period filters and rolling XP PR chart; Custom feedback error threshold; unlimited games vs 4-ply accuracy; Unlimited/Custom positions kept; **Show Played/Best buttons** setting (off by default in games, reviews, New errors and My positions; always shown in quiz results); player names used in place of "You" / "Opponent" where appropriate.
- **Safer image sharing**: share and copy actions log and report failures cleanly without crashing.
- **Filter & resize fixes**: Match Library Filter disables "Clear all" when no filter is active; Deep dive menus and dialogs stay open when resizing the window across its layout breakpoint.

## 0.6.2 (A0.11.6) — 2026-12-18

Linux and Windows. Brought up to date with Android 0.11.6 (builds 147 to 151), and the desktop issues on the board's Reviewed list (#15 to #23):

- **Cube information** (#15, #17): the cube window lists both players, as XG's does: Take Point, Double Point, Cash Point and Too Good Point
  (dead and live cube), the gammon and backgammon ratios, side by side in a wide window. The cube table shows the **cubeless equity** as XG's
  panel does: a bar from -1 to +1 with N (now) and D (after a double and take).
- **Swap players** (#20): Analyze → Swap players turns the Review's board round (the player at the top, the opponent at the bottom; colours,
  names, score, dice, cube, arrows and pips follow). Temporary: gone when the review closes.
- **A match from the Match Library opens at game 1** (#19).
- **XG's icons on an imported .xg match** (#23): only the plays XG's Rollers evaluated show the XG icon (4-ply plays beside a Roller did), the
  opening book shows a book and a rollout a die.
- **Deep dive from the Review** (#22): a chip and Analyze → Deep dive… for the decision on the board.
- **Who acts is plain** (#16): the player to act has a worded mark by the name: "On roll", or "Take or pass?" after a double.
- **The mouse wheel steps through the plays** (#21) of a candidate list (at the first and last play it scrolls the page again).
- **Quiz grades and FSRS states as labels** (My positions, Learned, the Quiz menu): Again, Hard, Good, Easy; New, Due, Mastered, Leech; a sort by
  grade. Never stored: worked out from the answers. **Quick quiz turns red** while today's quota of new positions is open, the grade buttons
  have an outline, and **FSRS Quiz settings** have one Easy | Good | Hard time bar (Hard now starts at 30 s). No change to the database or the sync.

## 0.6.1 (A0.11.1) — 2026-12-18

Linux and Windows. Brought up to date with Android 0.11.1 (build 146), and the video player is LGPL now:

- **Spaced repetition, more**: **Bring missed positions back** (a switch in the Quiz menu): a position you miss, or grade
  "I guessed", returns three cards later, up to three times in the round. A position you have **mastered** (it will stay in
  your memory for months, and you have not missed it for six months) moves to Learned instead of the balance rule, or you
  get a **Move to Learned** button; Settings → FSRS Quiz has **Mastered** and **Recurring trouble** (a position forgotten
  4 times by default shows a badge, with **Add a note** and **Tweak it**) and **Flip the board at random**. A repeat in
  the same session is never graded Easy. The quiz statistics count the positions in recurring trouble, and read the answers
  more lightly. No change to the database or the sync.
- **The video player has no GPL code**: the AppImage and the Windows packages carry libmpv built from mpv, FFmpeg and
  libplacebo under the LGPL, and dav1d (BSD), instead of a GPL build; the licence texts come with the packages and the
  About screen names them. Video no longer needs `vulkan-1.dll` on Windows. The .deb still uses the system's libmpv.
- A recording in several files has a **timeline** over its files (`TimelineMap`) without joining them; nothing in the
  screens uses it yet.

Not taken: nothing, except the phone's own layout parts.

## 0.6.0 (A0.11.0) — 2026-12-18

Linux and Windows. Brought up to date with Android 0.10.18 to 0.11.0 (builds 140 to 145):

- **Learning tools** (Study → Learning tools, and the open-book button in the toolbar): the **Temperature map**, what each
  of the 21 next rolls is worth with its best play (XG's Dice Distribution) as a map, a list and a graph, before the roll or
  after a move, at 1-, 2- or 3-ply; **Practice good / bad rolls**; and **Mark the rolls that hit**. They open in the side
  panel beside the board, from a game, a review, Analyze Position and a saved position; tap a roll to see its play on the
  board. Looking at the values of a decision you have not finished counts as a hint. The Match equity table is in the same
  menu now. Settings → Learning tools: depth, what counts as a joker, colour steps and palette, numbers on the map.
- **Spaced repetition** (FSRS): a new quiz order, **Due**, asks the positions about to slip from memory, then new ones. The
  answer shows "Next review in N days" and the grades **I guessed**, **Felt hard** and **Easy**. Settings → **FSRS Quiz**,
  and a Spaced repetition card in the quiz statistics. Each answer keeps the time it took and its grade (database schema 15);
  both sync with the phone, and the phone and the desktop agree on the schedule.
- **Timed quiz**: a countdown per position (5 seconds to 10 minutes); out of time counts as missed, with no equity lost in
  the averages; "Include the results" decides whether it is kept. The clock stops while the window is minimized or
  Preferences is open.
- **My positions has a limit**, 1000 to start with (Settings → My positions); at the limit errors stay in New errors, and
  saving or importing says why.
- The quiz analyzes again positions below its standard also with PureTD's compact net.

Desktop's own: the learning tools take the side panel instead of a separate screen; the grade buttons have no keyboard
shortcuts.

Not taken: nothing, except the phone's own layout parts.

## 0.5.4 (A0.10.17) — 2026-12-15

Brought up to date with Android 0.10.17 (build 139), and the GitHub issues #10 to #12:

- The **cube table** shows the gain as well as the loss, as XG does (#12): every row is set against the best action,
  and a row better than the recommended one shows its gain in grey with a "+". A take decision lists the doubler's rows
  (No double, Double take, Double pass), with the answer's row carrying the taker's error and a "Best answer" line. The
  same in shared pictures and in the Deep dive.
- The **chosen level is easy to see** (#11): in the Evaluate and Analyze again dialogs, and wherever the app has a row of
  equal chips, the chosen one is filled and has a check mark.
- **Evaluate** asks only what it needs: one move (or several picked moves) shows the checker play depth, a cube decision
  the cube depth. Analyze Position does the same by whether the position has dice. T-Roller is offered in matches only,
  as before.
- The right-click menu **Evaluate this move at** has a border and a shadow, the level icons (the plies and the T-Roller
  icon) and a check mark by the level the move was evaluated at (#10).

## 0.5.3 (A0.10.16) — 2026-12-14

Linux and Windows. On Windows this follows 0.5.1, so it also brings what 0.5.2 added.

Brought up to date with Android 0.10.14 to 0.10.16 (builds 136 to 138):

- A new **summary**: a Game and a Match side, with tables and charts for winning chances, equity, errors, luck and dice.
- **Analysis level icons** beside each candidate move and on shared pictures, and XG icons for imported XG Roller
  analyses.
- **Your name** replaces "You" in summaries, shared pictures and chart legends; the computer is named by engine and
  level (for example PureTD Advanced). Shared pictures of game decisions name the engine and depth. .mat files are as
  before.

Not taken: what concerns turning a phone and portrait layout.

Desktop's own:

- Ctrl- or Shift-click several moves in the candidate list, then **Evaluate N moves** searches only those; or
  right-click and pick a level (review, Analyze Position, My positions and the quiz).
- The quiz lists **every legal move**; those the saved analysis doesn't keep are searched at 1-ply for the list.
- The **summary opens in its own window**, with the board usable beside it, also at the end of a game. After a game the
  board shows **Next game** (or New match), so closing the summary leaves you the way on.
- A **Windows** menu (Summary, Match Library, My positions, Statistics) and a **Summary** button in review.
- In the Match Library, the right-click menu of a selected row acts on the whole selection (delete, favourite,
  statistics).
- Opening the Match Library, My positions or Statistics again brings that window to the front; **Esc** closes it.
- Esc no longer leaves a match review. In review the Checker, Cube and Evaluate buttons stay put while the analysis
  scrolls.
- Summary charts and wide tables scroll with the mouse.
- Pictures copied or saved on Linux have their text again (title, moves and equities could be missing).
- Video (File → Transcribe video): a seek bar to click or drag to any point of the current file; a button turns the
  picture 90° at a time; the mouse wheel or a zoom bar (1× to 8×) zooms in, a drag moves the zoomed picture and a
  double-click shows the whole frame again. Rotation and zoom are remembered for each video.
- "Home boards on the left" is in the View menu instead of the transcription panel; outside a transcription it turns
  the board for the whole app.

## 0.5.2 (A0.10.13) — 2026-12-13

Linux only for now; Windows stays at 0.5.1.

Brought up to date with Android 0.10.10 to 0.10.13 (builds 132 to 135).

Desktop's own:

- **File → Transcribe video**: enter a match turn by turn (dice, moves, cube, resignations), with **no video** or a
  **basic video** player beside the board: play and pause, a second or a frame back and forth, speed, previous and next
  move, several files played as one, and a window of its own if you undock it.
- Ending a turn (click the dice) marks where it ends in the video. In review, picking a move shows that moment, and
  **Follow video** moves the board as the video plays.
- A transcribed match goes to the Match Library like an imported one. **Transcription view** opens it again with its
  video and times; an imported match can get a video there too.
- **Match the board's colours to the video**: click five spots in the picture.
- **eXtreme Gammon's transcription keys**, all listed in a **Transcription** menu: double, take, drop, beaver, resign
  (also the whole match), take back a turn (T), undo, enter an illegal move (I), set up the board by hand (E), the fan (F),
  random dice (R), help with the decision (H), moving through the match, and more. Ctrl+click moves by both dice; right
  click takes a checker back, or swaps the dice.
- Its options too: play forced moves, end the turn without confirmation (after a wait, if wanted), click anywhere to end
  it, show move help, a broadcast banner, change the score, beavers in money games.
- Home, End, Page Up and Page Down also move through a match in review.
- The video player is libmpv: the .deb installs it as a dependency; the AppImage carries it.
- Fixed: after some dialogs closed, keys did nothing until a click in the window.

From Android:

- A match file with an **illegal play** now imports: the play is kept as written, marked as illegal, and not counted in PR
  or errors. That includes Snowie's "Illegal play (…)" mark. A .mat file from eXtreme Gammon with a game resigned after a
  roll ("???") imports too.
- **Import** a match as **Neither** player: it is listed by both names, stays out of your statistics, and nothing in it
  counts as yours. New errors gets both players' mistakes, or none.
- **Imported matches get their dice luck**, worked out in the background; matches imported before get theirs too.
- Importing: the players' names now come from the score line.
- New under a cube analysis: **Cube points** and, in races, **Race counts** (Keith, Thorp, Trice).
- New in the Edit menu: **Copy text diagram**, **Copy board picture** and **Copy board with top 5**; the Deep dive chart and
  grid can be copied as well as saved.
- New in the Analyze menu: **Analyze this decision**, what **Previous/Next** stop at, and the **match equity table**, in a
  window of its own.
- New: **Resign match** (Game menu; counts as a loss), and **automatic doubles** in unlimited games.
- Game and match summaries and Statistics show the **luck-adjusted result**.
- New label **Missed slot**; quiz statistics show answers per day, week or month.
- With manual dice, the board now shows while the opening roll is asked for.
- The board, game screen and summaries show **your name** (Preferences → Data and help) instead of "You", and the bot's
  name ("PureTD World Class") instead of "Computer". An imported match shows both names from its file (matches imported
  earlier: import them again for your side's).
- Sync with the phone: needs the phone's 0.10.13 or newer to carry matches with illegal plays or imported as Neither
  correctly.
- Not brought over: the phone's QR scanner and its Sync with desktop screen (the desktop has its own).
- Smaller download and installed app: only the icons the app uses are packaged.
- Known: a .mat file cannot record an automatic double, so such a game exports with the cube starting at 1.

Desktop only:

- **Players' names** and scores now stand above and below the board, against its right edge. A die marks the player on roll;
  with a double on offer, "Take/pass?" marks the player who has to answer. They replace the faded blank dice, and the
  highlight on the game's player cards. Preferences → Display sets their size.

## 0.5.1 (A0.10.9) — 2026-12-08

- **Windows beta:** the first Windows version, as a portable .zip and an .msi installer. From here on it follows each Linux
  version once that has been tested on Windows.
- Fixed: starting the speed test from the Welcome screen showed "ComposeContainer is disposed".
- After updating from 0.5.0, the GPU check has to be run again before the GPU games come back on.

## 0.5.0 (A0.10.9) — 2026-12-08

First offered as experimental beside 0.4.2; now the current Linux version.

- **New: sync with your phone** (File, Sync with phone). The computer shows a QR code, the phone scans it with "Sync with
  desktop" on its main menu, and the Match Library and its analyses, errors, My positions, folders, sets, quiz history,
  your labels and board designs are brought up to date in both directions. It needs Backgammon PlyGround 0.10.9 or newer
  on the phone.
- The two talk directly over your own network, encrypted with a key that is only in the QR code. Nothing goes over the
  internet, and the computer listens only while the sync window is open.
- **Deletions are synced too**, including *Clear match history* and *Delete all positions*: what you cleared on one
  device is removed from the other at the next sync. The limits (Match Library, Learned, New errors) stay each device's own.
- A match in progress is not synced. A position's ID tag can differ between the two devices.
- **Going back to 0.4:** this version changes the database, and 0.4 cannot open it afterwards. Your data as 0.4 left it is
  copied first, to `plyground-before-sync.db` in `~/.local/share/BackgammonPlyGround`. To go back, quit, delete
  `plyground.db`, `plyground.db-wal` and `plyground.db-shm` there, and rename the copy to `plyground.db`.

## 0.4.2 (A0.10.8) — 2026-12-08

Brought up to date with Android 0.10.8 (builds 125 to 130; Android 0.10.3 to 0.10.8).

- **Fixed:** checker mistakes judged as you played (as with Show mistakes immediately) were not saved to My positions or
  New errors. Add earlier ones with Save in the match review.
- **Background analysis** keeps the GPU whenever nothing else is searching, so the last decisions of a game or match finish
  sooner.
- **Races:** 3-ply is the new default for the deepest race search (Preferences, Analysis). The setting starts at 3-ply once:
  if you had picked a depth, pick it again.
- **Deep dive, grid of two changes:** its options sit just above the grid (Colour, Lead, Equity, Within); Equity is new.
- **Deep dive, Preferences:** Grid fill shows how close the other followed plays are (Solid, Fixed bars, Expandable bars,
  Blocks), and Colours has palettes for colour blindness (Red-green, Blue-yellow) and a Custom one.
- **Quiz:** clicking an empty point (or an opponent's blot) makes that point, and clicking the bear-off tray bears off as
  many checkers as the roll allows.
- **My positions:** Move and Copy to folder, for selected positions or the whole list as filtered. A new folder's name typed
  but not added with + now counts too.
- A Clear button beside Filter while a filter is on; the filter shows as 12/140 and the sort button uses short names.
- **New Best opponent:** now T-Roller 48, so it thinks longer.
- The 3/36/7 and 3/144/7 depths are gone from Training and Autofinish.

## 0.4.1 (A0.10.2) — 2026-12-05

Brought up to date with Android 0.10.2 (builds 121 to 124; Android 0.9.40 to 0.10.2), and the tester's requests of 5 December.

From Android 0.9.40 to 0.10.2:

- **PureTD is now the only engine:** GNU Backgammon and Open Sage were removed (code, data and settings), as the PureTD licence
  requires. A match in progress against either carries on against PureTD; past matches keep their opponent's name, and analyses
  they made stay as they are. The JNI libraries export only their JNI entry points.
- **Races in games:** once contact is broken, checker plays are no longer played out (T-Roller); "Races" in Preferences, Analysis
  sets the deepest search (4-ply by default, 3, 2 or 1-ply) for the computer's play and the analysis during a game.
- **My positions → Export** writes a text file with one XGID per line (positions only, no analysis or notes). Files exported before
  still import.
- **Analyze Position:** the analysis settings fold behind an "Analysis settings" button, with the current setting shown beneath.
- **Deep dive:** a second click on the selected version's row folds its details.
- Luck ratings in the game summary: Very lucky, Lucky, Average, Unlucky, Very unlucky.
- About: the PureTD version, and the Kazaross XG2 match equity table's notice in full.
- PureTD's move generator updated to Alex Strehl's current release (no change in play; the GPU check runs once again).
- The board designer's preview shows the highlight colour; the board preview's checkers each have their own pattern.

Desktop only (the tester's requests):

- **Right click** on the board takes back the last checker moved, as in eXtreme Gammon: in a game, in Analyze Position's
  Your decision, and in the quiz.
- **Edit → Copy position (Ctrl+C)** copies the position as eXtreme Gammon does: the XGID, the score, the board in text, the pip
  counts, the cube and who is on roll, then the plays or cube actions shown, with their chances. Ctrl+Shift+C still copies the
  XGID alone. Also in the Deep dive's menu.
- **Who is on roll:** where a position has no dice (a cube decision), two faded blank dice stand where the player on roll's dice
  would be: Analyze Position, My positions and their lists, the review, New errors and the Deep dive.

Not taken over: removing GNU Backgammon's and Open Sage's files from the data folder (the desktop never put them there).

## 0.4.0 (A0.9.39) — 2026-12-02

Brought up to date with Android 0.9.39 (builds 82 to 120; Android 0.9.1 to 0.9.39).

From Android 0.9.1 to 0.9.39:

- **Deep dive** (new): one position analyzed in versions that differ in one thing (a checker, several checkers, the score, the cube; two changes at once, with a grid), following up to four plays or cube actions in their colours through them. Opens from Analyze Position (Analyze, Deep dive…), a review, New errors, My positions, the quiz and a set; the chart, the grid, the version's details and an initial pass (1-ply by default) that shows the whole chart early; cube decisions in the Full, Double / No double or Take / Pass views. Save to set keeps the whole deep dive, and the set's Deep dive button opens it again. Share saves the chart or the grid as one picture.
- **Searches:** Standard, Pruned and Fast depths (Fast is the default of a new installation); T-Roller (Truncated Roller) replaces the X/YY/Z searches in matches: checker play at 4-ply fast, then short played-out games for the closest plays; cube decisions at 3-ply, then games when close. In match play every position after a play is valued with the cube inside the search (about a third less loss per decision at 3- and 4-ply). A game won whatever is played at double match point no longer waits for a deeper search. "Slow analysis modes" in Advanced engine settings (off) hides 2-ply and deeper Standard and Pruned. Every saved analysis was marked obsolete once.
- **GPU games** (experimental, Advanced engine settings): T-Roller's games can run the network on the graphics processor through Vulkan, with the processor's values bit for bit, after a GPU check on this computer (it refuses a setting that is not exact and faster than the processor). GPU load limit, the GPU for the background analysis, threads during a game. Built where libvulkan is installed (`libvkgames`); without it the games stay on the processor.
- **Game quiz:** a quiz on the decisions of a saved match (close decisions, errors made in the game, any; whose; cube or not; how many); Quiz this match in a match's menu, the review and the summaries; Review the opponent's moves and Analyze match. **Quiz a friend:** nothing is written to the positions. Leaving a quiz under way asks first.
- **Quiz:** statistics (right rate, streak, average error, checker against cube, match against money, rolling average, hardest folders and labels; Statistics window, Quiz switch); Analyze again what is below the standard and an own quiz standard (Preferences, Quiz); Analyze ahead and My answer goes first; neutral and trend chips; your earlier answers listed.
- **Match Library:** a filter and a favourite star; **Sets** (a switch at the top): a series of positions imported together (pasted or from a text file), each opened like a folder's position, analyzed in the background, with their own quiz.
- **Lists and positions:** New errors, New Marked, Learned and a folder's positions as one layout with the side column, played / best line, Undo on delete, Previous and Next through the list; a position opens as New errors does, with Modify position (a new position in Analyze Position from this one).
- **Review:** Arrows / Board and Before / After buttons above every list of plays; chances (win, gammon, backgammon) always under plays and in the cube table; luck markers (a horseshoe for a lucky roll, 💩 for an unlucky one); long press (here: right click on a play's row) searches a play to full depth.
- **Analyze Position:** the cube decision is made with chips on the board (No double / Double, Take / Pass).
- **Speed test:** rewritten (six reference positions from real matches, steps one level at a time, a custom test), budget chips, and the time per analysis beside each depth in Preferences, Analysis.
- **Data and help:** Being analyzed now (every search named, each with Stop).
- **Pictures:** chances under the plays, depth groups, Light or Dark (Preferences, Display, Shared pictures). "Money" is now "unlimited" in games and labels.
- **Licence:** an additional term under section 7(b) of the AGPL: modified versions must show "Based on Backgammon PlyGround by Bold Blot (boldblot.com)" in their About or credits.

Desktop only:

- The Deep dive, a set and a game quiz open on the main board like Analyze Position; share saves a picture to a file. The lists in My positions follow Android's layout (click opens; right click or a long press selects).
- The speed test never pauses for a warm computer (there is no thermal reading); the GPU check is tied to this CPU and the GPU code.
- Databases of 0.3.0 and earlier migrate in one step (version 8 to 13).

Not taken over: Android's intents (another app sending a set or a position), Opposite swipe (touch only), the thermal pause, and the portrait layouts.

## 0.3.0 (A0.9.0) — 2026-11-15

Brought up to date with Android 0.9.0 (builds 72 to 81), and the second round of comments. Includes 0.2.1, which was not released.

From Android 0.8.9 to 0.9.0:

- **Licence:** GNU Affero General Public License, version 3 or later (was GPL v3 or later). GNU Backgammon's code stays GPL v3 or later.
- **PureTD in matches:** the search picks each side's moves by match-winning chance, not money equity. The match equity table is Kazaross XG2. A take that leaves a free redouble is valued as such, and a free double is never shown behind No double.
- **Searches by played-out games** for match play (Preferences, Analysis: Match play), with a progress card at the bottom of the window. Past a time limit it offers to keep waiting or stop; a stopped search is marked incomplete. New opponent: New Best (experimental).
- **New installations** start with the compact 4L network and played-out games for matches. Existing settings are kept.
- **The engine speed test** also times the game searches and recommends match settings.
- **Training:** a missed double shown in training waits for Continue before the dice are rolled. The mark works while a mistake's card shows. The computer's roll shows before its move is worked out.
- **Faster:** the computer's cube check takes the 2-ply shortcut, Grandmaster's search is reused by its analysis, and bear-offs inside the bear-off table stay at 1-ply.
- **Imports:** .xg files with eXtreme Gammon's analysis (Analyze, Restore original analysis puts it back after Analyze again). Several match files at once. Games that can't be replayed are left out and listed. In .mat files, "Cannot Move" and "Losses N points" are read.
- **Quiz:** neutral answers (Preferences, Quiz: "A neutral answer is"), trend labels (Improved, Same, Worse, Well done), and the verdict and trend as chips.
- **Analyze Position: your decision.** Set up | Your decision under the board: enter either side's play by clicks or drags, or the cube decision, and "Double offered". The analysis searches your play as deeply as the best.
- **My positions:** plays set by hand (played, my answer) are searched as deeply as the best; whole cube answers (No double, Double/take, Double/pass).
- **Pictures:** the decision made is tinted by its error level; the footer names the network and boldblot.com.
- **Move list:** a line where the shallower plays start.
- **Error report:** lists every setting; also in About.

Desktop only:

- **Help, Check for updates** reads a small file on boldblot.com and says whether a newer desktop version is out. It fetches only that file and sends nothing about you.
- **Light or dark:** View, Theme (or Preferences, Display, Colours): as the system, Light or Dark. The menu bar and its menus follow it, with unavailable items grey; before, on desktops with a dark system theme (Cinnamon, GNOME) the menus took the system's colours and unavailable items looked like the rest.
- **Paste and the command line:** text with one position in it (an XGID anywhere in it) opens Analyze Position, from Ctrl+V, from a command-line argument, or from a second copy of the app.
- **Menus:** Analyze now and Stop analysis work in Analyze Position (they were greyed out). In a review, Analyze has Restore original analysis for matches from .xg files.
- **File, Import matches** takes several files at once, .mat or .xg; dropped files and files handed to the app work the same way.

## 0.2.1 (A0.8.8) — not released; came out as part of 0.3.0

Brought up to date with Android 0.8.8, and the first round of comments on 0.2.0.

From Android 0.8.7 and 0.8.8:

- **New PureTD networks:** new wide 5L networks and a compact 4L pair, chosen in Preferences, Advanced engine settings. An analysis with the compact pair is recorded as "PureTD 4L".
- **Cubeful checker play in money games**, on by default, with a toggle beside the network choice. Matches are unchanged.
- **Faster background analysis:** a cube decision that 2-ply settles by a wide margin isn't searched deeper. Analyze again always uses the full depth.
- **Match Library:** a progress bar and "Analyzing: n of m decisions" under a match being analyzed.
- **Clicks on the board:** the bear-off tray bears off the most checkers; an empty point or an opponent's blot makes that point, if the dice allow it.
- **Me first in .mat files** (Preferences, Data and help): on by default, you are Player 1 in exports and the first player on import. Turn it off for the old order.

From the comments:

- **Ctrl+V pastes an XGID** or GNU ID from anywhere on the main window into Analyze Position, which also has a Paste XGID button. In a text box, Ctrl+V still pastes into the box. Something that isn't a position leaves you where you are, with a message.
- **Review:** the button beside Checker and Cube is now **Evaluate**, replacing the one that opened Analyze Position. It asks for the engine and depths, then evaluates that one move or cube decision again.
- **Menus:** unavailable items are a lighter grey.
- **My positions:** the cube in a thumbnail is half the size, with its number at 8 sp, the one exception to the 14 sp minimum.

## 0.2.0 (A0.8.6) — 2026-11-07 (packages uploaded, not linked from the website)

A desktop application's layout, in place of the phone's screens.

- **It opens on the board**, with the new game options beside it. An unfinished match shows on the board, with Continue match first.
- **One main window:** menu bar, toolbar, board, side panel and status bar. Playing, reviewing, analyzing a position and the quiz all happen there, on the same board.
- **Seven menus** reach everything: File, Edit, View, Game, Analyze, Study, Help. New shortcuts: Ctrl+N, Ctrl+S, Ctrl+E, Ctrl+Z, Ctrl+comma, Ctrl+1, 2 and 3, F1, F9, H, M.
- **Separate windows:** Match Library (a sortable table), My positions (a tree of folders beside the positions) and Statistics stay open beside the board. Click selects, Ctrl and Shift select several, a double click opens on the main board, the right button gives a menu in the library and the folder tree. Ctrl+W closes them.
- **Dialogs:** Preferences (all settings groups in one dialog), Quiz setup, Speed test, About and Welcome.
- **Review:** the move list and the analysis show together in the side panel; Played/Best and the view chips sit under the board.
- **Analyze Position and saved positions:** tabs in the side panel (Setup or Details, and Analysis).
- **Status bar:** short messages, analysis progress with Stop, and Autofinish.
- The side panel is on the right by default; View can hide it or move it.
- **Text:** nothing smaller than 14 sp, the board's point numbers, the chart labels and the menu bar included.
- **Back button:** a view opened over another one (a review over the game, say) has a button back to it at the top of the side panel, on the toolbar and in the Game menu.
- **Board and panel:** dice 20% smaller, more room between chips, your score at the bottom of the side panel, Quick quiz on the toolbar.
- **Review:** an Analyze Position button beside Checker and Cube opens that position in Analyze Position, sides as on the board, with a button back to the review. The computer's own move is tagged "computer" in the list, not "you".
- **Switches** sit right before their text, like radio buttons, instead of at the far side of the window.
- **The computer's decisions are analyzed by default**, at the same depths as the player's.
- **About:** points to this project's own source code, and says that one Open Sage file is changed for the desktop build.
- Gone: the Home screen, Back arrows, ⋮ menus, the portrait layout for tall windows, touch-sized minimum targets.
- **Fixed:** the quiz could crash on opening, when its first question was asked before its list of seen positions existed.

## 0.1.0 (A0.8.6) — 2026-11-07 (git tag v0.1.0, not released)

The straight copy of the Android app (commit 80fe819, 0.8.6, build 69), playing, reviewing and analyzing in a window on Linux.
