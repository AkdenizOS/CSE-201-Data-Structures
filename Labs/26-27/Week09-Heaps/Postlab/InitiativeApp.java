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
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * CSE201 Post-Lab 9 - the Initiative battle game. Provided and complete.
 * Do not modify or submit this file.
 *
 * Compile it together with your deliverable: javac *.java, then java InitiativeApp.
 *
 * The turn order is an AdaptableHeapPQ<Integer, Unit>: the key is the tick of
 * a unit's next turn. Only the calls in TODO.md's "How the Game Uses Your
 * Queue" table are made. Every call into AdaptableHeapPQ is wrapped, so an
 * exception from your code appears in the status bar and stops the battle
 * instead of crashing the window.
 */
public class InitiativeApp extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color HERO = new Color(205, 225, 250);
    private static final Color ENEMY = new Color(250, 215, 210);
    private static final Color ACTING = new Color(230, 140, 20);
    private static final Color SELECTED = new Color(30, 90, 200);
    private static final Color WARNING = new Color(170, 30, 30);
    private static final int MAX_ENEMY_TURNS = 200;   // in a row; only a broken queue gets this far

    private final JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
    private final JPanel heroPanel = new JPanel(new GridLayout(0, 1, 0, 6));
    private final JPanel enemyPanel = new JPanel(new GridLayout(0, 1, 0, 6));
    private final JLabel turnLabel = new JLabel(" ");
    private final JButton attackButton = new JButton("Attack");
    private final JButton hasteButton = new JButton("Haste ally");
    private final JButton slowButton = new JButton("Slow enemy");
    private final JTextArea log = new JTextArea(8, 60);
    private final HeapView heapView = new HeapView();
    private final JLabel heapCheck = new JLabel(" ");
    private final JLabel status = new JLabel(" ");

    private AdaptableHeapPQ<Integer, Unit> queue;
    private final List<Unit> units = new ArrayList<>();
    private Unit actor;      // the hero whose turn it is, or null
    private Unit selected;   // the unit card the player clicked last
    private int now;         // the current tick
    private long counter;    // the game's own tie-break counter, for the turn-order bar
    private int summoned;    // Slimes the Ogre has summoned in this battle
    private boolean over;    // the battle has ended, or stopped on an error
    private boolean failed;  // the last call into AdaptableHeapPQ threw

    public InitiativeApp() {
        super("Initiative - CSE201 Post-Lab 9");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        bar.setBorder(BorderFactory.createTitledBorder("Turn order (earliest first)"));

        heroPanel.setBorder(BorderFactory.createTitledBorder("Heroes"));
        enemyPanel.setBorder(BorderFactory.createTitledBorder("Enemies"));
        JPanel sides = new JPanel(new GridLayout(1, 2, 8, 0));
        sides.add(heroPanel);
        sides.add(enemyPanel);

        attackButton.addActionListener(e -> heroAttack());
        hasteButton.addActionListener(e -> haste());
        slowButton.addActionListener(e -> slow());
        turnLabel.setFont(turnLabel.getFont().deriveFont(Font.BOLD, 14f));
        turnLabel.setPreferredSize(new Dimension(150, 24));   // fixed, so the buttons do not shift between turns
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.add(turnLabel);
        actions.add(attackButton);
        actions.add(hasteButton);
        actions.add(slowButton);
        actions.add(new JLabel("  Click a unit card to choose the target."));

        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.add(sides, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);

        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel heapTab = new JPanel(new BorderLayout());
        heapCheck.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        heapTab.add(heapView, BorderLayout.CENTER);
        heapTab.add(heapCheck, BorderLayout.SOUTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Battle log", new JScrollPane(log));
        tabs.addTab("Heap view", heapTab);
        tabs.setPreferredSize(new Dimension(900, 300));

        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        center.add(top, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(bar, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setJMenuBar(menus());

        setSize(1000, 760);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
        startBattle("Tutorial", Battles.tutorial());
    }

    private JMenuBar menus() {
        JMenuBar menuBar = new JMenuBar();
        JMenu battle = new JMenu("Battle");
        JMenuItem tutorial = new JMenuItem("Tutorial: Knight and Rogue against two Slimes");
        tutorial.addActionListener(e -> startBattle("Tutorial", Battles.tutorial()));
        JMenuItem ogre = new JMenuItem("The Ogre fight");
        ogre.addActionListener(e -> startBattle("The Ogre fight", Battles.ogreFight()));
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        battle.add(tutorial);
        battle.add(ogre);
        battle.addSeparator();
        battle.add(exit);
        menuBar.add(battle);
        return menuBar;
    }

    // ---------- calls into AdaptableHeapPQ ----------

    private interface Call<R> {
        R run();
    }

    /** Runs one call into the student's queue. An exception stops the battle and is shown in the status bar. */
    private <R> R ask(String what, Call<R> call) {
        if (queue == null) {
            stop("There is no queue: new AdaptableHeapPQ() failed. Write the constructors first.");
            return null;
        }
        try {
            return call.run();
        } catch (Throwable t) {
            stop("AdaptableHeapPQ." + what + " failed: " + describe(t));
            return null;
        }
    }

    private static String describe(Throwable t) {
        String message = t.getMessage();
        return t.getClass().getSimpleName() + (message == null ? "" : ": " + message);
    }

    /** Ends the battle on an error. */
    private void stop(String message) {
        failed = true;
        over = true;
        actor = null;
        status.setForeground(WARNING);
        status.setText(message);
        say("The battle stops: " + message);
    }

    private void say(String line) {
        log.append(line + "\n");
        log.setCaretPosition(log.getDocument().getLength());
    }

    private void info(String message) {
        status.setForeground(Color.DARK_GRAY);
        status.setText(message);
    }

    /** insert(key, u): keeps the returned entry in u and takes a ticket for the turn-order bar. */
    private void enter(Unit u, int key) {
        Entry<Integer, Unit> e = ask("insert(" + key + ", " + u + ")", () -> queue.insert(key, u));
        if (failed) {
            return;
        }
        if (e == null) {
            stop("insert(" + key + ", " + u + ") returned null instead of the new entry");
            return;
        }
        u.entry = e;
        u.ticket = ++counter;
    }

    /** replaceKey(u's entry, key), and a new ticket: the queue gives the entry a new seq too. */
    private void rekey(Unit u, int key) {
        ask("replaceKey(entry of " + u + ", " + key + ")", () -> queue.replaceKey(u.entry, key));
        if (!failed) {
            u.ticket = ++counter;
        }
    }

    // ---------- the battle ----------

    private void startBattle(String name, List<Unit> roster) {
        units.clear();
        units.addAll(roster);
        actor = null;
        selected = null;
        now = 0;
        counter = 0;
        summoned = 0;
        over = false;
        failed = false;
        log.setText("");
        say("=== " + name + " ===");
        try {
            queue = new AdaptableHeapPQ<>();
        } catch (Throwable t) {
            queue = null;
            stop("new AdaptableHeapPQ() failed: " + describe(t));
        }
        for (Unit u : units) {
            if (failed) {
                break;
            }
            enter(u, u.delay);
        }
        if (!failed) {
            info(name + " begins. Every unit waits for the tick of its first turn: its delay.");
            advance();
        }
        refresh();
    }

    /** Runs turns until a hero has to act, the battle ends, or something fails. */
    private void advance() {
        actor = null;
        int enemyTurns = 0;
        while (!over && !battleEnded()) {
            if (enemyTurns++ > MAX_ENEMY_TURNS) {
                stop(MAX_ENEMY_TURNS + " enemy turns in a row: removeMin() never lets a hero act");
                return;
            }
            List<Unit> order = barOrder();
            Unit expected = order.isEmpty() ? null : order.get(0);
            Entry<Integer, Unit> e = ask("removeMin()", () -> queue.removeMin());
            if (failed) {
                return;
            }
            if (e == null) {
                stop("removeMin() returned null, but " + order.size() + " units are still waiting");
                return;
            }
            Unit u = e.getValue();
            Integer key = e.getKey();
            if (u == null || key == null) {
                stop("removeMin() returned an entry with a null key or value");
                return;
            }
            if (!u.isAlive()) {
                say("[t=" + key + "] " + u + " was knocked out, but removeMin() returned it: remove(entry) did not take it"
                        + " out of the queue. Its turn is skipped.");
                continue;
            }
            if (expected != null && u != expected) {
                say("[t=" + key + "] Warning: removeMin() returned " + u + ", but the turn-order bar says "
                        + expected + " (t=" + keyOf(expected) + ") is next.");
            }
            now = key;
            u.entry = null;   // it acts now, so it is not in the queue
            u.turns++;
            if (u.hero) {
                actor = u;
                if (selected == null || !selected.isAlive() || selected == actor) {
                    selected = firstLiving(false);
                }
                info(u + "'s turn at tick " + now + ". Choose an action.");
                return;
            }
            enemyTurn(u);
            if (failed) {
                return;
            }
            enter(u, now + u.delay);
        }
    }

    /** Victory or defeat; also ends the battle. */
    private boolean battleEnded() {
        if (over) {
            return true;
        }
        if (firstLiving(false) == null) {
            over = true;
            say("[t=" + now + "] Victory! Every enemy is knocked out.");
            info("Victory at tick " + now + ". Start another battle from the Battle menu.");
        } else if (firstLiving(true) == null) {
            over = true;
            say("[t=" + now + "] Defeat. Every hero is knocked out.");
            info("Defeat at tick " + now + ". Try Haste and Slow, or start again from the Battle menu.");
        }
        return over;
    }

    /** The fixed enemy rule: the Ogre summons on its 2nd turn and every 3rd turn after, while fewer than 3 enemies stand; otherwise attack. */
    private void enemyTurn(Unit u) {
        if (u.name.equals("Ogre") && u.turns % 3 == 2 && livingEnemies() < 3) {
            Unit slime = Battles.slime("Slime " + (char) ('C' + summoned++));
            units.add(slime);
            say("[t=" + now + "] Ogre summons " + slime + ", who acts at tick " + (now + Battles.SUMMON_DELAY) + ".");
            enter(slime, now + Battles.SUMMON_DELAY);
            return;
        }
        // attack the living hero with the lowest HP; ties go to the hero listed first
        Unit target = null;
        for (Unit h : units) {
            if (h.hero && h.isAlive() && (target == null || h.hp < target.hp)) {
                target = h;
            }
        }
        attack(u, target);
    }

    private void attack(Unit attacker, Unit target) {
        target.hp = Math.max(0, target.hp - attacker.attack);
        say("[t=" + now + "] " + attacker + " attacks " + target + " for " + attacker.attack + ": "
                + target.hp + "/" + target.maxHp + " HP left.");
        if (!target.isAlive()) {
            say("[t=" + now + "] " + target + " is knocked out and leaves the turn order.");
            Entry<Integer, Unit> e = target.entry;
            target.entry = null;
            if (e != null) {
                Unit removed = ask("remove(entry of " + target + ")", () -> queue.remove(e));
                if (!failed && removed != target) {
                    say("[t=" + now + "] Warning: remove(entry of " + target + ") returned " + removed + ", not " + target + ".");
                }
            }
        }
    }

    // ---------- hero actions ----------

    private boolean heroTurn() {
        if (actor == null) {
            info(over ? "The battle is over. Start another one from the Battle menu." : "It is not a hero's turn.");
            return false;
        }
        return true;
    }

    private void heroAttack() {
        if (!heroTurn()) {
            return;
        }
        if (selected == null || selected.hero || !selected.isAlive()) {
            info("Click a living enemy first, then Attack.");
            return;
        }
        attack(actor, selected);
        endHeroTurn();
    }

    private void haste() {
        if (!heroTurn()) {
            return;
        }
        if (selected == null || !selected.hero || selected == actor || !selected.isAlive() || selected.entry == null) {
            info("Click a waiting ally first: Haste halves the wait of another hero.");
            return;
        }
        Unit ally = selected;
        int key = keyOf(ally);
        int newKey = now + (key - now) / 2;
        say("[t=" + now + "] " + actor + " casts Haste on " + ally + ": its turn moves from tick " + key + " to " + newKey + ".");
        rekey(ally, newKey);
        endHeroTurn();
    }

    private void slow() {
        if (!heroTurn()) {
            return;
        }
        if (selected == null || selected.hero || !selected.isAlive() || selected.entry == null) {
            info("Click a living enemy first: Slow makes it wait 6 ticks longer.");
            return;
        }
        Unit enemy = selected;
        int key = keyOf(enemy);
        say("[t=" + now + "] " + actor + " casts Slow on " + enemy + ": its turn moves from tick " + key + " to " + (key + 6) + ".");
        rekey(enemy, key + 6);
        endHeroTurn();
    }

    /** The hero has acted: it waits for its next turn, then the battle goes on. */
    private void endHeroTurn() {
        Unit hero = actor;
        actor = null;
        if (!failed) {
            enter(hero, now + hero.delay);
        }
        if (!failed) {
            advance();
        }
        refresh();
    }

    // ---------- helpers ----------

    private static int keyOf(Unit u) {
        Integer k = u.entry == null ? null : u.entry.getKey();
        return k == null ? Integer.MAX_VALUE : k;
    }

    /** The first living hero (or enemy) in roster order, or null. */
    private Unit firstLiving(boolean hero) {
        for (Unit u : units) {
            if (u.hero == hero && u.isAlive()) {
                return u;
            }
        }
        return null;
    }

    private int livingEnemies() {
        int n = 0;
        for (Unit u : units) {
            if (!u.hero && u.isAlive()) {
                n++;
            }
        }
        return n;
    }

    /** The waiting units, sorted by the game itself: by key, then by its own ticket. It never asks the queue. */
    private List<Unit> barOrder() {
        List<Unit> waiting = new ArrayList<>();
        for (Unit u : units) {
            if (u.isAlive() && u.entry != null) {
                waiting.add(u);
            }
        }
        waiting.sort(Comparator.comparingInt(InitiativeApp::keyOf).thenComparingLong(u -> u.ticket));
        return waiting;
    }

    // ---------- the window ----------

    private void refresh() {
        bar.removeAll();
        JLabel clock = new JLabel("Tick " + now + "   ");
        clock.setFont(clock.getFont().deriveFont(Font.BOLD));
        bar.add(clock);
        List<Unit> order = barOrder();
        for (int i = 0; i < order.size(); i++) {
            Unit u = order.get(i);
            JLabel chip = new JLabel((i == 0 ? "NEXT  " : "") + u + "  t=" + keyOf(u));
            chip.setOpaque(true);
            chip.setBackground(u.hero ? HERO : ENEMY);
            chip.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            if (i == 0) {
                chip.setFont(chip.getFont().deriveFont(Font.BOLD));
            }
            bar.add(chip);
        }

        heroPanel.removeAll();
        enemyPanel.removeAll();
        for (Unit u : units) {
            (u.hero ? heroPanel : enemyPanel).add(card(u));
        }

        boolean canAct = actor != null && !over;
        attackButton.setEnabled(canAct);
        hasteButton.setEnabled(canAct);
        slowButton.setEnabled(canAct);
        turnLabel.setText(canAct ? actor + "'s turn:" : over ? "Battle over" : " ");

        refreshHeap();
        bar.revalidate();
        bar.repaint();
        heroPanel.revalidate();
        heroPanel.repaint();
        enemyPanel.revalidate();
        enemyPanel.repaint();
    }

    /** A unit card: name, HP bar and the tick of its next turn. Clicking it selects the unit. */
    private JPanel card(Unit u) {
        JPanel card = new JPanel(new BorderLayout(8, 0));
        card.setBackground(u.isAlive() ? (u.hero ? HERO : ENEMY) : Color.LIGHT_GRAY);
        Color edge = u == actor ? ACTING : u == selected ? SELECTED : card.getBackground();
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(edge, 3),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        JLabel name = new JLabel(u.name);
        name.setFont(name.getFont().deriveFont(Font.BOLD, 14f));
        name.setPreferredSize(new Dimension(80, 20));
        JProgressBar hp = new JProgressBar(0, u.maxHp);
        hp.setValue(u.hp);
        hp.setStringPainted(true);
        hp.setString(u.hp + "/" + u.maxHp + " HP");
        String when = !u.isAlive() ? "knocked out" : u == actor ? "acting now" : u.entry == null ? "-" : "next: t=" + keyOf(u);
        JLabel next = new JLabel(when + "   (atk " + u.attack + ", delay " + u.delay + ")");
        next.setPreferredSize(new Dimension(220, 20));
        card.add(name, BorderLayout.WEST);
        card.add(hp, BorderLayout.CENTER);
        card.add(next, BorderLayout.EAST);
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selected = u;
                refresh();
            }
        });
        return card;
    }

    /** Reads the heap through keysInArrayOrder, valuesInArrayOrder and indexOf, and checks what it can see. */
    private void refreshHeap() {
        heapView.display(null, null, -1);
        heapCheck.setText(" ");
        if (queue == null) {
            return;
        }
        List<Integer> keys;
        List<Unit> values;
        try {
            keys = queue.keysInArrayOrder();
            values = queue.valuesInArrayOrder();
        } catch (Throwable t) {
            problem("The heap view could not be drawn: " + describe(t));
            return;
        }
        if (keys == null || values == null || keys.size() != values.size()) {
            problem("keysInArrayOrder() and valuesInArrayOrder() must return two lists of the same length");
            return;
        }
        int highlight = -1;
        String issue = null;
        for (int i = 1; i < keys.size() && issue == null; i++) {
            Integer parent = keys.get((i - 1) / 2);
            if (parent != null && keys.get(i) != null && parent > keys.get(i)) {
                issue = "Heap order broken: " + values.get(i) + " (t=" + keys.get(i) + ") at index " + i
                        + " is below " + values.get((i - 1) / 2) + " (t=" + parent + ")";
            }
        }
        try {
            for (Unit u : units) {
                if (u.entry == null || !u.isAlive()) {
                    continue;
                }
                int index = queue.indexOf(u.entry);
                int actual = -1;
                for (int i = 0; i < values.size(); i++) {
                    if (values.get(i) == u) {
                        actual = i;
                    }
                }
                if (issue == null && index != actual) {
                    issue = "indexOf(entry of " + u + ") is " + index + ", but " + u + " is at index " + actual
                            + " of the heap: some swap did not update both indices";
                }
                if (u == selected) {
                    highlight = index;
                }
            }
        } catch (Throwable t) {
            issue = "indexOf failed: " + describe(t);
        }
        heapView.display(keys, values, highlight);
        if (issue != null) {
            problem(issue);
        } else {
            heapCheck.setForeground(Color.DARK_GRAY);
            heapCheck.setText(keys.size() + " entries. Every parent's tick is at most its children's, and indexOf agrees with"
                    + " every position. The selected unit is outlined.");
        }
    }

    private void problem(String message) {
        heapCheck.setForeground(WARNING);
        heapCheck.setText(message);
    }

    /** The heap's array drawn as a tree: each node shows its index, its unit and its key. */
    private static final class HeapView extends JPanel {

        private static final long serialVersionUID = 1L;

        private List<Integer> keys;
        private List<Unit> values;
        private int highlight = -1;

        HeapView() {
            setBackground(Color.WHITE);
        }

        void display(List<Integer> keys, List<Unit> values, int highlight) {
            this.keys = keys;
            this.values = values;
            this.highlight = highlight;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (keys == null || keys.isEmpty()) {
                g.setColor(Color.GRAY);
                g.drawString(keys == null ? "No heap to draw." : "The heap is empty.", 20, 30);
                return;
            }
            int n = keys.size();
            int w = 96;
            int h = 38;
            for (int i = 1; i < n; i++) {
                int p = (i - 1) / 2;
                g.setColor(Color.GRAY);
                g.drawLine(x(i), y(i), x(p), y(p));
            }
            FontMetrics fm = g.getFontMetrics();
            for (int i = 0; i < n; i++) {
                Unit u = values.get(i);
                int left = x(i) - w / 2;
                int top = y(i) - h / 2;
                g.setColor(u == null ? Color.WHITE : u.hero ? HERO : ENEMY);
                g.fillRoundRect(left, top, w, h, 12, 12);
                g.setColor(i == highlight ? SELECTED : Color.DARK_GRAY);
                g.setStroke(new BasicStroke(i == highlight ? 3f : 1f));
                g.drawRoundRect(left, top, w, h, 12, 12);
                g.setStroke(new BasicStroke(1f));
                g.setColor(Color.BLACK);
                String line1 = "[" + i + "] " + u;
                String line2 = "t=" + keys.get(i);
                g.drawString(line1, x(i) - fm.stringWidth(line1) / 2, y(i) - 3);
                g.drawString(line2, x(i) - fm.stringWidth(line2) / 2, y(i) + fm.getAscent());
            }
        }

        private static int depth(int i) {
            return 31 - Integer.numberOfLeadingZeros(i + 1);
        }

        private int x(int i) {
            int d = depth(i);
            int slots = 1 << d;
            int pos = i + 1 - slots;
            return (int) ((pos + 0.5) * getWidth() / slots);
        }

        private int y(int i) {
            return 36 + depth(i) * 62;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InitiativeApp().setVisible(true));
    }
}
