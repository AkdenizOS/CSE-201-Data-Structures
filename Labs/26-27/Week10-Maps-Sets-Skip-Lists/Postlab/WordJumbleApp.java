import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * CSE201 Post-Lab 10 - the Word Jumble game. Provided and complete.
 * Do not modify or submit this file.
 *
 * Compile it together with your deliverable: javac *.java, then java WordJumbleApp.
 * Run it from the folder that contains words.txt.
 *
 * The dictionary is a ChainHashMap<String, List<String>> from a word's
 * signature (its letters, sorted) to the words with that signature. Only the
 * calls in TODO.md's "How the Game Uses Your Map" table are made. Every call
 * into ChainHashMap is wrapped: an exception from your code appears in the
 * status bar instead of crashing the window, and a call that never returns
 * (a chain that loops back on itself) is abandoned after a few seconds.
 */
public class WordJumbleApp extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String WORDS_FILE = "words.txt";
    private static final int LETTERS = 7;
    private static final int SHORTEST = 3;
    private static final long TIME_LIMIT_MS = 3000;
    private static final int CHAINS_SHOWN = 10;      // the longest chains listed in the inspector
    private static final int KEYS_SHOWN = 12;        // keys listed per chain

    private static final Color TILE = new Color(250, 232, 190);
    private static final Color TILE_EDGE = new Color(190, 150, 80);
    private static final Color GOOD = new Color(20, 120, 40);
    private static final Color WARNING = new Color(170, 30, 30);
    private static final Color BAR = new Color(70, 120, 200);

    /** Longer words first, then alphabetical: the order of every word list on screen. */
    private static final Comparator<String> BY_LENGTH =
            Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder());

    // ---------- the game tab ----------
    private final JLabel roundLabel = new JLabel(" ");
    private final JLabel scoreLabel = new JLabel("Score 0");
    private final JPanel tiles = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    private final JTextField input = new JTextField(14);
    private final JButton enterButton = new JButton("Enter");
    private final JButton shuffleButton = new JButton("Shuffle");
    private final JButton giveUpButton = new JButton("Give up");
    private final JButton newRoundButton = new JButton("New round");
    private final JButton seedButton = new JButton("Replay a seed...");
    private final JLabel feedback = new JLabel(" ");
    private final JTextArea foundArea = new JTextArea(12, 60);

    // ---------- the Hash Inspector tab ----------
    private final JComboBox<String> keyType = new JComboBox<>(new String[] {"String", "WeakKey"});
    private final JTextArea statsArea = new JTextArea(12, 44);
    private final Histogram histogram = new Histogram();
    private final JTextArea chainsArea = new JTextArea(10, 80);

    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel status = new JLabel(" ");

    // ---------- state ----------
    private final List<String> words = new ArrayList<>();   // words.txt, in file order
    private final List<String> sevens = new ArrayList<>();  // its seven-letter words: one is picked per round
    private int signatures;                                 // distinct signatures in words.txt, counted by the app

    private ChainHashMap<String, List<String>> map;         // the game's map; null if it could not be built
    private ChainHashMap<WeakKey, List<String>> weakMap;    // built the first time WeakKey is chosen
    private boolean weakTried;

    private final Random seeds = new Random();              // picks the seed of each new round
    private int round;
    private int seed;
    private int score;
    private Random shuffler;                                // seeded with the round's seed
    private char[] letters = new char[0];
    private final Set<String> answers = new TreeSet<>(BY_LENGTH);
    private final Set<String> found = new TreeSet<>(BY_LENGTH);
    private boolean gaveUp;

    private ExecutorService worker = newWorker();
    private volatile String lastCall = "";                  // the call into ChainHashMap being made, for messages

    public WordJumbleApp() {
        super("Word Jumble - CSE201 Post-Lab 10");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("WORD JUMBLE");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        roundLabel.setFont(roundLabel.getFont().deriveFont(Font.PLAIN, 14f));
        scoreLabel.setFont(scoreLabel.getFont().deriveFont(Font.BOLD, 14f));
        JPanel header = new JPanel(new GridLayout(1, 3));
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        header.add(title);
        roundLabel.setHorizontalAlignment(SwingConstants.CENTER);
        scoreLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        header.add(roundLabel);
        header.add(scoreLabel);

        tabs.addTab("Game", gameTab());
        tabs.addTab("Hash Inspector", inspectorTab());
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1) {
                refreshInspector();
            }
        });

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        setSize(960, 640);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);

        loadWords();
        newRound(seeds.nextInt(10000));
    }

    private JPanel gameTab() {
        tiles.setPreferredSize(new Dimension(700, 90));

        input.setFont(input.getFont().deriveFont(Font.PLAIN, 16f));
        input.addActionListener(e -> submit());
        enterButton.addActionListener(e -> submit());
        shuffleButton.addActionListener(e -> shuffle());
        giveUpButton.addActionListener(e -> giveUp());
        newRoundButton.addActionListener(e -> newRound(seeds.nextInt(10000)));
        seedButton.addActionListener(e -> replaySeed());

        JPanel play = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        play.add(new JLabel("Your word:"));
        play.add(input);
        play.add(enterButton);
        play.add(shuffleButton);
        play.add(giveUpButton);

        JPanel rounds = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        rounds.add(newRoundButton);
        rounds.add(seedButton);

        feedback.setHorizontalAlignment(SwingConstants.CENTER);
        feedback.setFont(feedback.getFont().deriveFont(Font.BOLD, 14f));

        JPanel controls = new JPanel(new GridLayout(3, 1));
        controls.add(play);
        controls.add(feedback);
        controls.add(rounds);

        JPanel top = new JPanel(new BorderLayout());
        top.add(tiles, BorderLayout.NORTH);
        top.add(controls, BorderLayout.CENTER);

        foundArea.setEditable(false);
        foundArea.setLineWrap(true);
        foundArea.setWrapStyleWord(true);
        foundArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel tab = new JPanel(new BorderLayout(0, 6));
        tab.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        tab.add(top, BorderLayout.NORTH);
        tab.add(new JScrollPane(foundArea), BorderLayout.CENTER);
        return tab;
    }

    private JPanel inspectorTab() {
        keyType.addActionListener(e -> refreshInspector());
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refreshInspector());
        JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        options.add(new JLabel("Key type:"));
        options.add(keyType);
        options.add(refresh);
        options.add(new JLabel("   WeakKey holds the same signatures, but its hash code only sums the character codes."));

        statsArea.setEditable(false);
        statsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        chainsArea.setEditable(false);
        chainsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JPanel middle = new JPanel(new GridLayout(1, 2, 8, 0));
        JScrollPane stats = new JScrollPane(statsArea);
        stats.setBorder(BorderFactory.createTitledBorder("Your map"));
        histogram.setBorder(BorderFactory.createTitledBorder("Buckets by chain length"));
        middle.add(stats);
        middle.add(histogram);

        JScrollPane chains = new JScrollPane(chainsArea);
        chains.setBorder(BorderFactory.createTitledBorder("The longest chains, read with bucketKeys(i)"));
        chains.setPreferredSize(new Dimension(800, 170));

        JPanel tab = new JPanel(new BorderLayout(0, 6));
        tab.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        tab.add(options, BorderLayout.NORTH);
        tab.add(middle, BorderLayout.CENTER);
        tab.add(chains, BorderLayout.SOUTH);
        return tab;
    }

    // ---------- calls into ChainHashMap ----------

    private static ExecutorService newWorker() {
        return Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "ChainHashMap calls");
            t.setDaemon(true);
            return t;
        });
    }

    /**
     * Runs one job of calls into the student's map on a worker thread and waits for it.
     * An exception is shown in the status bar. A job that does not finish within
     * TIME_LIMIT_MS is abandoned, and both maps are dropped, since the stuck call may
     * still be changing them. Returns null when the job failed.
     */
    private <R> R ask(String phase, Callable<R> job) {
        lastCall = "";
        Future<R> future = worker.submit(job);
        try {
            return future.get(TIME_LIMIT_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            worker.shutdownNow();
            worker = newWorker();
            map = null;
            weakMap = null;
            problem(phase + ": " + called() + " did not return within " + TIME_LIMIT_MS / 1000
                    + " seconds. A chain may loop back on itself (after a resize, no node's next may point"
                    + " into the old table). Fix it and restart the game.");
        } catch (ExecutionException e) {
            problem(phase + ": " + called() + " failed: " + describe(e.getCause()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return null;
    }

    /** The call being made when a job failed, for the status bar. */
    private String called() {
        String call = lastCall;
        return call.startsWith("new ") ? call : "ChainHashMap." + call;
    }

    private static String describe(Throwable t) {
        String message = t.getMessage();
        return t.getClass().getSimpleName() + (message == null ? "" : ": " + message);
    }

    private static String show(Object key) {
        return key instanceof WeakKey ? "WeakKey(\"" + key + "\")" : "\"" + key + "\"";
    }

    private void problem(String message) {
        status.setForeground(WARNING);
        status.setText(message);
    }

    private void info(String message) {
        status.setForeground(Color.DARK_GRAY);
        status.setText(message);
    }

    // ---------- loading ----------

    private void loadWords() {
        List<String> lines;
        try {
            lines = Files.readAllLines(Path.of(WORDS_FILE), StandardCharsets.UTF_8);
        } catch (IOException e) {
            problem(WORDS_FILE + " was not found in " + Path.of("").toAbsolutePath()
                    + ". Run the game from the folder that contains it.");
            return;
        }
        Set<String> distinct = new TreeSet<>();
        for (String line : lines) {
            String w = line.trim().toLowerCase(Locale.ROOT);
            if (w.length() >= SHORTEST && w.length() <= LETTERS && w.chars().allMatch(c -> c >= 'a' && c <= 'z')) {
                words.add(w);
                distinct.add(signature(w));
                if (w.length() == LETTERS) {
                    sevens.add(w);
                }
            }
        }
        signatures = distinct.size();

        map = build("Loading " + WORDS_FILE, Function.identity());
        if (map != null) {
            ChainHashMap<String, List<String>> m = map;
            Integer[] shape = ask("Reading the map after loading", () -> {
                lastCall = "size()";
                int n = m.size();
                lastCall = "capacity()";
                return new Integer[] {n, m.capacity()};
            });
            if (shape != null) {
                info(String.format("Loaded %,d words: your map holds %,d signatures in %,d buckets.",
                        words.size(), shape[0], shape[1]));
            }
        }
    }

    /**
     * A new map, filled the way TODO.md describes: for each word, get(signature);
     * if that is null, put(signature, new list); then add the word to the list.
     */
    private <Q> ChainHashMap<Q, List<String>> build(String phase, Function<String, Q> keyOf) {
        return ask(phase, () -> {
            lastCall = "new ChainHashMap()";
            ChainHashMap<Q, List<String>> m = new ChainHashMap<>();
            MyMap<Q, List<String>> dictionary = m;
            for (String w : words) {
                Q key = keyOf.apply(signature(w));
                lastCall = "get(" + show(key) + ")";
                List<String> list = dictionary.get(key);
                if (list == null) {
                    list = new ArrayList<>();
                    lastCall = "put(" + show(key) + ", a new list)";
                    dictionary.put(key, list);
                }
                list.add(w);
            }
            return m;
        });
    }

    private static String signature(String word) {
        char[] c = word.toCharArray();
        Arrays.sort(c);
        return new String(c);
    }

    // ---------- the game ----------

    private void newRound(int s) {
        gaveUp = false;
        answers.clear();
        found.clear();
        input.setText("");
        if (sevens.isEmpty()) {
            letters = new char[0];
            roundLabel.setText("No words loaded");
            showTiles();
            showFound();
            return;
        }
        round++;
        seed = s;
        shuffler = new Random(seed);
        String word = sevens.get(shuffler.nextInt(sevens.size()));
        letters = word.toCharArray();
        shuffleLetters();
        roundLabel.setText("Round " + round + " · seed " + seed);

        if (map == null) {
            feedback.setForeground(WARNING);
            feedback.setText("Your map is not ready, so no word can score. See the message below.");
        } else {
            ChainHashMap<String, List<String>> m = map;
            Set<String> result = ask("Starting round " + round, () -> lookUp(m, letters));
            if (result != null) {
                answers.addAll(result);
                feedback.setForeground(Color.DARK_GRAY);
                feedback.setText("Find as many words of " + SHORTEST + " to " + LETTERS + " letters as you can.");
                if (!answers.contains(word)) {
                    problem("The round's own word was not found by get(\"" + signature(word)
                            + "\"): your map lost a key, or returned the wrong list.");
                }
            }
        }
        showTiles();
        showFound();
        input.requestFocusInWindow();
    }

    /** get for the signature of every choice of 3 or more of the letters: 99 calls for 7 letters. */
    private Set<String> lookUp(ChainHashMap<String, List<String>> m, char[] shown) {
        char[] sorted = shown.clone();
        Arrays.sort(sorted);
        Set<String> result = new TreeSet<>(BY_LENGTH);
        for (int mask = 1; mask < 1 << sorted.length; mask++) {
            if (Integer.bitCount(mask) < SHORTEST) {
                continue;
            }
            StringBuilder sig = new StringBuilder();
            for (int i = 0; i < sorted.length; i++) {
                if ((mask & 1 << i) != 0) {
                    sig.append(sorted[i]);
                }
            }
            lastCall = "get(\"" + sig + "\")";
            List<String> list = m.get(sig.toString());
            if (list != null) {
                result.addAll(list);
            }
        }
        return result;
    }

    private void submit() {
        String w = input.getText().trim().toLowerCase(Locale.ROOT);
        input.setText("");
        if (w.isEmpty() || letters.length == 0) {
            return;
        }
        if (gaveUp) {
            say(WARNING, "This round is over. Press New round.");
        } else if (w.length() < SHORTEST) {
            say(WARNING, "Words have at least " + SHORTEST + " letters.");
        } else if (!fits(w)) {
            say(WARNING, "\"" + w + "\" uses letters that are not on the board.");
        } else if (found.contains(w)) {
            say(Color.DARK_GRAY, "You already found \"" + w + "\".");
        } else if (answers.contains(w)) {
            found.add(w);
            int points = points(w);
            score += points;
            scoreLabel.setText("Score " + score);
            say(GOOD, found.size() == answers.size()
                    ? "\"" + w + "\" +" + points + ". You found every word!"
                    : "\"" + w + "\" +" + points);
        } else {
            say(WARNING, "\"" + w + "\" is not in the word list.");
        }
        showFound();
    }

    private void say(Color color, String message) {
        feedback.setForeground(color);
        feedback.setText(message);
    }

    /** true when w uses each letter at most as many times as it is shown. */
    private boolean fits(String w) {
        int[] left = new int[26];
        for (char c : letters) {
            left[c - 'a']++;
        }
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            if (c < 'a' || c > 'z' || --left[c - 'a'] < 0) {
                return false;
            }
        }
        return true;
    }

    private static int points(String w) {
        return 10 * (w.length() - 2) + (w.length() == LETTERS ? 50 : 0);
    }

    private void shuffle() {
        if (letters.length > 0) {
            shuffleLetters();
            showTiles();
        }
    }

    private void shuffleLetters() {
        for (int i = letters.length - 1; i > 0; i--) {
            int j = shuffler.nextInt(i + 1);
            char t = letters[i];
            letters[i] = letters[j];
            letters[j] = t;
        }
    }

    private void giveUp() {
        if (letters.length == 0 || gaveUp) {
            return;
        }
        gaveUp = true;
        say(Color.DARK_GRAY, "Here are the words you missed. Press New round to play again.");
        showFound();
    }

    private void replaySeed() {
        String text = JOptionPane.showInputDialog(this, "Seed of the round to replay:", seed);
        if (text == null) {
            return;
        }
        try {
            newRound(Integer.parseInt(text.trim()));
        } catch (NumberFormatException e) {
            say(WARNING, "\"" + text.trim() + "\" is not a whole number.");
        }
    }

    private void showTiles() {
        tiles.removeAll();
        for (char c : letters) {
            JLabel tile = new JLabel(String.valueOf(Character.toUpperCase(c)), SwingConstants.CENTER);
            tile.setOpaque(true);
            tile.setBackground(TILE);
            tile.setFont(tile.getFont().deriveFont(Font.BOLD, 34f));
            tile.setPreferredSize(new Dimension(64, 64));
            tile.setBorder(BorderFactory.createLineBorder(TILE_EDGE, 2));
            tiles.add(tile);
        }
        tiles.revalidate();
        tiles.repaint();
    }

    private void showFound() {
        StringBuilder text = new StringBuilder();
        text.append("Found ").append(found.size()).append(" of ").append(answers.size()).append('\n');
        appendByLength(text, found);
        if (gaveUp) {
            Set<String> missed = new TreeSet<>(BY_LENGTH);
            missed.addAll(answers);
            missed.removeAll(found);
            text.append("\nMissed ").append(missed.size()).append('\n');
            appendByLength(text, missed);
        }
        foundArea.setText(text.toString());
        foundArea.setCaretPosition(0);
    }

    private static void appendByLength(StringBuilder text, Set<String> list) {
        for (int len = LETTERS; len >= SHORTEST; len--) {
            List<String> same = new ArrayList<>();
            for (String w : list) {
                if (w.length() == len) {
                    same.add(w);
                }
            }
            if (!same.isEmpty()) {
                text.append("  ").append(len).append(" letters: ").append(String.join(", ", same)).append('\n');
            }
        }
    }

    // ---------- the Hash Inspector ----------

    /** What the inspector shows for one map; filled on the worker thread. */
    private static final class Report {
        int capacity;
        int size;
        double loadFactor;
        int chainSum;
        int longest;
        int empty;
        final int[] histogram = new int[6];   // buckets with chain length 0, 1, 2, 3, 4, 5 or more
        final List<String> chains = new ArrayList<>();
    }

    private void refreshInspector() {
        boolean weak = keyType.getSelectedIndex() == 1;
        if (weak && !weakTried && !words.isEmpty()) {
            weakTried = true;
            weakMap = build("Loading " + WORDS_FILE + " with WeakKey keys", WeakKey::new);
        }
        ChainHashMap<?, ?> m = weak ? weakMap : map;
        if (m == null) {
            statsArea.setText("There is no " + (weak ? "WeakKey" : "String")
                    + " map to inspect.\nIt could not be built: see the message in the status bar.");
            histogram.show(null);
            chainsArea.setText("");
            return;
        }
        Report r = ask("Hash Inspector", () -> inspect(m));
        if (r == null) {
            return;
        }
        StringBuilder s = new StringBuilder();
        s.append(String.format("Key type         %s%n", weak ? "WeakKey" : "String"));
        s.append(String.format("capacity()       %,d%n", r.capacity));
        s.append(String.format("size()           %,d%n", r.size));
        s.append(String.format("loadFactor()     %.3f%n", r.loadFactor));
        s.append(String.format("Longest chain    %,d%n", r.longest));
        s.append(String.format("Empty buckets    %,d%n", r.empty));
        int used = r.capacity - r.empty;
        s.append(String.format("Average chain    %.2f  (non-empty buckets only)%n%n", used == 0 ? 0.0 : r.chainSum / (double) used));
        s.append("Checks\n");
        s.append(r.chainSum == r.size
                ? check(true, "chain lengths add up to size()")
                : check(false, String.format("chain lengths add up to %,d, not size()", r.chainSum)));
        s.append(r.size == signatures
                ? check(true, "size() = signatures in words.txt")
                : check(false, String.format("words.txt has %,d signatures, not size()", signatures)));
        s.append(check(Math.abs(r.loadFactor - r.size / (double) r.capacity) < 1e-9, "loadFactor() = size() / capacity()"));
        s.append(check(r.loadFactor <= 0.75, "loadFactor() is at most 0.75"));
        statsArea.setText(s.toString());
        statsArea.setCaretPosition(0);
        histogram.show(r.histogram);
        chainsArea.setText(String.join("\n", r.chains));
        chainsArea.setCaretPosition(0);
    }

    private static String check(boolean ok, String what) {
        return (ok ? "  OK    " : "  FAIL  ") + what + "\n";
    }

    private Report inspect(ChainHashMap<?, ?> m) {
        Report r = new Report();
        lastCall = "capacity()";
        r.capacity = m.capacity();
        lastCall = "size()";
        r.size = m.size();
        lastCall = "loadFactor()";
        r.loadFactor = m.loadFactor();
        int[] length = new int[r.capacity];
        for (int i = 0; i < r.capacity; i++) {
            lastCall = "chainLength(" + i + ")";
            length[i] = m.chainLength(i);
            r.chainSum += length[i];
            r.longest = Math.max(r.longest, length[i]);
            r.histogram[Math.min(length[i], 5)]++;
            if (length[i] == 0) {
                r.empty++;
            }
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < r.capacity; i++) {
            if (length[i] > 0) {
                order.add(i);
            }
        }
        order.sort((a, b) -> length[b] != length[a] ? length[b] - length[a] : a - b);
        for (int i : order.subList(0, Math.min(CHAINS_SHOWN, order.size()))) {
            lastCall = "bucketKeys(" + i + ")";
            List<?> keys = m.bucketKeys(i);
            StringBuilder line = new StringBuilder(String.format("bucket %,7d  length %3d:  ", i, length[i]));
            for (int k = 0; k < Math.min(KEYS_SHOWN, keys.size()); k++) {
                line.append(k == 0 ? "" : ", ").append(keys.get(k));
            }
            if (keys.size() > KEYS_SHOWN) {
                line.append(", ... (").append(keys.size() - KEYS_SHOWN).append(" more)");
            }
            if (keys.size() != length[i]) {
                line.append("   <- PROBLEM: bucketKeys has ").append(keys.size()).append(" keys");
            }
            r.chains.add(line.toString());
        }
        return r;
    }

    /** A bar chart of how many buckets have each chain length. */
    private static final class Histogram extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final String[] LABELS = {"0", "1", "2", "3", "4", "5+"};
        private int[] counts;

        void show(int[] counts) {
            this.counts = counts;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (counts == null) {
                return;
            }
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int max = 1;
            for (int c : counts) {
                max = Math.max(max, c);
            }
            int left = 20;
            int top = 40;
            int bottom = getHeight() - 30;
            int slot = (getWidth() - 2 * left) / counts.length;
            FontMetrics fm = g.getFontMetrics();
            for (int i = 0; i < counts.length; i++) {
                int h = (int) Math.round((bottom - top) * (counts[i] / (double) max));
                int x = left + i * slot + slot / 6;
                int w = slot * 2 / 3;
                g.setColor(BAR);
                g.fillRect(x, bottom - h, w, h);
                g.setColor(Color.DARK_GRAY);
                String count = String.format("%,d", counts[i]);
                g.drawString(count, x + (w - fm.stringWidth(count)) / 2, bottom - h - 4);
                g.drawString(LABELS[i], x + (w - fm.stringWidth(LABELS[i])) / 2, bottom + fm.getAscent() + 4);
            }
            g.drawLine(left, bottom, getWidth() - left, bottom);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WordJumbleApp().setVisible(true));
    }
}
