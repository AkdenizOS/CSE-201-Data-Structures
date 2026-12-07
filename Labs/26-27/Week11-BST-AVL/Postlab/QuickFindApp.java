import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * CSE201 Post-Lab 11 - the QuickFind search window. Provided and complete.
 * Do not modify or submit this file.
 *
 * Compile it together with your deliverable: javac *.java, then java QuickFindApp.
 * Run it from the folder that contains words.txt.
 *
 * Every word is stored in a RankedAVLTree<String>. Only the calls in TODO.md's
 * "How the App Uses Your Tree" table are made. Every call into RankedAVLTree is
 * wrapped: an exception from your code appears in the status bar instead of
 * crashing the window, and a call that never returns (a walk that never moves
 * down the tree) is abandoned after a few seconds. The Tree view reads the
 * nodes directly, so it shows each node's stored size exactly as your code left it.
 */
public class QuickFindApp extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String WORDS_FILE = "words.txt";
    private static final char LAST_CHAR = '￿';  // hi = prefix + LAST_CHAR
    private static final int PAGE = 10;
    private static final int SHOW_ALL_LIMIT = 200;
    private static final int TREE_LEVELS = 4;        // levels drawn in the Tree view
    private static final int MAX_DEPTH = 64;         // deeper than any AVL tree of this size; guards a broken tree
    private static final long TIME_LIMIT_MS = 3000;

    private static final Color GOOD = new Color(20, 120, 40);
    private static final Color WARNING = new Color(170, 30, 30);
    private static final Color NODE = new Color(225, 236, 252);
    private static final Color NODE_EDGE = new Color(70, 110, 180);
    private static final Color BAD_NODE = new Color(252, 215, 215);

    private static final String DASH = "–";
    private static final String DOT = " · ";

    // ---------- the search tab ----------
    private final JTextField searchField = new JTextField(18);
    private final JLabel matchLabel = new JLabel(" ");
    private final JButton prevButton = new JButton("◀ Prev");
    private final JButton nextButton = new JButton("Next ▶");
    private final JButton showAllButton = new JButton("Show all");
    private final DefaultListModel<String> results = new DefaultListModel<>();
    private final JList<String> resultList = new JList<>(results);
    private final JLabel nearestLabel = new JLabel(" ");
    private final JLabel selectedLabel = new JLabel("(click a word)");
    private final JButton lowerButton = new JButton("← lower");
    private final JButton higherButton = new JButton("higher →");
    private final JTextField wordField = new JTextField(14);
    private final JButton addButton = new JButton("Add word");
    private final JButton deleteButton = new JButton("Delete word");

    // ---------- the Tree view tab ----------
    private final JLabel treeChecks = new JLabel(" ");
    private final TreePanel treePanel = new TreePanel();
    private final JButton backToRoot = new JButton("Back to root");

    private final JLabel title = new JLabel("QUICKFIND");
    private final JLabel loadedLabel = new JLabel(" ");
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel status = new JLabel(" ");

    // ---------- state ----------
    private RankedAVLTree<String> tree = new RankedAVLTree<>();
    private String prefix = "";
    private int page;                   // the page shown, from 0
    private boolean showingAll;
    private String selected;            // the word the arrows move from

    private ExecutorService worker = newWorker();
    private volatile String lastCall = "";  // the call into RankedAVLTree being made, for messages

    public QuickFindApp() {
        super("QuickFind - CSE201 Post-Lab 11");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        loadedLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel header = new JPanel(new GridLayout(1, 2));
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        header.add(title);
        header.add(loadedLabel);

        tabs.addTab("Search", searchTab());
        tabs.addTab("Tree view", treeTab());
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1) {
                refreshTreeView();
            }
        });

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        setSize(900, 620);
        setMinimumSize(new Dimension(720, 480));
        setLocationRelativeTo(null);

        loadWords();
        search();
    }

    private JPanel searchTab() {
        searchField.setFont(searchField.getFont().deriveFont(Font.PLAIN, 16f));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { search(); }
            public void removeUpdate(DocumentEvent e) { search(); }
            public void changedUpdate(DocumentEvent e) { search(); }
        });
        prevButton.addActionListener(e -> { page--; showPage(); });
        nextButton.addActionListener(e -> { page++; showPage(); });
        showAllButton.addActionListener(e -> showAll());

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchRow.add(new JLabel("Search:"));
        searchRow.add(searchField);
        searchRow.add(prevButton);
        searchRow.add(nextButton);
        searchRow.add(showAllButton);

        matchLabel.setFont(matchLabel.getFont().deriveFont(Font.BOLD, 14f));
        JPanel matchRow = new JPanel(new BorderLayout());
        matchRow.setBorder(BorderFactory.createEmptyBorder(2, 12, 2, 12));
        matchRow.add(matchLabel);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(searchRow);
        top.add(matchRow);

        resultList.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        resultList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultList.addListSelectionListener(e -> {
            String w = resultList.getSelectedValue();
            if (!e.getValueIsAdjusting() && w != null) {
                select(w);
            }
        });
        bindArrow(resultList, KeyEvent.VK_LEFT, false);
        bindArrow(resultList, KeyEvent.VK_RIGHT, true);

        lowerButton.addActionListener(e -> step(false));
        higherButton.addActionListener(e -> step(true));
        addButton.addActionListener(e -> edit(true));
        deleteButton.addActionListener(e -> edit(false));
        wordField.addActionListener(e -> edit(true));

        nearestLabel.setForeground(WARNING);
        selectedLabel.setFont(selectedLabel.getFont().deriveFont(Font.BOLD, 14f));

        JPanel nearestRow = new JPanel(new BorderLayout());
        nearestRow.setBorder(BorderFactory.createEmptyBorder(2, 12, 2, 12));
        nearestRow.add(nearestLabel);

        JPanel browseRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        browseRow.add(new JLabel("Selected word:"));
        browseRow.add(lowerButton);
        browseRow.add(selectedLabel);
        browseRow.add(higherButton);
        browseRow.add(new JLabel("   (or press ← / → in the list)"));

        JPanel editRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        editRow.add(new JLabel("Word:"));
        editRow.add(wordField);
        editRow.add(addButton);
        editRow.add(deleteButton);

        JPanel bottom = new JPanel(new GridLayout(3, 1));
        bottom.add(nearestRow);
        bottom.add(browseRow);
        bottom.add(editRow);

        JPanel tab = new JPanel(new BorderLayout());
        tab.add(top, BorderLayout.NORTH);
        tab.add(new JScrollPane(resultList), BorderLayout.CENTER);
        tab.add(bottom, BorderLayout.SOUTH);
        return tab;
    }

    private JPanel treeTab() {
        backToRoot.addActionListener(e -> {
            treePanel.top = tree.root;
            refreshTreeView();
        });
        treeChecks.setFont(treeChecks.getFont().deriveFont(Font.BOLD, 13f));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row.add(backToRoot);
        row.add(new JLabel("Click a node to look at its subtree. Each node shows its element, its stored size and height."));

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(row);
        JPanel checksRow = new JPanel(new BorderLayout());
        checksRow.setBorder(BorderFactory.createEmptyBorder(2, 12, 2, 12));
        checksRow.add(treeChecks);
        top.add(checksRow);

        JPanel tab = new JPanel(new BorderLayout());
        tab.add(top, BorderLayout.NORTH);
        tab.add(new JScrollPane(treePanel), BorderLayout.CENTER);
        return tab;
    }

    private void bindArrow(JComponent c, int key, boolean higher) {
        String name = higher ? "higher" : "lower";
        c.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(key, 0), name);
        c.getActionMap().put(name, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            public void actionPerformed(java.awt.event.ActionEvent e) {
                step(higher);
            }
        });
    }

    // ---------- calls into the student's tree ----------

    private static ExecutorService newWorker() {
        return Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "RankedAVLTree calls");
            t.setDaemon(true);
            return t;
        });
    }

    /**
     * Runs one job of calls into the student's tree on a worker thread and waits for it.
     * An exception is shown in the status bar. A job that does not finish within
     * TIME_LIMIT_MS is abandoned. Returns null when the job failed.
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
            problem(phase + ": RankedAVLTree." + lastCall + " did not return within " + TIME_LIMIT_MS / 1000
                    + " seconds. A walk may never move down the tree. Fix it and restart the app.");
        } catch (ExecutionException e) {
            problem(phase + ": RankedAVLTree." + lastCall + " failed: " + describe(e.getCause()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return null;
    }

    private static String describe(Throwable t) {
        String message = t.getMessage();
        return t.getClass().getSimpleName() + (message == null ? "" : ": " + message);
    }

    private static String quote(String s) {
        return s == null ? "null" : "\"" + s.replace(String.valueOf(LAST_CHAR), "\\uffff") + "\"";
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
                    + ". Run the app from the folder that contains it.");
            return;
        }
        List<String> words = new ArrayList<>();
        for (String line : lines) {
            String w = normalize(line);
            if (!w.isEmpty()) {
                words.add(w);
            }
        }
        Integer height = ask("Loading " + WORDS_FILE, () -> {
            for (String w : words) {
                lastCall = "insert(" + quote(w) + ")";
                tree.insert(w);
            }
            lastCall = "height()";
            return tree.height();
        });
        updateLoaded();
        if (height != null) {
            info(String.format("Loaded %,d words from %s in alphabetical order. Tree height: %d.",
                    tree.size, WORDS_FILE, height));
        }
    }

    /** Lowercase letters only; anything else is dropped. */
    private static String normalize(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.trim().toLowerCase(Locale.ROOT).toCharArray()) {
            if (c >= 'a' && c <= 'z') {
                b.append(c);
            }
        }
        return b.toString();
    }

    private void updateLoaded() {
        loadedLabel.setText(String.format("words in the tree: %,d", tree.size));
    }

    // ---------- searching ----------

    /** What one search shows; filled on the worker thread. */
    private static final class Page {
        int count;
        int first;          // rank(lo)
        int end;            // rank(hi)
        final List<String> words = new ArrayList<>();
        String lower;
        String ceiling;
        boolean nearest;    // nothing matched, so lower and ceiling were asked
    }

    private void search() {
        prefix = normalize(searchField.getText());
        page = 0;
        showPage();
    }

    private void showPage() {
        showingAll = false;
        String p = prefix;
        String lo = p;
        String hi = p + LAST_CHAR;
        int k = page;
        Page r = ask("Search " + quote(p), () -> {
            Page s = new Page();
            lastCall = "countInRange(" + quote(lo) + ", " + quote(hi) + ")";
            s.count = tree.countInRange(lo, hi);
            if (s.count == 0) {
                s.nearest = true;
                lastCall = "lower(" + quote(p) + ")";
                s.lower = tree.lower(p);
                lastCall = "ceiling(" + quote(p) + ")";
                s.ceiling = tree.ceiling(p);
                return s;
            }
            lastCall = "rank(" + quote(lo) + ")";
            s.first = tree.rank(lo);
            lastCall = "rank(" + quote(hi) + ")";
            s.end = tree.rank(hi);
            for (int i = 0; i < PAGE && s.first + PAGE * k + i < s.end; i++) {
                int index = s.first + PAGE * k + i;
                lastCall = "select(" + index + ")";
                s.words.add(tree.select(index));
            }
            return s;
        });
        results.clear();
        nearestLabel.setText(" ");
        if (r == null) {
            matchLabel.setText(" ");
            prevButton.setEnabled(false);
            nextButton.setEnabled(false);
            return;
        }
        for (String w : r.words) {
            results.addElement(w);
        }
        int from = PAGE * page + 1;
        int to = PAGE * page + r.words.size();
        if (r.count == 0) {
            matchLabel.setText("No matches");
        } else if (r.words.isEmpty()) {
            matchLabel.setText(String.format("%,d matches" + DOT + "page %d is empty", r.count, page + 1));
        } else {
            matchLabel.setText(String.format("%,d matches" + DOT + "showing %,d" + DASH + "%,d", r.count, from, to));
        }
        if (r.nearest) {
            nearestLabel.setText("No match for " + quote(prefix) + ". Nearest words: "
                    + (r.lower == null ? "(none before)" : r.lower) + "  and  "
                    + (r.ceiling == null ? "(none after)" : r.ceiling));
        }
        prevButton.setEnabled(page > 0);
        nextButton.setEnabled(PAGE * (page + 1) < r.count);
        info(r.count == 0 ? " " : String.format("rank(lo) = %,d, rank(hi) = %,d, countInRange = %,d",
                r.first, r.end, r.count));
    }

    private void showAll() {
        String lo = prefix;
        String hi = prefix + LAST_CHAR;
        List<String> all = ask("Show all", () -> {
            lastCall = "range(" + quote(lo) + ", " + quote(hi) + ")";
            return tree.range(lo, hi);
        });
        if (all == null) {
            return;
        }
        showingAll = true;
        results.clear();
        nearestLabel.setText(" ");
        for (int i = 0; i < Math.min(SHOW_ALL_LIMIT, all.size()); i++) {
            results.addElement(all.get(i));
        }
        matchLabel.setText(all.size() <= SHOW_ALL_LIMIT
                ? String.format("range returned %,d words" + DOT + "showing all", all.size())
                : String.format("range returned %,d words" + DOT + "showing the first %d", all.size(), SHOW_ALL_LIMIT));
        prevButton.setEnabled(false);
        nextButton.setEnabled(false);
        info("Search again, or type in the box, to go back to pages.");
    }

    // ---------- browsing with lower and higher ----------

    private void select(String w) {
        selected = w;
        selectedLabel.setText(w);
    }

    private void step(boolean higher) {
        if (selected == null) {
            problem("Click a word in the list first.");
            return;
        }
        String from = selected;
        String name = higher ? "higher" : "lower";
        // wrapped in an array, because null is a legitimate answer and ask returns null on failure
        String[] answer = ask(name, () -> {
            lastCall = name + "(" + quote(from) + ")";
            return new String[] {higher ? tree.higher(from) : tree.lower(from)};
        });
        if (answer == null) {
            return;
        }
        String next = answer[0];
        if (next == null) {
            info("No word comes " + (higher ? "after " : "before ") + quote(from) + ".");
            return;
        }
        select(next);
        int at = results.indexOf(next);
        if (at >= 0) {
            resultList.setSelectedIndex(at);
            resultList.ensureIndexIsVisible(at);
        } else {
            resultList.clearSelection();
        }
        info(name + "(" + quote(from) + ") = " + quote(next));
    }

    // ---------- adding and deleting ----------

    private void edit(boolean add) {
        String w = normalize(wordField.getText());
        if (w.isEmpty()) {
            problem("Type a word made of the letters a" + DASH + "z first.");
            return;
        }
        String name = add ? "insert" : "remove";
        Boolean changed = ask(add ? "Add word" : "Delete word", () -> {
            lastCall = name + "(" + quote(w) + ")";
            return add ? tree.insert(w) : tree.remove(w);
        });
        if (changed == null) {
            return;
        }
        updateLoaded();
        treePanel.top = tree.root;
        if (showingAll) {
            showAll();
        } else {
            showPage();
        }
        if (changed) {
            info((add ? "Added " : "Deleted ") + quote(w) + ". The tree now holds " + tree.size + " words.");
        } else {
            info(quote(w) + (add ? " is already in the tree." : " is not in the tree."));
        }
        if (tabs.getSelectedIndex() == 1) {
            refreshTreeView();
        }
    }

    // ---------- the Tree view ----------

    private void refreshTreeView() {
        if (treePanel.top == null) {
            treePanel.top = tree.root;
        }
        int[] wrong = new int[1];
        int counted = countNodes(tree.root, 0, wrong);
        int rootSize = tree.root == null ? 0 : tree.root.size;
        boolean ok = wrong[0] == 0 && rootSize == tree.size && counted == tree.size;
        treeChecks.setForeground(ok ? GOOD : WARNING);
        treeChecks.setText(String.format("size() = %,d" + DOT + "root.size = %,d" + DOT + "nodes = %,d"
                + DOT + "sizes that are not 1 + left.size + right.size: %,d%s",
                tree.size, rootSize, counted, wrong[0], ok ? "   OK" : " (red)"));
        treePanel.relayout();
    }

    /** Counts the nodes below node, and in wrong[0] those whose stored size breaks the formula. */
    private static int countNodes(AVLNode<String> node, int depth, int[] wrong) {
        if (node == null || depth > MAX_DEPTH) {
            return 0;
        }
        if (!sizeOk(node)) {
            wrong[0]++;
        }
        return 1 + countNodes(node.left, depth + 1, wrong) + countNodes(node.right, depth + 1, wrong);
    }

    private static boolean sizeOk(AVLNode<String> node) {
        int left = node.left == null ? 0 : node.left.size;
        int right = node.right == null ? 0 : node.right.size;
        return node.size == 1 + left + right;
    }

    /** Draws TREE_LEVELS levels of the tree, starting at top. Click a node to start there. */
    private final class TreePanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int BOX_W = 96;
        private static final int BOX_H = 38;
        private static final int LEVEL_GAP = 70;

        AVLNode<String> top;
        private final List<Rectangle> boxes = new ArrayList<>();
        private final List<AVLNode<String>> boxNodes = new ArrayList<>();

        TreePanel() {
            setBackground(Color.WHITE);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    for (int i = 0; i < boxes.size(); i++) {
                        if (boxes.get(i).contains(e.getPoint())) {
                            top = boxNodes.get(i);
                            refreshTreeView();
                            return;
                        }
                    }
                }
            });
        }

        void relayout() {
            int leaves = 1 << (TREE_LEVELS - 1);
            setPreferredSize(new Dimension(leaves * (BOX_W + 8), TREE_LEVELS * LEVEL_GAP + 20));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boxes.clear();
            boxNodes.clear();
            if (top == null) {
                g.setColor(Color.DARK_GRAY);
                g.drawString("The tree is empty.", 20, 30);
                return;
            }
            draw(g, top, 0, 0, getWidth());
        }

        /** Draws node centred in [left, right) at the given depth below top. */
        private void draw(Graphics2D g, AVLNode<String> node, int depth, int left, int right) {
            int cx = (left + right) / 2;
            int y = 16 + depth * LEVEL_GAP;
            if (depth + 1 < TREE_LEVELS) {
                g.setColor(Color.GRAY);
                if (node.left != null) {
                    g.drawLine(cx, y + BOX_H, (left + cx) / 2, y + LEVEL_GAP);
                    draw(g, node.left, depth + 1, left, cx);
                }
                if (node.right != null) {
                    g.drawLine(cx, y + BOX_H, (cx + right) / 2, y + LEVEL_GAP);
                    draw(g, node.right, depth + 1, cx, right);
                }
            }
            boolean ok = sizeOk(node);
            Rectangle box = new Rectangle(cx - BOX_W / 2, y, BOX_W, BOX_H);
            g.setColor(ok ? NODE : BAD_NODE);
            g.fillRoundRect(box.x, box.y, box.width, box.height, 10, 10);
            g.setColor(ok ? NODE_EDGE : WARNING);
            g.drawRoundRect(box.x, box.y, box.width, box.height, 10, 10);

            FontMetrics fm = g.getFontMetrics();
            String text = String.valueOf(node.element);
            while (text.length() > 1 && fm.stringWidth(text) > BOX_W - 8) {
                text = text.substring(0, text.length() - 1);
            }
            if (!text.equals(String.valueOf(node.element))) {
                text = text.substring(0, Math.max(1, text.length() - 1)) + "…";
            }
            g.setColor(Color.BLACK);
            g.drawString(text, cx - fm.stringWidth(text) / 2, y + 15);
            String numbers = "size " + node.size + "  h " + node.height;
            g.setColor(ok ? Color.DARK_GRAY : WARNING);
            g.drawString(numbers, cx - fm.stringWidth(numbers) / 2, y + 31);

            if (depth + 1 >= TREE_LEVELS && (node.left != null || node.right != null)) {
                g.setColor(Color.GRAY);
                g.drawString("▼", cx - fm.stringWidth("▼") / 2, y + BOX_H + 14);
            }
            boxes.add(box);
            boxNodes.add(node);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QuickFindApp().setVisible(true));
    }
}
