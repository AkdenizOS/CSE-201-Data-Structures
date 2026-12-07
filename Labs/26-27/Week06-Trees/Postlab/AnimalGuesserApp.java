import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.RenderingHints;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * CSE201 Post-Lab 6 - the Animal Guesser game. Provided and complete.
 * Do not modify or submit this file.
 *
 * Compile it together with your deliverable: javac *.java, then java AnimalGuesserApp.
 *
 * The game keeps everything it knows in your ProperBinaryTree<String>. It has
 * three conventions of its own, which your tree knows nothing about: an inner
 * node holds a question, a leaf holds an animal; left is "yes", right is "no";
 * a question ends with "?". That last rule is how animals.txt tells questions
 * from animals.
 *
 * The game changes the tree only through splitLeaf and removeLeaf. It reads the
 * node fields to walk down during a round and to draw the tree, but it never
 * changes them, so a wrong link in your tree shows up on screen.
 *
 * Every call into ProperBinaryTree is wrapped, so an exception from your code
 * appears in the status bar instead of crashing the window.
 */
public class AnimalGuesserApp extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Path FILE = Paths.get("animals.txt");
    private static final String FALLBACK_ANIMAL = "cat";
    private static final String IDLE = "Think of an animal, then press New game.";

    private final JLabel prompt = new JLabel(IDLE, SwingConstants.CENTER);
    private final JButton newGameButton = new JButton("New game");
    private final JButton yesButton = new JButton("Yes");
    private final JButton noButton = new JButton("No");
    private final JButton whyButton = new JButton("Why?");
    private final JButton forgetButton = new JButton("Forget...");
    private final JLabel animalsStat = new JLabel();
    private final JLabel questionsStat = new JLabel();
    private final JLabel longestStat = new JLabel();
    private final JLabel averageStat = new JLabel();
    private final JLabel balancedStat = new JLabel();
    private final JTextArea whyArea = new JTextArea();
    private final TreeView treeView = new TreeView();
    private final JLabel status = new JLabel(" ");

    private ProperBinaryTree<String> tree;
    private BinaryNode<String> current;    // the node being asked about; null when no round is running
    private boolean guessing;              // current is a leaf, and the game is guessing it
    private int asked;                     // questions asked in this round
    private BinaryNode<String> lastGuess;  // the leaf that "Why?" explains
    private boolean failed;                // set when the last call into ProperBinaryTree threw

    public AnimalGuesserApp() {
        super("Animal Guesser - CSE201 Post-Lab 6");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        prompt.setFont(prompt.getFont().deriveFont(Font.BOLD, 20f));
        prompt.setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 8));
        newGameButton.addActionListener(e -> newGame());
        yesButton.addActionListener(e -> answer(true));
        noButton.addActionListener(e -> answer(false));
        whyButton.addActionListener(e -> why());
        forgetButton.addActionListener(e -> forget());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        buttons.add(newGameButton);
        buttons.add(yesButton);
        buttons.add(noButton);
        buttons.add(whyButton);
        buttons.add(forgetButton);
        JPanel game = new JPanel(new BorderLayout());
        game.add(prompt, BorderLayout.CENTER);
        game.add(buttons, BorderLayout.SOUTH);

        JPanel stats = new JPanel(new GridLayout(0, 1, 0, 4));
        stats.setBorder(BorderFactory.createTitledBorder("Statistics"));
        stats.add(animalsStat);
        stats.add(questionsStat);
        stats.add(longestStat);
        stats.add(averageStat);
        stats.add(balancedStat);

        whyArea.setEditable(false);
        whyArea.setLineWrap(true);
        whyArea.setWrapStyleWord(true);
        whyArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane whyScroll = new JScrollPane(whyArea);
        whyScroll.setBorder(BorderFactory.createTitledBorder("Why? - how I reached my last guess"));

        JPanel side = new JPanel(new BorderLayout(0, 8));
        side.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        side.add(stats, BorderLayout.NORTH);
        side.add(whyScroll, BorderLayout.CENTER);
        side.setPreferredSize(new Dimension(340, 0));

        JScrollPane treeScroll = new JScrollPane(treeView);
        treeScroll.getHorizontalScrollBar().setUnitIncrement(16);
        treeScroll.getVerticalScrollBar().setUnitIncrement(16);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, treeScroll, side);
        split.setResizeWeight(1.0);

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(game, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setJMenuBar(menus());

        setSize(1200, 760);
        setLocationRelativeTo(null);
        load();
    }

    private JMenuBar menus() {
        JMenu file = new JMenu("File");
        JMenuItem save = new JMenuItem("Save to animals.txt");
        save.addActionListener(e -> save());
        JMenuItem load = new JMenuItem("Load from animals.txt");
        load.addActionListener(e -> load());
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        file.add(save);
        file.add(load);
        file.addSeparator();
        file.add(exit);
        JMenuBar bar = new JMenuBar();
        bar.add(file);
        return bar;
    }

    // ---------- calls into ProperBinaryTree ----------

    private interface Call<R> {
        R run();
    }

    /** Runs one call into the student's tree; an exception is shown in the status bar. */
    private <R> R ask(String what, Call<R> call) {
        if (tree == null) {
            return null;
        }
        try {
            return call.run();
        } catch (Throwable t) {
            failed = true;
            status.setText(what + " failed: " + describe(t));
            return null;
        }
    }

    private static String describe(Throwable t) {
        String message = t.getMessage();
        return t.getClass().getSimpleName() + (message == null ? "" : ": " + message);
    }

    /** Replaces the tree with a new one-node tree; false if the constructor threw. */
    private boolean newTree(String rootElement) {
        try {
            tree = new ProperBinaryTree<>(rootElement);
            return true;
        } catch (Throwable t) {
            tree = null;
            status.setText("new ProperBinaryTree(\"" + rootElement + "\") failed: " + describe(t));
            return false;
        }
    }

    private boolean noTree() {
        if (tree == null) {
            status.setText("There is no tree: the ProperBinaryTree constructor failed. Write it, recompile and restart.");
        }
        return tree == null;
    }

    // ---------- playing a round ----------

    private void newGame() {
        if (noTree()) {
            return;
        }
        lastGuess = null;
        whyArea.setText("");
        asked = 0;
        failed = false;
        BinaryNode<String> root = ask("root()", () -> tree.root());
        if (root == null) {
            if (!failed) {
                status.setText("root() returned null, but the tree is never empty");
            }
            endRound(IDLE);
            return;
        }
        current = root;
        showCurrent();
    }

    /** Asks the question at current, or guesses the animal there. */
    private void showCurrent() {
        failed = false;
        BinaryNode<String> node = current;
        Boolean leaf = ask("isLeaf(\"" + node.element + "\" node)", () -> tree.isLeaf(node));
        if (leaf == null) {
            endRound(IDLE);
            return;
        }
        guessing = leaf;
        String text = String.valueOf(node.element);
        prompt.setText(guessing ? "Is it " + article(text) + text + "?" : text);
        refresh();
    }

    private void answer(boolean yes) {
        if (current == null) {
            return;
        }
        if (guessing) {
            BinaryNode<String> guessed = current;
            lastGuess = guessed;
            if (yes) {
                endRound("I guessed it with " + asked + " question" + (asked == 1 ? "" : "s") + "! Press New game to play again.");
            } else {
                endRound("You win! Press New game to play again.");
                teach(guessed);
            }
            refresh();
            return;
        }
        BinaryNode<String> next = yes ? current.left : current.right;
        if (next == null) {
            status.setText("\"" + current.element + "\" has no " + (yes ? "left" : "right")
                    + " child, but isLeaf returned false for it. Check splitLeaf and isLeaf.");
            endRound(IDLE);
            return;
        }
        asked++;
        current = next;
        showCurrent();
    }

    private void endRound(String message) {
        current = null;
        guessing = false;
        prompt.setText(message);
        refresh();
    }

    private static String article(String noun) {
        return !noun.isEmpty() && "aeiouAEIOU".indexOf(noun.charAt(0)) >= 0 ? "an " : "a ";
    }

    // ---------- teaching ----------

    /** Asks the player for their animal and a question, then splits the wrong guess. */
    private void teach(BinaryNode<String> leaf) {
        String guess = String.valueOf(leaf.element);
        String[] taught = teachDialog(guess);
        if (taught == null) {
            status.setText("Nothing was taught this time.");
            return;
        }
        String animal = taught[0];
        String question = taught[1];
        boolean yes = taught[2] != null;
        String left = yes ? animal : guess;
        String right = yes ? guess : animal;

        failed = false;
        Boolean ok = ask("splitLeaf(\"" + guess + "\" leaf, \"" + question + "\", \"" + left + "\", \"" + right + "\")",
                () -> tree.splitLeaf(leaf, question, left, right));
        if (Boolean.TRUE.equals(ok)) {
            lastGuess = yes ? leaf.left : leaf.right;
            prompt.setText("Thanks! Now I know " + article(animal) + animal + ".");
            status.setText("Learned \"" + animal + "\": splitLeaf turned the \"" + guess + "\" leaf into \"" + question + "\"");
        } else if (Boolean.FALSE.equals(ok)) {
            status.setText("splitLeaf returned false for a leaf and three non-null elements, so nothing was learned");
        }
        refresh();
    }

    /** {animal, question, non-null if the answer for the animal is yes}, or null if cancelled. */
    private String[] teachDialog(String guess) {
        JTextField animalField = new JTextField(24);
        JTextField questionField = new JTextField(32);
        JRadioButton yesAnswer = new JRadioButton("Yes", true);
        JRadioButton noAnswer = new JRadioButton("No");
        ButtonGroup group = new ButtonGroup();
        group.add(yesAnswer);
        group.add(noAnswer);
        JPanel answers = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        answers.add(yesAnswer);
        answers.add(noAnswer);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
        form.add(new JLabel("I give up. Which animal were you thinking of?"));
        form.add(animalField);
        form.add(new JLabel("Type a yes/no question that tells it apart from " + article(guess) + guess + ":"));
        form.add(questionField);
        form.add(new JLabel("For your animal, the answer to that question is:"));
        form.add(answers);

        while (true) {
            int choice = JOptionPane.showConfirmDialog(this, form, "Teach me",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return null;
            }
            String animal = animalField.getText().trim();
            String question = questionField.getText().trim();
            String problem = null;
            if (animal.isEmpty()) {
                problem = "Type the name of your animal.";
            } else if (animal.endsWith("?")) {
                problem = "An animal's name cannot end with \"?\": the game uses \"?\" to tell questions from animals.";
            } else if (animal.equalsIgnoreCase(guess)) {
                problem = guess + " is what I guessed. If that was right, you should have answered Yes.";
            } else if (question.length() < 2 || !question.endsWith("?")) {
                problem = "The question must end with \"?\", for example: Does it have a tail?";
            }
            if (problem == null) {
                return new String[] {animal, question, yesAnswer.isSelected() ? "yes" : null};
            }
            JOptionPane.showMessageDialog(this, problem, "Teach me", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------- Why? ----------

    /** Explains the last guess from pathFromRoot: each step went left (yes) or right (no). */
    private void why() {
        if (lastGuess == null) {
            whyArea.setText("Play a round first.");
            return;
        }
        BinaryNode<String> target = lastGuess;
        failed = false;
        List<BinaryNode<String>> path = ask("pathFromRoot(\"" + target.element + "\" node)", () -> tree.pathFromRoot(target));
        if (path == null) {
            if (!failed) {
                whyArea.setText("pathFromRoot returned null; it should return a list.");
            }
            return;
        }
        if (path.isEmpty()) {
            whyArea.setText("pathFromRoot returned an empty list for a node of the tree.");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            BinaryNode<String> node = path.get(i);
            if (node == null) {
                text.append("(a null node in the path)\n");
                continue;
            }
            if (i == path.size() - 1) {
                text.append("So I guessed: ").append(node.element).append('\n');
                break;
            }
            BinaryNode<String> next = path.get(i + 1);
            String answer = next == null ? "?"
                    : next == node.left ? "yes"
                    : next == node.right ? "no"
                    : "?  (the next node in the path is not a child of this one)";
            text.append(node.element).append("  ->  ").append(answer).append('\n');
        }
        BinaryNode<String> root = ask("root()", () -> tree.root());
        if (path.get(0) != root) {
            text.append("\nThe path does not start at the root.");
        }
        if (path.get(path.size() - 1) != target) {
            text.append("\nThe path does not end at the node I guessed.");
        }
        whyArea.setText(text.toString());
        whyArea.setCaretPosition(0);
    }

    // ---------- forgetting ----------

    private void forget() {
        if (noTree()) {
            return;
        }
        failed = false;
        List<String> animals = ask("leaves()", () -> tree.leaves());
        if (animals == null) {
            if (!failed) {
                status.setText("leaves() returned null; it should return a list.");
            }
            return;
        }
        if (animals.isEmpty()) {
            status.setText("leaves() returned an empty list, but a tree always has at least one leaf.");
            return;
        }
        Object choice = JOptionPane.showInputDialog(this, "Which animal should I forget?", "Forget",
                JOptionPane.QUESTION_MESSAGE, null, animals.toArray(), animals.get(0));
        if (choice == null) {
            return;
        }
        String animal = String.valueOf(choice);
        lastGuess = null;
        whyArea.setText("");
        endRound(IDLE);

        failed = false;
        BinaryNode<String> node = ask("find(\"" + animal + "\")", () -> tree.find(animal));
        if (node == null) {
            if (!failed) {
                status.setText("find(\"" + animal + "\") returned null, but leaves() listed it.");
            }
            return;
        }
        Boolean ok = ask("removeLeaf(\"" + animal + "\" node)", () -> tree.removeLeaf(node));
        if (Boolean.TRUE.equals(ok)) {
            status.setText("Forgot \"" + animal + "\"");
        } else if (Boolean.FALSE.equals(ok)) {
            status.setText(node.parent == null
                    ? "\"" + animal + "\" is the only animal I know, so it cannot be forgotten."
                    : "removeLeaf(find(\"" + animal + "\")) returned false, so nothing was forgotten.");
        }
        refresh();
    }

    // ---------- statistics, buttons and the tree view ----------

    /** Shows what the tree reports. */
    private void refresh() {
        Integer leaves = ask("countLeaves()", () -> tree.countLeaves());
        Integer size = ask("size()", () -> tree.size());
        Integer height = ask("height()", () -> tree.height());
        Integer total = ask("totalLeafDepth()", () -> tree.totalLeafDepth());

        animalsStat.setText("Animals I know: " + shown(leaves));
        questionsStat.setText("Questions I know: " + (leaves == null || size == null ? "?" : String.valueOf(size - leaves)));
        longestStat.setText("Longest game: " + shown(height) + " questions");
        averageStat.setText("Average game: "
                + (total == null || leaves == null || leaves == 0 ? "?" : String.format(Locale.ROOT, "%.2f", (double) total / leaves))
                + " questions");
        balancedStat.setText("A balanced tree would need at most: "
                + (leaves == null || leaves < 1 ? "?" : String.valueOf(ceilLog2(leaves))) + " questions");

        boolean playing = current != null;
        newGameButton.setEnabled(tree != null);
        yesButton.setEnabled(playing);
        noButton.setEnabled(playing);
        whyButton.setEnabled(lastGuess != null);
        forgetButton.setEnabled(tree != null);

        treeView.show(ask("root()", () -> tree.root()));
    }

    private static String shown(Integer value) {
        return value == null ? "?" : value.toString();
    }

    private static int ceilLog2(int n) {
        return n <= 1 ? 0 : 32 - Integer.numberOfLeadingZeros(n - 1);
    }

    // ---------- saving and loading ----------

    /** Writes preorder(), one element per line, unless the result would not load back. */
    private void save() {
        if (noTree()) {
            return;
        }
        failed = false;
        List<String> lines = ask("preorder()", () -> tree.preorder());
        if (lines == null) {
            if (!failed) {
                status.setText("Not saved: preorder() returned null.");
            }
            return;
        }
        String problem = formatProblem(lines);
        Integer size = ask("size()", () -> tree.size());
        if (problem == null && size != null && size != lines.size()) {
            problem = "preorder() returned " + lines.size() + " elements, but size() is " + size;
        }
        if (problem != null) {
            status.setText("Not saved, because the file would not load back: " + problem);
            return;
        }
        try {
            Files.write(FILE, lines, StandardCharsets.UTF_8);
            status.setText("Saved " + lines.size() + " lines to " + FILE.toAbsolutePath());
        } catch (IOException e) {
            status.setText("Could not write " + FILE + ": " + e.getMessage());
        }
    }

    /** Rebuilds the tree from animals.txt by calling splitLeaf in preorder. */
    private void load() {
        current = null;
        lastGuess = null;
        whyArea.setText("");
        List<String> lines = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                if (!line.trim().isEmpty()) {
                    lines.add(line.trim());
                }
            }
        } catch (IOException e) {
            fallback("Could not read " + FILE.toAbsolutePath());
            return;
        }
        String problem = formatProblem(lines);
        if (problem != null) {
            fallback(FILE + " is not a valid tree: " + problem);
            return;
        }
        if (!newTree(lines.get(0))) {
            endRound(IDLE);
            return;
        }
        try {
            BinaryNode<String> root = tree.root();
            if (root == null) {
                throw new LoadFailure("root() returned null");
            }
            build(root, lines, 0);
            status.setText("Loaded " + lines.size() + " lines from " + FILE.toAbsolutePath());
        } catch (LoadFailure e) {
            fallback("Loading " + FILE + " failed: " + e.getMessage());
            return;
        } catch (Throwable t) {
            fallback("Loading " + FILE + " failed: " + describe(t));
            return;
        }
        endRound(IDLE);
    }

    /** Gives node the subtree that starts at index i of the preorder list. */
    private void build(BinaryNode<String> node, List<String> lines, int i) {
        String element = lines.get(i);
        if (!isQuestion(element)) {
            return;
        }
        int left = i + 1;
        int right = end(lines, left);
        if (!tree.splitLeaf(node, element, lines.get(left), lines.get(right))) {
            throw new LoadFailure("splitLeaf returned false while splitting the leaf for \"" + element + "\"");
        }
        if (node.left == null || node.right == null) {
            throw new LoadFailure("after splitLeaf, \"" + element + "\" does not have two children");
        }
        build(node.left, lines, left);
        build(node.right, lines, right);
    }

    private void fallback(String why) {
        if (newTree(FALLBACK_ANIMAL)) {
            status.setText(why + ". Starting with one animal: " + FALLBACK_ANIMAL + ".");
        } else {
            status.setText(why + ". " + status.getText());
        }
        endRound(IDLE);
    }

    private static boolean isQuestion(String element) {
        return element.endsWith("?");
    }

    /** Why the list is not a preorder of questions and animals, or null if it is. */
    private static String formatProblem(List<String> lines) {
        if (lines.isEmpty()) {
            return "it is empty";
        }
        for (String line : lines) {
            if (line == null) {
                return "it contains null";
            }
        }
        int end = end(lines, 0);
        if (end < 0) {
            return "a question is missing an answer (the list ends too early)";
        }
        if (end < lines.size()) {
            return "there are extra lines after the last animal";
        }
        return null;
    }

    /** The index just past the subtree that starts at i, or -1 if the list ends too early. */
    private static int end(List<String> lines, int i) {
        if (i < 0 || i >= lines.size()) {
            return -1;
        }
        if (!isQuestion(lines.get(i))) {
            return i + 1;
        }
        return end(lines, end(lines, i + 1));
    }

    /** A problem found by the game itself while loading, shown without an exception name. */
    private static final class LoadFailure extends RuntimeException {
        private static final long serialVersionUID = 1L;

        LoadFailure(String message) {
            super(message);
        }
    }

    // ---------- drawing the tree ----------

    /**
     * Draws the tree from the node fields. A node reached twice (a broken link
     * that makes a cycle) is drawn once. An edge is red when the child's parent
     * field does not point back to the node above it.
     */
    private final class TreeView extends JPanel {

        private static final long serialVersionUID = 1L;
        private static final int GAP = 12;
        private static final int PAD = 8;
        private static final int BOX = 24;
        private static final int LEVEL = 64;
        private static final int TOP = 48;
        private static final int MARGIN = 16;
        private static final int MAX_NODES = 5000;

        private final Color questionColor = new Color(0xD6E6FA);
        private final Color animalColor = new Color(0xD8F0D2);
        private final Color brokenColor = new Color(0xC62828);

        private BinaryNode<String> root;
        private final Map<BinaryNode<String>, BinaryNode<String>> drawnUnder = new IdentityHashMap<>();
        private final Map<BinaryNode<String>, Integer> width = new IdentityHashMap<>();
        private final Map<BinaryNode<String>, Point> position = new IdentityHashMap<>();
        private int deepest;

        TreeView() {
            setBackground(Color.WHITE);
            setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        }

        void show(BinaryNode<String> newRoot) {
            root = newRoot;
            drawnUnder.clear();
            width.clear();
            position.clear();
            deepest = 0;
            if (root != null) {
                drawnUnder.put(root, null);
                collect(root, 0);
                FontMetrics fm = getFontMetrics(getFont());
                measure(root, fm);
                place(root, MARGIN, 0);
            }
            int w = root == null ? 0 : width.get(root) + 2 * MARGIN;
            setPreferredSize(new Dimension(w, TOP + (deepest + 1) * LEVEL));
            revalidate();
            repaint();
        }

        private void collect(BinaryNode<String> node, int depth) {
            deepest = Math.max(deepest, depth);
            for (BinaryNode<String> child : children(node)) {
                if (!drawnUnder.containsKey(child) && drawnUnder.size() < MAX_NODES) {
                    drawnUnder.put(child, node);
                    collect(child, depth + 1);
                }
            }
        }

        /** The children of node that are drawn under it, left first. */
        private List<BinaryNode<String>> kids(BinaryNode<String> node) {
            List<BinaryNode<String>> list = new ArrayList<>(2);
            for (BinaryNode<String> child : children(node)) {
                if (drawnUnder.get(child) == node && child != root) {
                    list.add(child);
                }
            }
            return list;
        }

        private List<BinaryNode<String>> children(BinaryNode<String> node) {
            List<BinaryNode<String>> list = new ArrayList<>(2);
            if (node.left != null) {
                list.add(node.left);
            }
            if (node.right != null && node.right != node.left) {
                list.add(node.right);
            }
            return list;
        }

        private int measure(BinaryNode<String> node, FontMetrics fm) {
            int own = fm.stringWidth(String.valueOf(node.element)) + 2 * PAD;
            int below = 0;
            for (BinaryNode<String> kid : kids(node)) {
                below += (below == 0 ? 0 : GAP) + measure(kid, fm);
            }
            int w = Math.max(own, below);
            width.put(node, w);
            return w;
        }

        private void place(BinaryNode<String> node, int x, int depth) {
            int w = width.get(node);
            position.put(node, new Point(x + w / 2, TOP + depth * LEVEL));
            List<BinaryNode<String>> kids = kids(node);
            int below = -GAP;
            for (BinaryNode<String> kid : kids) {
                below += GAP + width.get(kid);
            }
            int start = x + (w - below) / 2;
            for (BinaryNode<String> kid : kids) {
                place(kid, start, depth + 1);
                start += width.get(kid) + GAP;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            FontMetrics fm = g2.getFontMetrics();

            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Blue: question    Green: animal    Left edge = yes, right edge = no"
                    + "    Red edge: the child's parent field is wrong", MARGIN, 18);
            if (root == null) {
                g2.drawString("No tree to draw.", MARGIN, TOP);
                return;
            }
            if (root.parent != null) {
                g2.setColor(brokenColor);
                g2.drawString("The root's parent field is not null.", MARGIN, 34);
            }

            for (Map.Entry<BinaryNode<String>, Point> entry : position.entrySet()) {
                BinaryNode<String> node = entry.getKey();
                Point from = entry.getValue();
                for (BinaryNode<String> kid : kids(node)) {
                    Point to = position.get(kid);
                    boolean linked = kid.parent == node;
                    g2.setColor(linked ? Color.GRAY : brokenColor);
                    g2.setStroke(new BasicStroke(linked ? 1f : 2f));
                    g2.drawLine(from.x, from.y + BOX / 2, to.x, to.y - BOX / 2);
                    String label = kid == node.left ? "yes" : "no";
                    int lx = (from.x + 2 * to.x) / 3 + (kid == node.left ? -fm.stringWidth(label) - 4 : 4);
                    g2.setColor(Color.GRAY);
                    g2.drawString(label, lx, (from.y + 2 * to.y) / 3);
                }
            }

            for (Map.Entry<BinaryNode<String>, Point> entry : position.entrySet()) {
                BinaryNode<String> node = entry.getKey();
                Point p = entry.getValue();
                String text = String.valueOf(node.element);
                int w = fm.stringWidth(text) + 2 * PAD;
                int x = p.x - w / 2;
                int y = p.y - BOX / 2;
                boolean leaf = node.left == null && node.right == null;
                g2.setColor(leaf ? animalColor : questionColor);
                g2.fillRoundRect(x, y, w, BOX, 10, 10);
                if (node == current) {
                    g2.setColor(new Color(0xEF6C00));
                    g2.setStroke(new BasicStroke(3f));
                } else if (node == lastGuess) {
                    g2.setColor(new Color(0x6A1B9A));
                    g2.setStroke(new BasicStroke(3f));
                } else {
                    g2.setColor(Color.GRAY);
                    g2.setStroke(new BasicStroke(1f));
                }
                g2.drawRoundRect(x, y, w, BOX, 10, 10);
                g2.setColor(Color.BLACK);
                g2.drawString(text, x + PAD, p.y + fm.getAscent() / 2 - 1);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AnimalGuesserApp().setVisible(true));
    }
}
