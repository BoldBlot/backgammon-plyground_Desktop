# Backgammon PlyGround for desktop: changelog

The bracket is the Android version this one was last brought up to date with.

## 0.3.0 (A0.9.0) — not released yet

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
