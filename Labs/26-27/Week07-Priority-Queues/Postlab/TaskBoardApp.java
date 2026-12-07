import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

/**
 * CSE201 Post-Lab 7 - the TaskBoard to-do list. Provided and complete.
 * Do not modify or submit this file.
 *
 * Compile it together with your deliverable: javac *.java, then java TaskBoardApp.
 *
 * The board shows exactly what toList() returns, in that order, and marks the
 * first row as "Next up". Each row keeps the entry the queue handed out;
 * Complete, Delete and Edit give that entry back to the queue. Only the
 * methods in TODO.md's "How the App Uses Your Queue" table are called.
 *
 * Every call into SortedPriorityQueue is wrapped, so an exception from your
 * code appears in the status bar instead of crashing the window.
 */
public class TaskBoardApp extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String FILE = "tasks.txt";
    private static final String[] URGENCY = {"1 - Critical", "2 - High", "3 - Normal", "4 - Low", "5 - Someday"};
    private static final int MAX_DAY = 365;
    private static final Color NEXT_UP = new Color(255, 243, 196);
    private static final Color WARNING = new Color(170, 30, 30);

    private final JTextField titleField = new JTextField(20);
    private final JComboBox<String> urgencyBox = new JComboBox<>(URGENCY);
    private final JSpinner daySpinner = new JSpinner(new SpinnerNumberModel(0, 0, MAX_DAY, 1));
    private final DefaultListModel<Task> rows = new DefaultListModel<>();
    private final JList<Task> list = new JList<>(rows);
    private final JLabel summary = new JLabel(" ");
    private final JLabel status = new JLabel(" ");

    private SortedPriorityQueue<TaskKey, String> queue;
    private boolean failed;   // set when the last call into SortedPriorityQueue threw

    public TaskBoardApp() {
        super("TaskBoard - CSE201 Post-Lab 7");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Add task"));
        urgencyBox.setSelectedIndex(2);
        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addTask());
        titleField.addActionListener(e -> addTask());
        form.add(new JLabel("Title"));
        form.add(titleField);
        form.add(new JLabel("Urgency"));
        form.add(urgencyBox);
        form.add(new JLabel("Due in"));
        form.add(daySpinner);
        form.add(new JLabel("days"));
        form.add(addButton);

        list.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new RowRenderer());
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editTask();
                }
            }
        });
        JPanel center = new JPanel(new BorderLayout(0, 4));
        center.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 4));
        center.add(new JScrollPane(list), BorderLayout.CENTER);
        center.add(summary, BorderLayout.SOUTH);

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 6));
        buttons.add(button("Do next", this::doNext));
        buttons.add(button("Complete", () -> removeSelected("Completed")));
        buttons.add(button("Delete", () -> removeSelected("Deleted")));
        buttons.add(button("Edit...", this::editTask));
        JPanel side = new JPanel(new BorderLayout());
        side.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 8));
        side.add(buttons, BorderLayout.NORTH);

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(form, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
        add(status, BorderLayout.SOUTH);
        setJMenuBar(menus());

        setSize(860, 520);
        setMinimumSize(new Dimension(640, 360));
        setLocationRelativeTo(null);
        newBoard();
    }

    private static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    private JMenuBar menus() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem newItem = new JMenuItem("New board");
        newItem.addActionListener(e -> newBoard());
        JMenuItem save = new JMenuItem("Save");
        save.addActionListener(e -> save());
        JMenuItem load = new JMenuItem("Load");
        load.addActionListener(e -> load());
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        file.add(newItem);
        file.add(save);
        file.add(load);
        file.addSeparator();
        file.add(exit);
        bar.add(file);
        return bar;
    }

    // ---------- calls into SortedPriorityQueue ----------

    private interface Call<R> {
        R run();
    }

    /** Runs one call into the student's queue; an exception is shown in the status bar. */
    private <R> R ask(String what, Call<R> call) {
        if (queue == null) {
            failed = true;
            status.setText("There is no queue: new SortedPriorityQueue() failed. Write the constructors first.");
            return null;
        }
        try {
            return call.run();
        } catch (Throwable t) {
            failed = true;
            status.setText("SortedPriorityQueue." + what + " failed: " + describe(t));
            return null;
        }
    }

    private static String describe(Throwable t) {
        String message = t.getMessage();
        return t.getClass().getSimpleName() + (message == null ? "" : ": " + message);
    }

    /** A new, empty queue in the keys' natural order, or null when the constructor throws. */
    private SortedPriorityQueue<TaskKey, String> createQueue() {
        try {
            return new SortedPriorityQueue<>();
        } catch (Throwable t) {
            status.setText("new SortedPriorityQueue() failed: " + describe(t));
            return null;
        }
    }

    // ---------- actions ----------

    private void newBoard() {
        failed = false;
        queue = createQueue();
        if (queue != null) {
            status.setText("New board. Add a task, or use File > Load.");
        }
        refresh(null);
    }

    private void addTask() {
        String title = clean(titleField.getText());
        if (title.isEmpty()) {
            status.setText("Type a title first");
            return;
        }
        TaskKey key = new TaskKey(urgencyBox.getSelectedIndex() + 1, (Integer) daySpinner.getValue());
        failed = false;
        Entry<TaskKey, String> e = ask("insert(" + key + ", \"" + title + "\")", () -> queue.insert(key, title));
        if (!failed) {
            status.setText(e == null ? "insert returned null instead of the new entry" : "Added \"" + title + "\"");
            titleField.setText("");
        }
        refresh(e);
    }

    private void doNext() {
        failed = false;
        Entry<TaskKey, String> e = ask("removeMin()", () -> queue.removeMin());
        if (!failed) {
            status.setText(e == null ? "Nothing to do: the board is empty" : "Done: \"" + e.getValue() + "\"");
        }
        refresh(null);
    }

    private void removeSelected(String verb) {
        Task t = list.getSelectedValue();
        if (t == null) {
            status.setText("Select a task first");
            return;
        }
        failed = false;
        String title = t.title();
        String value = ask("remove(entry of \"" + title + "\")", () -> queue.remove(t.entry()));
        if (!failed) {
            status.setText(verb + " \"" + value + "\"");
        }
        refresh(null);
    }

    private void editTask() {
        Task t = list.getSelectedValue();
        if (t == null) {
            status.setText("Select a task first");
            return;
        }
        TaskKey oldKey = t.key();
        String oldTitle = t.title();
        JTextField title = new JTextField(oldTitle, 20);
        JComboBox<String> urgency = new JComboBox<>(URGENCY);
        urgency.setSelectedIndex(Math.max(0, Math.min(URGENCY.length - 1, oldKey.urgency() - 1)));
        JSpinner day = new JSpinner(new SpinnerNumberModel(Math.max(0, Math.min(MAX_DAY, oldKey.dueDay())), 0, MAX_DAY, 1));
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Title"));
        panel.add(title);
        panel.add(new JLabel("Urgency"));
        panel.add(urgency);
        panel.add(new JLabel("Due in (days)"));
        panel.add(day);
        int answer = JOptionPane.showConfirmDialog(this, panel, "Edit task", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        TaskKey newKey = new TaskKey(urgency.getSelectedIndex() + 1, (Integer) day.getValue());
        String newTitle = clean(title.getText());
        if (newTitle.isEmpty()) {
            status.setText("A task needs a title; nothing was changed");
            return;
        }
        failed = false;
        List<String> changes = new ArrayList<>();
        if (!newKey.equals(oldKey)) {
            ask("replaceKey(entry of \"" + oldTitle + "\", " + newKey + ")", () -> queue.replaceKey(t.entry(), newKey));
            changes.add("urgency and due day");
        }
        if (!failed && !newTitle.equals(oldTitle)) {
            ask("replaceValue(entry of \"" + oldTitle + "\", \"" + newTitle + "\")",
                    () -> queue.replaceValue(t.entry(), newTitle));
            changes.add("title");
        }
        if (!failed) {
            status.setText(changes.isEmpty() ? "Nothing changed"
                    : "Changed the " + String.join(" and the ", changes) + " of \"" + newTitle + "\"");
        }
        refresh(t.entry());
    }

    /** One line of text, with no tabs: tasks.txt separates its columns with tabs. */
    private static String clean(String s) {
        return s.replaceAll("[\\t\\r\\n]+", " ").trim();
    }

    // ---------- the board ----------

    /** Shows toList() and selects the row holding select, or the row that was selected before. */
    private void refresh(Entry<TaskKey, String> select) {
        Task before = list.getSelectedValue();
        Entry<TaskKey, String> keep = select != null ? select : before == null ? null : before.entry();
        rows.clear();
        summary.setText(" ");
        if (queue == null) {
            return;
        }
        // An error from the action that came before is already in the status bar: do not overwrite it.
        List<Entry<TaskKey, String>> entries;
        try {
            entries = queue.toList();
        } catch (Throwable t) {
            if (!failed) {
                status.setText("SortedPriorityQueue.toList() failed: " + describe(t));
            }
            return;
        }
        if (entries == null) {
            if (!failed) {
                status.setText("toList() returned null instead of a list");
            }
            return;
        }
        String problem = null;
        TaskKey previous = null;
        for (Entry<TaskKey, String> e : entries) {
            if (e == null || e.getKey() == null) {
                problem = problem != null ? problem : "toList() contains a null entry or an entry with a null key";
                continue;
            }
            if (previous != null && previous.compareTo(e.getKey()) > 0 && problem == null) {
                problem = "Out of order: \"" + e.getValue() + "\" is more pressing than the task above it";
            }
            previous = e.getKey();
            rows.addElement(new Task(e));
        }
        if (problem != null) {
            summary.setForeground(WARNING);
            summary.setText(problem);
        } else {
            summary.setForeground(Color.DARK_GRAY);
            summary.setText(rows.size() == 1 ? "1 task" : rows.size() + " tasks");
        }
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).entry() == keep) {
                list.setSelectedIndex(i);
                list.ensureIndexIsVisible(i);
                break;
            }
        }
    }

    /** Draws a row: urgency, due day and title; the first row is "Next up". */
    private static final class RowRenderer extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean selected, boolean focused) {
            Task t = (Task) value;
            TaskKey k = t.key();
            String urgency = k.urgency() >= 1 && k.urgency() <= URGENCY.length
                    ? URGENCY[k.urgency() - 1].substring(4) : "urgency " + k.urgency();
            String due = k.dueDay() == 0 ? "due today" : k.dueDay() == 1 ? "due tomorrow" : "due in " + k.dueDay() + " days";
            String text = String.format(" %-8s %-9s %-16s %s", index == 0 ? "NEXT UP" : "", urgency, due, t.title());
            super.getListCellRendererComponent(list, text, index, selected, focused);
            setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
            if (index == 0) {
                setFont(getFont().deriveFont(Font.BOLD));
                if (!selected) {
                    setBackground(NEXT_UP);
                }
            }
            return this;
        }
    }

    // ---------- tasks.txt ----------

    /** Writes the board in toList() order: one task per line, urgency, due day and title separated by tabs. */
    private void save() {
        failed = false;
        List<Entry<TaskKey, String>> entries = ask("toList()", () -> queue.toList());
        if (failed) {
            return;
        }
        if (entries == null) {
            status.setText("toList() returned null; nothing was saved");
            return;
        }
        List<String> lines = new ArrayList<>();
        lines.add("# TaskBoard tasks: urgency<TAB>due day<TAB>title");
        for (Entry<TaskKey, String> e : entries) {
            if (e != null && e.getKey() != null) {
                lines.add(e.getKey().urgency() + "\t" + e.getKey().dueDay() + "\t" + clean(String.valueOf(e.getValue())));
            }
        }
        Path path = Paths.get(FILE);
        try {
            Files.write(path, lines, StandardCharsets.UTF_8);
            status.setText("Saved " + (lines.size() - 1) + " tasks to " + path.toAbsolutePath());
        } catch (IOException ex) {
            status.setText("Could not save " + FILE + ": " + describe(ex));
        }
    }

    /** Replaces the board with the tasks in tasks.txt, inserted in the order they appear. */
    private void load() {
        Path path = Paths.get(FILE);
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (NoSuchFileException ex) {
            status.setText(FILE + " was not found in " + path.toAbsolutePath().getParent());
            return;
        } catch (IOException ex) {
            status.setText("Could not read " + FILE + ": " + describe(ex));
            return;
        }
        queue = createQueue();
        if (queue == null) {
            refresh(null);
            return;
        }
        int loaded = 0;
        int skipped = 0;
        failed = false;
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("\t", 3);
            TaskKey key;
            try {
                key = new TaskKey(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
            } catch (RuntimeException ex) {
                skipped++;
                continue;
            }
            String title = parts.length > 2 ? clean(parts[2]) : "";
            if (title.isEmpty()) {
                skipped++;
                continue;
            }
            ask("insert(" + key + ", \"" + title + "\")", () -> queue.insert(key, title));
            if (failed) {
                break;   // the status bar shows what went wrong
            }
            loaded++;
        }
        if (!failed) {
            status.setText("Loaded " + loaded + " tasks from " + FILE + (skipped == 0 ? "" : "; skipped " + skipped + " unreadable lines"));
        }
        refresh(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TaskBoardApp().setVisible(true));
    }
}
