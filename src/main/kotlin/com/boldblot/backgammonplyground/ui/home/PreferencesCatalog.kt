package com.boldblot.backgammonplyground.ui.home

import com.boldblot.backgammonplyground.core.XgRules
import com.boldblot.backgammonplyground.data.NEW_INSTALL
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.data.TrainingPlan
import com.boldblot.backgammonplyground.ui.components.GAME_SEARCH_NOTE

/*
 * What Preferences holds: each setting's name and help (shown on its page and found by the search box), and what
 * "Restore defaults" puts back on a page.
 */

/** The pages of Preferences. */
enum class SettingsGroup(val title: String) {
    TRAINING("Training"), ANALYSIS("Analysis"), ENGINE("Advanced engine settings"), PLAY("Play"), DISPLAY("Display"),
    QUIZ("Quiz"), FSRS_QUIZ("FSRS Quiz"), POSITIONS("My positions"), DEEP_DIVE("Deep dive"), LEARNING("Learning tools"), DATA("Data and help"),
}

/**
 * A setting of Preferences. [help] is one short sentence under it and [more] the full text behind its "?" button;
 * [also] is searched too (the names of its choices). A setting that shows only with another one is [under] that one.
 */
class Pref(val page: SettingsGroup, val name: String, val help: String = "", val more: String? = null, val also: String = "", val under: Pref? = null) {
    /** Everything the search looks through. */
    val text: String get() = listOfNotNull(name, help, more, also).joinToString(" ")
}

/**
 * The settings whose [Pref.name] or help has every word of [query], those with all of them in the name first; otherwise
 * in the order of the pages. A blank query finds nothing.
 */
fun searchPrefs(query: String, all: List<Pref> = Prefs.all): List<Pref> {
    val words = query.lowercase().split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return emptyList()
    return all.filter { p -> p.text.lowercase().let { t -> words.all { it in t } } }
        .sortedWith(compareBy({ p -> if (words.all { it in p.name.lowercase() }) 0 else 1 }, { it.page.ordinal }))
}

object Prefs {
    private val list = mutableListOf<Pref>()
    private fun pref(page: SettingsGroup, name: String, help: String = "", more: String? = null, also: String = "", under: Pref? = null) =
        Pref(page, name, help, more, also, under).also { list += it }

    // ---- Training ----
    val trainingMode = pref(SettingsGroup.TRAINING, "Training mode", also = "Show mistakes immediately, after the match, Try again, intuition")
    val feedback = pref(
        SettingsGroup.TRAINING, "Which mistakes", "Errors and blunders follow eXtreme Gammon's thresholds.",
        "Errors and blunders use eXtreme Gammon's thresholds: more than 0.020 and 0.080 equity (×1.5 in 1-point matches).",
        also = "Off, errors, blunders, custom minimum error",
    )
    val pauseOnMistake = pref(SettingsGroup.TRAINING, "Wait for me before the computer continues", under = trainingMode)
    val intuitionDepth = pref(
        SettingsGroup.TRAINING, "Analysis depth in this mode", "Your decisions are judged at this depth as you play.",
        "Your checker plays and cube decisions are judged at this depth as you play (and kept for the review: " +
            "Analyze again there goes deeper). The engine starts on each decision while you think about it.",
        under = trainingMode,
    )
    val quickCubeCheck = pref(
        SettingsGroup.TRAINING, "Quick cube check", "A quick check at a lower depth can stand in for a slow one in the endgame.",
        "Cube checks in the endgame are known to slow the game down. A quick check at a lower depth can stand in: " +
            "when it finds doubling a blunder, your roll is judged by it and the deeper check is skipped. To check such " +
            "a position more deeply, use Analyze again in the review.",
        under = feedback,
    )
    val bestMoveArrows = pref(
        SettingsGroup.TRAINING, "Show the best move's arrows with my move", "Off: pick the best move in the list to see it.",
        "Otherwise the board shows only your move; pick the best move in the list to see it.", under = feedback,
    )
    val analysisTiming = pref(
        SettingsGroup.TRAINING, "Analysis during play", "It can run in the background, or not at all, when no mistakes are shown during play.",
        "Applies while nothing is shown during play: after the match, or immediately with Which mistakes set to Off. " +
            "Otherwise your decisions are analyzed as you play, to show your mistakes. With \"Show mistakes after the match\", or " +
            "Which mistakes set to Off, the analysis can run in the background instead, or not at all.",
        also = "In the background, None",
    )
    val gameSummary = pref(
        SettingsGroup.TRAINING, "Show the summary after each game", "The end of a match always shows it.",
        "PR, rating, luck and errors for both players. The end of a match always shows it, and the Game menu has the last game's summary.",
        also = "After each game",
    )

    // ---- Analysis ----
    val engine = pref(
        SettingsGroup.ANALYSIS, "Engine", "PureTD analyzes your games, hints and positions.",
        "PureTD analyzes your games, hints and positions, and gives PR, errors and luck. The computer plays with " +
            "PureTD too, at the strength chosen in New match.",
    )
    private const val PLY_NOTE = "XG's ply numbering: 1-ply is the network alone, each further ply looks one roll deeper. Deeper is " +
        "stronger but slower; the speed test times each depth on this computer and recommends one."
    val checkerDepth = pref(SettingsGroup.ANALYSIS, "Checker play depth, unlimited games", "Deeper is stronger but slower.", PLY_NOTE, also = "ply analysis level")
    val cubeDepth = pref(SettingsGroup.ANALYSIS, "Cube decision depth, unlimited games", "Deeper is stronger but slower.", PLY_NOTE, also = "ply analysis level")
    val matchChecker = pref(SettingsGroup.ANALYSIS, "Checker play depth, match play", also = "ply analysis level T-Roller $GAME_SEARCH_NOTE")
    val matchCube = pref(SettingsGroup.ANALYSIS, "Cube decision depth, match play", also = "ply analysis level T-Roller")
    val gamesOnErrorsOnly = pref(
        SettingsGroup.ANALYSIS, "Played-out games only for close decisions", "Off: every decision is played out, which takes far longer.",
        "When whole games are analyzed (during play, in the background, Analyze again), games are played out only " +
            "for the checker plays where the plies before them leave the second play within this equity of the best. " +
            "The other decisions stay at 3-ply, and their analysis says so. Off: for every decision, which takes " +
            "far longer. An analysis of one position always plays them out.",
        also = "T-Roller, equity gap",
    )
    val chancesBars = pref(SettingsGroup.ANALYSIS, "Bar of the chances with every play", "Off: a play shows both players' chances when you click it.", also = "win gammon backgammon list moves")
    val playsOpen = pref(SettingsGroup.ANALYSIS, "Every play open, with both players' chances", "Off: only the play you click. Also in the View menu.", also = "expand expanded all moves hint win gammon backgammon list")
    val showCubeSpread = pref(
        SettingsGroup.ANALYSIS, "± beside cube decisions from played-out games", "Click the ± for the standard error of the games.",
        "Click the ± for the standard error of the games: a decision closer than that is a toss-up.",
    )
    val raceDepth = pref(
        SettingsGroup.ANALYSIS, "Deepest search once contact is broken", "Applies to the computer's play and the analysis during a game.",
        "In a pure race checker plays are never played out. 3-ply ranks them almost always as 4-ply does, several " +
            "times faster, so the analysis keeps up with quick plays at the end of a game. " +
            "Games only: the computer's play and the analysis during a game (not the quiz, Set up position or Analyze " +
            "again). Below 3-ply, cube decisions too.",
        also = "Races",
    )
    private const val LIMIT_HELP = "Past this time a search offers to stop; it never stops by itself."
    private const val LIMIT_NOTE = "A search you wait for shows what it is doing. Past this time it offers to stop and show what it has so far " +
        "(marked incomplete); it never stops by itself. Play covers the computer's decisions, Intuition training and autofinish."
    val analysisLimit = pref(SettingsGroup.ANALYSIS, "An analysis offers to stop after", LIMIT_HELP, LIMIT_NOTE, also = "Long searches, seconds")
    val playLimit = pref(SettingsGroup.ANALYSIS, "During play, a search offers to stop after", LIMIT_HELP, LIMIT_NOTE, also = "Long searches, seconds")
    val speedTest = pref(SettingsGroup.ANALYSIS, "Speed test and recommendation")
    val cpuAnalysis = pref(
        SettingsGroup.ANALYSIS, "Analyze the computer's decisions too", "Off: the computer moves sooner but has no PR.",
        "Used for the computer's PR and its moves in review, at the same depths as your own decisions. On by default. " +
            "Off makes the computer move sooner and the computer stay cooler; it then has no PR. Analyze again in the review can still " +
            "analyze its moves later.",
    )

    // ---- Advanced engine settings ----
    val engineIntro = pref(
        SettingsGroup.ENGINE, "Processor cores", "These settings share the computer's cores between the game and the background analysis.",
        "What this does: when nothing about your decisions is shown during play, they are analyzed in the background. " +
            "That analysis runs on a second copy of PureTD on threads of its own, " +
            "so the computer's moves, your rolls and hints never wait for it. These settings decide how many of the " +
            "computer's cores each side may use, and how much the analysis gives way to the game.\n\n" +
            "Why it is here: computers differ. The defaults suit most of them; if the game feels slow while the analysis " +
            "runs, or the computer gets warm, give the analysis fewer threads or a lower priority.",
    )
    val slowModes = pref(
        SettingsGroup.ENGINE, "Slow analysis modes", "Off: 2-ply and deeper always run Fast.",
        "Off (the default): 2-ply and deeper always run Fast, which searches deeper only the plays and cube decisions that " +
            "are close. On: the depth pickers also offer Standard and Pruned, and the choices saved before are used again.",
    )
    val puretdNet = pref(
        SettingsGroup.ENGINE, "PureTD network", "Applies to play, hints and every analysis.",
        "Applies to play, hints and every analysis, and is recorded with each analysis.", also = "Wide 5L, Compact 4L",
    )
    val cubefulCheckers = pref(
        SettingsGroup.ENGINE, "Cubeful checker play (unlimited games)", "The cube is part of the choice, about 25% slower.",
        "On: checker plays in unlimited games are scored by the opponent's cube-aware search with the cubeful network, so the cube " +
            "is part of the choice (about 25% slower). Off: the cubeless network with a Janowski cube adjustment. Matches always use the latter.",
    )
    val gameThreads = pref(
        SettingsGroup.ENGINE, "Threads during a game", "For the computer's moves, hints and analyses while a game is in play.",
        "While a game is in play: the computer's moves, hints and every analysis. Outside a game (Set up position, quizzes, " +
            "deep dive, reviews) they use all cores. Default: all cores.",
    )
    val backgroundThreads = pref(
        SettingsGroup.ENGINE, "Background analysis threads", "More threads finish the queue sooner.",
        "More threads finish the queue sooner. Together the two may ask for more threads than there are cores; the game still " +
            "comes first with Low priority.",
    )
    val analyzeDuringPlay = pref(
        SettingsGroup.ENGINE, "Analyze during play", "Off: the analysis waits for the end of each game.",
        "Off: the analysis waits for the end of each game and runs while the summary is open.",
    )
    val backgroundPriority = pref(
        SettingsGroup.ENGINE, "Background analysis priority", "Low gives the game's searches the cores first.",
        "Low (the default): the system gives the game's searches the cores first. Normal: the analysis finishes " +
            "sooner but competes with the game. Either way the computer itself stays responsive.",
        also = "Low, Normal",
    )
    val smallNet = pref(
        SettingsGroup.ENGINE, "Faster 2-, 3- and 4-ply searches with a small network", "Approximate: a different choice in about 1 of 50 checker plays.",
        "Inside the search, a small network picks the 8 most promising plays of each roll and the full network chooses among those. " +
            "Faster checker plays and cube decisions, with a different choice in about 1 of 50 checker plays and no measurable loss on " +
            "average. T-Roller's games use it too, on the processor (the GPU is not used while this is on). Analyses made this way say " +
            "\"prefilter\" in their engine description. Off by default.",
        also = "Fast search (approximate)",
    )
    val fastTRoller = pref(
        SettingsGroup.ENGINE, "Faster cube decisions with T-Roller", "Approximate: a different answer in about 1 of 30 close decisions.",
        "T-Roller's cube games stop as soon as the decision is clear (No double and Double/take, or take and pass, several standard errors apart), " +
            "and each turn's luck is valued with the compact network. Same on the processor and the GPU. Tested on cube decisions only: about 20 to 40% " +
            "faster, with a different answer in about 1 of 30 close decisions (loss under 0.1 mEq on average). Analyses made this way say so in their " +
            "engine description.",
        also = "Fast T-Roller (approximate)",
    )
    val gpuCheck = pref(
        SettingsGroup.ENGINE, "GPU games (experimental)", "Run the GPU check first; it takes up to a minute.",
        "T-Roller's played-out games can run the network on the graphics processor (GPU, through Vulkan), with the same values as on the " +
            "processor, faster on some computers. The GPU check (up to a minute) tries " +
            "every setting against the processor's results and keeps the fastest exact one; it is never run by itself. Run it " +
            "again after an app update, a change of PureTD's network or of the graphics driver.",
        also = "graphics Vulkan",
    )
    val gpuGames = pref(
        SettingsGroup.ENGINE, "Use the GPU for T-Roller games", "Off, or without a passing check: the processor plays the games.",
        "Off, or without a passing check: the processor plays the games (same values, slower where the GPU helps).", under = gpuCheck,
    )
    val gpuLoad = pref(
        SettingsGroup.ENGINE, "GPU load limit", "Below 100%, the screen does not stutter but the games take longer.",
        "Below 100%, the GPU pauses after each step of the games, so the screen does not stutter while it works. The games take longer in proportion.",
        under = gpuGames,
    )
    val gpuBackground = pref(
        SettingsGroup.ENGINE, "During a game, give the GPU to the background analysis", "For playing with a fast 3- or 4-ply level, which needs no GPU.",
        "For playing with a 3- or 4-ply fast level, which needs no GPU: the background analysis (with T-Roller) plays its games " +
            "on the GPU while the game's own searches use the processor. When you leave the game, the GPU goes back to the " +
            "analysis you open, once the position the background analysis is on is done.",
        under = gpuGames,
    )

    // ---- Play ----
    val autoRoll = pref(
        SettingsGroup.PLAY, "Roll automatically when I can't double", "\"Keep rolling\" beside the board also rolls when you could double.",
        "In a game, the \"Keep rolling\" button beside the board also rolls when you could double, until you turn it off, the cube changes hands or the game ends.",
    )
    val autoConfirm = pref(SettingsGroup.PLAY, "Submit my move as soon as it is complete")
    val confirmDelay = pref(SettingsGroup.PLAY, "Wait before submitting", under = autoConfirm)
    val confirmClickAnywhere = pref(SettingsGroup.PLAY, "Click anywhere on the board to submit a finished move")
    val autoForced = pref(SettingsGroup.PLAY, "Play forced moves automatically")
    val autoBearOff = pref(
        SettingsGroup.PLAY, "Bear off automatically when contact is broken", "These moves are not counted in your PR.",
        "Plays the analysis engine's best bear-off for you; these moves are not counted in your PR. Cube decisions stay yours.",
    )
    private const val CONFIRM_NOTE = "A bar across the board asks (\"Double to 2?\", \"Pass and lose 1 point?\") with Cancel and Double or Pass."
    val confirmDouble = pref(SettingsGroup.PLAY, "Confirm before I double", "A bar across the board asks first.", CONFIRM_NOTE)
    val confirmPass = pref(SettingsGroup.PLAY, "Confirm before I pass", "A bar across the board asks first.", CONFIRM_NOTE)
    val manualDice = pref(
        SettingsGroup.PLAY, "Manual dice", "You enter every roll, for example to play out a game from a real board.",
        "You enter every roll, yours, the computer's and the opening roll, for example to play out a game from a real board.",
    )
    val manualDiceStats = pref(
        SettingsGroup.PLAY, "Count matches with manual dice in statistics", "Off: a match is left out once a roll is entered.",
        "Off: a match is left out of the statistics and rating once a roll is entered.", under = manualDice,
    )
    private const val AUTOFINISH_NOTE = "Autofinish (in the game) lets the engine play your side to the end of the game, without noise; " +
        "click the window to stop. Its moves are not counted in your statistics. 1-ply is the quickest and plays " +
        "endgames and bear-offs almost perfectly."
    val autoFinishDepth = pref(SettingsGroup.PLAY, "Autofinish: strength", "The engine plays your side; these moves are not counted.", AUTOFINISH_NOTE)
    val autoFinishSpeed = pref(SettingsGroup.PLAY, "Autofinish: pause after each move", "Click the window to stop autofinish.", AUTOFINISH_NOTE)

    // ---- Display ----
    val pastPositions = pref(
        SettingsGroup.DISPLAY, "Arrows to past positions", "Arrows show your earlier turns, to mark one.",
        "In a game, back and forward arrows beside the chips show the positions of your earlier turns, to mark one with the blot. Off: no arrows.",
    )
    val showPlayedBest = pref(
        SettingsGroup.DISPLAY, "Show Played/Best buttons", "Quiz results always keep them.",
        "Show the Played and Best buttons in games, reviews, New errors and My positions. Quiz results always keep them.",
    )
    val scoreAway = pref(
        SettingsGroup.DISPLAY, "Match score as away", "A match position reads \"2-away, 3-away\".",
        "By the board, in My positions, the quiz and exports, a match position reads \"2-away, 3-away\" instead of the score and the length of the match.",
    )
    val namesScale = pref(
        SettingsGroup.DISPLAY, "Player names size (DPI)", "The names and scores above and below the board.",
        "The names and scores above and below the board. 100% is the size of the rest of the app's text.",
    )
    val showPips = pref(SettingsGroup.DISPLAY, "Show pip counts")
    val shareDark = pref(
        SettingsGroup.DISPLAY, "Shared pictures", "The background of the pictures you share.",
        "The background of the pictures you share: Light (white, dark text) or Dark (dark grey, light text). The board keeps its colours.",
        also = "Light, Dark",
    )
    val meter = pref(
        SettingsGroup.DISPLAY, "Winning chances meter (a hint!)", "Your chances on the left, the computer's on the right.",
        "Your chances on the left, the computer's on the right; the darker parts are gammons and backgammons. With Bar, click it to see the numbers.",
    )
    val cpuArrows = pref(SettingsGroup.DISPLAY, "Arrows for the computer's move")
    val animation = pref(SettingsGroup.DISPLAY, "Computer move animation", also = "speed")
    val crawfordSign = pref(
        SettingsGroup.DISPLAY, "Crawford and DMP sign", "A sign stands on the bar instead of the cube when nobody can double.",
        "In the Crawford game and at double match point nobody can double, so a CRAWFORD or DMP sign stands on the bar instead of the cube. Off: the bar is left empty.",
    )
    val appTheme = pref(SettingsGroup.DISPLAY, "Colours", "Light or dark, or as the system is set.", "Light or dark, or as the system is set. Also in the View menu.", also = "theme dark mode")
    val controlSize = pref(
        SettingsGroup.DISPLAY, "Size of buttons and lists", "Compact for the mouse, Comfortable for a touch screen.",
        "Compact: sized for the mouse, with checkboxes. Comfortable: larger, for a touch screen.",
    )
    val toolbarIcons = pref(SettingsGroup.DISPLAY, "Toolbar icons", also = "Small, Medium, Large")
    val toolbarNames = pref(SettingsGroup.DISPLAY, "Names beside the toolbar's icons, where there is room")
    private const val LUCK_NOTE = "The marks in a review's list of moves; two for a very lucky or unlucky roll. From my side: a good roll of the opponent's gets " +
        "the unlucky mark, because it is bad for you. Only the marks change, never the numbers."
    val goodLuck = pref(SettingsGroup.DISPLAY, "Lucky rolls", "The mark in a review's list of moves.", LUCK_NOTE)
    val badLuck = pref(SettingsGroup.DISPLAY, "Unlucky rolls", "The mark in a review's list of moves.", LUCK_NOTE)
    val luckFromMySide = pref(SettingsGroup.DISPLAY, "Show the opponent's luck from my side", "Only the marks change, never the numbers.", LUCK_NOTE)
    val severityPalette = pref(
        SettingsGroup.DISPLAY, "Colours of mistakes", "In the lists, on the board's arrows and in shared pictures.",
        "The colours of inaccuracies, errors and blunders: in the lists, on the board's arrows and signs, and in shared pictures. A colour that can't be read as text is made lighter or darker there.",
        also = "inaccuracy error blunder, PlyGround, XG, eXtreme Gammon, GNU, Custom, palette",
    )
    val severityRows = pref(SettingsGroup.DISPLAY, "Colour the whole row of a mistake", "In a review's list of moves.", also = "highlight error blunder")
    val errorUnit = pref(
        SettingsGroup.DISPLAY, "Errors in", "In equity (Eq) or thousandths of it (mEq), everywhere in the app.",
        "How much equity a play or cube action loses, everywhere in the app: in equity (Eq) or in thousandths of it (mEq, as some programs show).",
    )
    val shareChances = pref(
        SettingsGroup.DISPLAY, "Chances in shared pictures", "Win, gammon and backgammon chances under each row.",
        "A shared board with its top plays or cube actions prints win, gammon and backgammon chances for both sides under each row. Off: equities only.",
    )
    val boardTheme = pref(SettingsGroup.DISPLAY, "Board", also = "theme colours designer")
    val checkerSide = pref(SettingsGroup.DISPLAY, "My checkers", also = "checker colour")
    val checkerStyle = pref(SettingsGroup.DISPLAY, "Checker style")
    val mirrorBoard = pref(SettingsGroup.DISPLAY, "Bear off direction", also = "Left, Right, mirror")
    val railRight = pref(
        SettingsGroup.DISPLAY, "Side panel", "Best on your bear-off side, where Roll and Double appear.",
        "The column with the players and the game's chips. Put it on your bear-off side, where Roll and Double appear, to keep them all within easy reach.",
    )
    val moveButtons = pref(
        SettingsGroup.DISPLAY, "Roll, Double, Undo and Done", "And a quiz's cube answers. The keys and clicking the dice or the cube work either way.",
        "And a quiz's answers to a cube question. The keys (Space, D, Backspace) and clicking the dice or the cube work either way.", also = "buttons on the board, take, pass, quiz",
    )
    val chipsInToolbar = pref(SettingsGroup.DISPLAY, "Hint, Resign, Mark, Max Bearoff and Keep rolling in the toolbar, not in the side panel")

    // ---- Quiz ----
    val quizCorrect = pref(
        SettingsGroup.QUIZ, "A right answer is",
        also = "The level for a right answer follows the training plan (Preferences → My positions → New errors). Choose Custom there to set it here.",
    )
    private const val NEUTRAL_NOTE = "A neutral answer counts neither as right nor as missed, so the position's balance stays as it is. " +
        "With the neutral level at or below the level for a right answer, no answer is neutral.\n\nYour own saved answer, when you set one, decides instead."
    val quizNeutral = pref(SettingsGroup.QUIZ, "A neutral answer is", "It counts neither as right nor as missed.", NEUTRAL_NOTE)
    val quizMyCube = pref(
        SettingsGroup.QUIZ, "My cube decisions", "With fewer answers the opponent's answer to the double isn't asked.",
        "Full decision: no double, too good, double/take or double/pass. With fewer answers the opponent's answer to the double isn't asked.",
    )
    val quizTheirCube = pref(SettingsGroup.QUIZ, "When I'm doubled", also = "take, pass, beaver")
    val quizLabels = pref(SettingsGroup.QUIZ, "Show the position's labels after answering")
    val quizRepeat = pref(
        SettingsGroup.QUIZ, "Repeat missed positions until all are right", "Each position counts its right, neutral and missed answers.",
        "Each position counts its right, neutral and missed answers; its balance is right minus missed. The Filter menus can pick positions by them, " +
            "and by the trend of the last answer against the one before (Improved, Same, Worse).",
    )
    val quizAutoDelete = pref(SettingsGroup.QUIZ, "Move to Learned", also = "delete learned positions")
    val quizDeleteAt = pref(SettingsGroup.QUIZ, "When the balance reaches", under = quizAutoDelete)
    val quizLearned = pref(SettingsGroup.QUIZ, "Learned", also = "bin of learned positions")
    val learnedKeep = pref(SettingsGroup.QUIZ, "Learned keeps", "Older ones are deleted.", under = quizLearned)
    val quizReanalyze = pref(
        SettingsGroup.QUIZ, "Analyze again what is below the standard", "The new analysis replaces the saved one and judges the answer.",
        "When a position comes up, its analysis is made again if it is shallower than the quiz standard below " +
            "(or was stopped early). An analysis by another engine (one read from an XG or GNU file, or one made by an " +
            "engine the app no longer has) is left alone. The new analysis replaces the saved one and the answer is " +
            "judged by it.",
        also = "Analysis in the quiz",
    )
    val quizOwnDepths = pref(
        SettingsGroup.QUIZ, "Own quiz standard", "Off: the depths of Preferences → Analysis.",
        "Off: the quiz standard is the depths of Settings → Analysis. On: the depths below, for the quiz only (a position " +
            "without analysis is analyzed at them too); games, Set up position and My positions keep Settings → Analysis.",
    )
    val quizKeepForeign = pref(
        SettingsGroup.QUIZ, "Keep analyses from other programs", "Off: an XG or GNU analysis counts as below the standard.",
        "On: an analysis read from an XG or GNU file is never replaced. Off: it counts as below the standard.",
    )
    val quizLookAhead = pref(
        SettingsGroup.QUIZ, "Analyze ahead", "The next cards are analyzed while you answer.",
        "While you answer, the next cards that need it (no analysis, or one below the standard) are analyzed, so their answers " +
            "rarely wait. Outside a game this uses all cores and the GPU; during a game, the background analysis's threads. " +
            "More cards ahead means more searches you may never reach. Default: 2.",
    )
    val quizAnswerFirst = pref(
        SettingsGroup.QUIZ, "My answer goes first", "Off: your answer waits for the card being analyzed ahead.",
        "On: when judging your answer needs a search (a play the analysis did not include), the card being analyzed ahead " +
            "stops at once and is analyzed again afterwards. Off: your answer waits for that card to finish.",
        under = quizLookAhead,
    )
    val quickQuiz = pref(
        SettingsGroup.QUIZ, "Quick quiz", "The ⚡ button in the toolbar starts it.",
        "The ⚡ button in the toolbar starts the quick quiz: all positions, 10, random, or what you saved with \"Save as quick quiz\" in the quiz menu. " +
            "While Align Quick Quiz (Settings → FSRS Quiz) is on, it asks the Due order instead and your saved quick quiz waits.",
    )

    // ---- FSRS Quiz ----
    val srsEnabled = pref(
        SettingsGroup.FSRS_QUIZ, "Spaced repetition", "The Due order asks what is about to slip from your memory.",
        "The quiz order Due asks the positions that are about to slip from your memory, then new ones, with the FSRS scheduler. " +
            "Each answer you give to a position in My positions moves its next review: a missed one comes back soon, " +
            "an easy one after longer and longer. Learned positions are never asked.",
        also = "FSRS",
    )
    private const val RETENTION_NOTE = "How sure you want to be of a position when it returns. Higher: it comes back sooner and you review more " +
        "(Intensive, 93%, is for a tournament); lower: later and fewer (Light, 82%). Balanced is 88%."
    val srsPreset = pref(SettingsGroup.FSRS_QUIZ, "Preset", "How often positions come back.", RETENTION_NOTE, also = "Light, Balanced, Intensive")
    val srsRetention = pref(SettingsGroup.FSRS_QUIZ, "Remembered when it comes back", "Higher: positions come back sooner.", RETENTION_NOTE, also = "retention")
    val srsNewPerDay = pref(
        SettingsGroup.FSRS_QUIZ, "New positions per day", "The most positions never answered that the Due quiz serves in a day.",
        "How many positions you have never answered the Due quiz serves in a day, so that five matches in a weekend do not pile up.",
    )
    val srsAlignQuick = pref(
        SettingsGroup.FSRS_QUIZ, "Align Quick Quiz", "The ⚡ quick quiz asks the Due order.",
        "The ⚡ quick quiz asks the Due order: all positions, the number set below at most, missed ones come back in the round, no clock. " +
            "Saving another quick quiz in the quiz menu turns this off.",
    )
    val srsQuickLimit = pref(
        SettingsGroup.FSRS_QUIZ, "Positions per quick quiz", "Right-click the ⚡ button to pick a number for one quiz.",
        "All asks everything that is due, then today's new positions. Right-click the ⚡ button to pick a number for one quiz.", under = srsAlignQuick,
    )
    val srsQuickColours = pref(
        SettingsGroup.FSRS_QUIZ, "Show the number waiting", "A small red number on the Quick quiz button.",
        "A small red number on the Quick quiz button while positions are due or new ones are left today.",
    )
    val srsCountRepeats = pref(
        SettingsGroup.FSRS_QUIZ, "Count repeats in the score", "Off: only your first answer to each card counts.",
        "Off: only your first answer to each card counts in the quiz score and the statistics; the cards brought back are practice.",
    )
    private const val GRADE_NOTE = "Each answer is graded Again, Hard, Good or Easy, and the grade is kept with the answer: changing the rules below affects only the " +
        "answers you give from now on, and the schedule on your phone and desktop stays the same. A missed answer is always Again. " +
        "On the answer you can still say I guessed (Again), Felt hard or Easy."
    val grading = pref(SettingsGroup.FSRS_QUIZ, "Grading an answer", "Changes affect only the answers you give from now on.", GRADE_NOTE)
    private const val TIME_NOTE = "The two thumbs are the borders: a right answer before the first is Easy, after the second Hard, and in between Good. " +
        "The time counts only while the quiz is in front of you. Off: every right answer is Good. A timed quiz counts the time on its clock."
    val srsUseTime = pref(SettingsGroup.FSRS_QUIZ, "The time you take decides Easy and Hard", "Off: every right answer is Good.", TIME_NOTE)
    val srsTimeBar = pref(SettingsGroup.FSRS_QUIZ, "Easy, Good and Hard times", "The two thumbs are the borders.", TIME_NOTE, also = "Bar goes up to, seconds", under = srsUseTime)
    val srsNeutralGrade = pref(
        SettingsGroup.FSRS_QUIZ, "A neutral answer counts as", "Hard (the default) brings it back sooner than Good.",
        "A neutral answer is not right but within the level set in Settings → Quiz. Hard (the default) brings it back sooner than Good.",
    )
    val srsMasteredDays = pref(
        SettingsGroup.FSRS_QUIZ, "Mastered when it lasts", "With spaced repetition on, this decides Learned instead of the balance.",
        "A position is mastered when your memory of it is set to last this many days (its stability) and you have not forgotten it for 180 days. " +
            "With spaced repetition on, this replaces the balance rule of Settings → Quiz: Move to Learned (there) moves a mastered position to Learned; " +
            "with that off, the answer offers it. The right and missed counts are still kept.",
    )
    val srsLeechLapses = pref(
        SettingsGroup.FSRS_QUIZ, "Forgotten", "Marks a position you keep forgetting.",
        "A position you answered wrong again after you had learned it, this many times, is marked on its answer and in the statistics, " +
            "with shortcuts to add a note or to tweak it in Deep dive.",
        also = "Recurring trouble, leech",
    )
    val srsFlip = pref(
        SettingsGroup.FSRS_QUIZ, "Flip the board at random", "Half of the Due cards are shown mirrored.",
        "In the Due order each card is shown mirrored left to right half of the time, so you read the structure and not the screen layout. Moves and arrows follow the flip.",
    )

    // ---- My positions ----
    val positionsMax = pref(
        SettingsGroup.POSITIONS, "Limit", "Check the free disk space before you raise it.",
        "My positions takes no new positions past this number (Learned ones do not count); errors then wait in New errors. " +
            "Before you raise it, check the free disk space.",
        also = "positions limit",
    )
    val trainingPlan = pref(SettingsGroup.POSITIONS, "Training plan", also = "Plan, New errors")
    val errorsMode = pref(
        SettingsGroup.POSITIONS, "Method",
        also = "How errors get to My positions: Manual, Automatic, Adaptive, Top X per match, minimum error",
    )
    val errorMin = pref(SettingsGroup.POSITIONS, "Minimum error", also = "blunders, new errors", under = trainingPlan)
    val adaptiveRatio = pref(SettingsGroup.POSITIONS, "Share of the library's average", also = "Adaptive", under = errorsMode)
    val topX = pref(SettingsGroup.POSITIONS, "Errors per match", also = "Top X", under = errorsMode)
    val fileMarked = pref(SettingsGroup.POSITIONS, "Include marked positions", also = "New Marked")
    val errorsSort = pref(SettingsGroup.POSITIONS, "Sort into", "The Checker and Cube folders are made when needed.")
    val excludedKeep = pref(
        SettingsGroup.POSITIONS, "New errors keeps the newest", "The oldest go when there are more.",
        "The errors the method leaves out wait in New errors (next to Quiz in My positions), so you can still add one by hand. The oldest go when there are more.",
    )
    val averageBasis = pref(
        SettingsGroup.POSITIONS, "Average error is based on", "It feeds the Adaptive levels.",
        "The average error in My positions feeds the Adaptive levels (New errors and the quiz). Original error: what " +
            "was played in the game. Original error and last answer: the two averaged per position, so a position " +
            "you now answer well weighs less. Last answer only: the quiz answer. A position without a last answer " +
            "(or without a game play) counts the one it has.",
    )
    val autoLabels = pref(
        SettingsGroup.POSITIONS, "Automatic labels", "Every error and saved position gets labels from what it is.",
        "Every error and saved position gets labels from what it is, for the Filter menus of New errors, My positions " +
            "and the quiz. A position's labels can be changed on it. Turn off the ones you don't use: they leave the menus " +
            "and the positions' tags, and come back if you turn them on again. The themes are guesses by rule of thumb.",
    )
    val myLabels = pref(
        SettingsGroup.POSITIONS, "My labels", "Put them on a saved position with its Labels button.",
        "Your own labels: put them on a saved position with its Labels button. They are in the Filter menus of My positions and the quiz.",
    )
    val autofilters = pref(
        SettingsGroup.POSITIONS, "My autofilters", "A new error that matches goes straight into the autofilter's folder.",
        "An autofilter puts every new error that matches all its conditions straight into its own folder, and the " +
            "error skips New errors. Labels that can't both be true (Checker or Cube, Contact or Race, Unlimited or Match…) " +
            "count as either.",
    )

    // ---- Deep dive ----
    val deepDiveAutoBest = pref(
        SettingsGroup.DEEP_DIVE, "Follow the best plays automatically", "Off: they are listed under the legend as \"Best elsewhere\".",
        "After a run, the best plays of the versions that no colour slot follows go into the free slots (most often best " +
            "first) and are analyzed where needed. Off: they are listed under the legend as \"Best elsewhere\"; a click follows one.",
    )
    val deepDiveInitial = pref(
        SettingsGroup.DEEP_DIVE, "Initial pass", "A first pass at this level fills the chart early.",
        "Off: every version is analyzed at the analysis level, one after another. On: every version at this level first, so " +
            "the whole chart is there early, then each at the analysis level.",
    )
    val deepDiveClose = pref(
        SettingsGroup.DEEP_DIVE, "Close plays", "How near the best a play must be to count as close.",
        "The grid of two changes can show, in each square, how many plays are within this of the best. The bars and blocks " +
            "of the grid's Colour option use it too: a play at this distance is a thin sliver, the best play fills the square.",
    )
    val deepDiveGridFill = pref(SettingsGroup.DEEP_DIVE, "Grid fill (Colour)", also = "Solid, Fixed bars, Expandable bars, Blocks")
    val deepDivePalette = pref(SettingsGroup.DEEP_DIVE, "Colours", also = "Deep dive palette, Red-green, Blue-yellow, Custom, colour blindness")

    // ---- Learning tools ----
    val learningButton = pref(
        SettingsGroup.LEARNING, "Book button in the toolbar", "Off: the tools are under Study → Learning tools.",
        "The open book in the toolbar opens the learning tools. Off: they are under Study → Learning tools in the menu bar.",
    )
    val tempDepth = pref(SettingsGroup.LEARNING, "Temperature map depth")
    val tempJoker = pref(
        SettingsGroup.LEARNING, "Joker: an equity swing of more than", "This far below the average it is an anti-joker.",
        "A roll this far above the average is a joker, this far below it an anti-joker (eXtreme Gammon's default: 0.300).",
    )
    val tempSteps = pref(
        SettingsGroup.LEARNING, "Shades each way", "1 colours only jokers; 2 and 3 add more shades.",
        "1: only jokers are coloured. 2: also a pale shade for a little better or worse. 3: also a dark shade for the biggest swings. " +
            "Jokers are always the solid colour or darker.",
        also = "Temperature map colours",
    )
    val tempPale = pref(SettingsGroup.LEARNING, "Pale from", under = tempSteps)
    val tempDark = pref(SettingsGroup.LEARNING, "Dark from", under = tempSteps)
    val tempPalette = pref(SettingsGroup.LEARNING, "Colours", also = "Temperature map palette")
    val tempNumbers = pref(SettingsGroup.LEARNING, "Numbers on the Temperature map")
    val practiceAllRolls = pref(
        SettingsGroup.LEARNING, "Practice: what you mark", "\"Every roll\": each roll is good or bad by the average.",
        also = "Every roll, Jokers and anti-jokers",
    )
    val metTable = pref(SettingsGroup.LEARNING, "Match equity table", also = "MET")

    // ---- Data and help ----
    val playerName = pref(
        SettingsGroup.DATA, "Your name", "Shown on screen, in summaries, shared pictures and .mat files.",
        "Shown on screen, in summaries, shared pictures and .mat files for eXtreme Gammon and GNU Backgammon. In .mat files the computer is " +
            "named after its engine and PR, e.g. \"PureTD PR 4\" or \"PureTD PR <1\".",
    )
    val meFirstInFiles = pref(
        SettingsGroup.DATA, "Me first in .mat files", "Exporting, you are Player 1; importing starts on the first player.",
        "Exporting: you are Player 1 (the left column) and the computer Player 2. Importing: \"Which player are you?\" " +
            "starts on the first player. Off: the computer is first in exports and you start as the second player.",
    )
    val libraryMax = pref(
        SettingsGroup.DATA, "Most games kept (0 = no limit)", "When the library is full, the oldest game is deleted.",
        "When the library is full, the oldest game is deleted to make room for a new one. Deleting a match from the library " +
            "doesn't delete the positions you saved from it: they stay in My positions.",
        also = "Match Library limit",
    )
    val clearData = pref(
        SettingsGroup.DATA, "Clear data", also = "Delete matches, game records, statistics, New errors, positions; reset rating",
    )
    val obsolete = pref(SettingsGroup.DATA, "Mark all analyses obsolete", also = "analyze again")
    val errorReport = pref(
        SettingsGroup.DATA, "Send error report", "Nothing is sent until you send the email.",
        "Opens your email app with a message to ${com.boldblot.backgammonplyground.AppLog.SUPPORT_EMAIL}, with your settings and the app's log attached " +
            "(recent game events, engine problems and crashes, kept only on this computer). Nothing is sent until you send the email.",
        also = "Problems, log",
    )
    val analysisIndicator = pref(
        SettingsGroup.DATA, "Analysis indicator", "A spinning wheel for each engine call running or waiting.",
        "A small spinning wheel in the top left corner for each call into the engine that is running or waiting: the " +
            "computer's decisions (one colour), analyses you wait for, and background work. The number inside is how " +
            "many decisions wait in the analysis queue.",
        also = "Debug",
    )

    val all: List<Pref> get() = list
}

/**
 * [s] with the settings of [page] as a new installation has them. Every other page's settings stay, and so do the player's
 * name, data (labels, boards, answers), the limits on how much is kept (lowering one deletes), check results and sync.
 */
fun restoreDefaults(page: SettingsGroup, s: Settings): Settings {
    val d = NEW_INSTALL
    return when (page) {
        SettingsGroup.TRAINING -> s.copy(
            trainingMode = d.trainingMode, feedback = d.feedback, feedbackCustomError = d.feedbackCustomError, pauseOnMistake = d.pauseOnMistake,
            intuitionDepth = d.intuitionDepth, quickCubeCheck = d.quickCubeCheck, bestMoveArrows = d.bestMoveArrows, analysisTiming = d.analysisTiming,
            gameSummary = d.gameSummary,
        )
        SettingsGroup.ANALYSIS -> s.copy(
            analysisEngine = d.analysisEngine, checkerPlies = d.checkerPlies, moveFilter = d.moveFilter, cubePlies = d.cubePlies, cubeFast = d.cubeFast,
            matchChecker = d.matchChecker, matchCube = d.matchCube, gamesOnErrorsOnly = d.gamesOnErrorsOnly, gamesGap = d.gamesGap,
            showCubeSpread = d.showCubeSpread, chancesBars = d.chancesBars, playsOpen = d.playsOpen, raceDepth = d.raceDepth, analysisLimit = d.analysisLimit, playLimit = d.playLimit, cpuAnalysis = d.cpuAnalysis,
        )
        SettingsGroup.ENGINE -> s.copy(
            slowModes = d.slowModes, puretdNet = d.puretdNet, cubefulCheckers = d.cubefulCheckers, gameThreads = d.gameThreads,
            backgroundThreads = d.backgroundThreads, analyzeDuringPlay = d.analyzeDuringPlay, backgroundPriority = d.backgroundPriority,
            smallNet = d.smallNet, fastTRoller = d.fastTRoller, gpuGames = d.gpuGames, gpuLoad = d.gpuLoad, gpuBackground = d.gpuBackground,
        )
        SettingsGroup.PLAY -> s.copy(
            autoRoll = d.autoRoll, autoConfirm = d.autoConfirm, confirmDelayMs = d.confirmDelayMs, confirmClickAnywhere = d.confirmClickAnywhere,
            autoForced = d.autoForced, autoBearOff = d.autoBearOff, confirmDouble = d.confirmDouble, confirmPass = d.confirmPass,
            manualDice = d.manualDice, manualDiceStats = d.manualDiceStats, autoFinishDepth = d.autoFinishDepth, autoFinishSpeed = d.autoFinishSpeed,
        )
        SettingsGroup.DISPLAY -> s.copy(
            pastPositions = d.pastPositions, showPlayedBest = d.showPlayedBest, scoreAway = d.scoreAway, namesScale = d.namesScale, showPips = d.showPips,
            shareDark = d.shareDark, meter = d.meter, cpuArrows = d.cpuArrows, animation = d.animation, crawfordSign = d.crawfordSign,
            appTheme = d.appTheme, controlSize = d.controlSize, goodLuck = d.goodLuck, badLuck = d.badLuck, luckFromMySide = d.luckFromMySide,
            severityPalette = d.severityPalette, severityRows = d.severityRows, errorUnit = d.errorUnit, shareChances = d.shareChances, boardTheme = d.boardTheme, customSlot = d.customSlot, checkerSide = d.checkerSide,
            checkerStyle = d.checkerStyle, mirrorBoard = d.mirrorBoard, railRight = d.railRight, moveButtons = d.moveButtons, chipsInToolbar = d.chipsInToolbar,
        )
        SettingsGroup.QUIZ -> s.copy(
            quizNeutral = d.quizNeutral, quizNeutralFixedError = d.quizNeutralFixedError, quizNeutralAdaptiveRatio = d.quizNeutralAdaptiveRatio,
            quizMyCube = d.quizMyCube, quizTheirCube = d.quizTheirCube, quizLabels = d.quizLabels, quizRepeat = d.quizRepeat,
            quizAutoDelete = d.quizAutoDelete, quizDeleteAt = d.quizDeleteAt, quizLearned = d.quizLearned, quizReanalyze = d.quizReanalyze,
            quizOwnDepths = d.quizOwnDepths, quizChecker = d.quizChecker, quizCube = d.quizCube, quizMatchChecker = d.quizMatchChecker,
            quizMatchCube = d.quizMatchCube, quizKeepForeign = d.quizKeepForeign, quizLookAhead = d.quizLookAhead, quizAnswerFirst = d.quizAnswerFirst,
        ).let {
            // Under a training plan the right level is the plan's, set on My positions.
            if (s.trainingPlan != TrainingPlan.CUSTOM) it
            else it.copy(quizCorrect = d.quizCorrect, quizFixedError = d.quizFixedError, quizAdaptiveRatio = d.quizAdaptiveRatio)
        }
        SettingsGroup.FSRS_QUIZ -> s.copy(
            srsEnabled = d.srsEnabled, srsRetentionPct = d.srsRetentionPct, srsNewPerDay = d.srsNewPerDay,
            // On in a new installation (decided when the setting is first read), though the class's own default is off.
            srsAlignQuick = true,
            srsQuickLimit = d.srsQuickLimit, srsQuickColours = d.srsQuickColours, srsQuickCount = d.srsQuickCount, srsCountRepeats = d.srsCountRepeats,
            srsUseTime = d.srsUseTime, srsEasyUnderSec = d.srsEasyUnderSec, srsHardOverSec = d.srsHardOverSec, srsTimeScaleSec = d.srsTimeScaleSec,
            srsNeutralGrade = d.srsNeutralGrade, srsMasteredDays = d.srsMasteredDays, srsLeechLapses = d.srsLeechLapses, srsFlip = d.srsFlip,
        )
        SettingsGroup.POSITIONS -> s.copy(
            positionsMax = d.positionsMax, trainingPlan = d.trainingPlan, errorsMode = d.errorsMode, errorMin = d.errorMin,
            adaptiveRatio = d.adaptiveRatio, topX = d.topX, errorsSort = d.errorsSort, fileMarked = d.fileMarked, averageBasis = d.averageBasis,
            labelsOff = d.labelsOff,
        )
        SettingsGroup.DEEP_DIVE -> s.copy(
            deepDiveAutoBest = d.deepDiveAutoBest, deepDiveInitial = d.deepDiveInitial, deepDiveClose = d.deepDiveClose,
            deepDiveGridFill = d.deepDiveGridFill, deepDivePalette = d.deepDivePalette,
        )
        SettingsGroup.LEARNING -> s.copy(
            learningButton = d.learningButton, tempDepth = d.tempDepth, tempJoker = d.tempJoker, tempSteps = d.tempSteps, tempPale = d.tempPale,
            tempDark = d.tempDark, tempPalette = d.tempPalette, tempNumbers = d.tempNumbers, practiceAllRolls = d.practiceAllRolls,
        )
        SettingsGroup.DATA -> s.copy(meFirstInFiles = d.meFirstInFiles, analysisIndicator = d.analysisIndicator)
    }
}
