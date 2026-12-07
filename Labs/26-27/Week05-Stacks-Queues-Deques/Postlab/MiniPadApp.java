import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;

/**
 * CSE201 Post-Lab 5 - the MiniPad editor. Provided and complete.
 * Do not modify or submit this file.
 *
 * Compile it together with your deliverable: javac *.java, then java MiniPadApp.
 *
 * The editor watches every change to the text and groups typing into words
 * before recording it: a space, a line break or a short pause ends a word, so
 * one undo takes back a whole word. Pastes and deleted selections are one
 * action each. Undo applies the inverse of the action EditHistory returns;
 * redo applies the action itself.
 *
 * Every call into EditHistory is wrapped, so an exception from your code
 * appears in the status bar instead of crashing the window.
 */
public class MiniPadApp extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final int DEFAULT_LIMIT = 50;
    private static final int[] LIMITS = {3, 5, 10, 50};
    private static final int PAUSE_MS = 800;

    private final JTextArea text = new JTextArea();
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyModel);
    private final JLabel counts = new JLabel(" ");
    private final JLabel status = new JLabel(" ");
    private final JMenuItem undoItem = new JMenuItem("Undo");
    private final JMenuItem redoItem = new JMenuItem("Redo");
    private final Timer pause = new Timer(PAUSE_MS, e -> flush());

    private EditHistory history;
    private int limit = DEFAULT_LIMIT;
    private boolean applying;   // true while undo or redo changes the text: those changes are not recorded
    private boolean failed;     // set when the last call into EditHistory threw

    // The word being typed or erased. It becomes one EditAction when it ends.
    private boolean pendingInsert;
    private int pendingStart;
    private final StringBuilder pending = new StringBuilder();

    public MiniPadApp() {
        super("MiniPad - CSE201 Post-Lab 5");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        ((AbstractDocument) text.getDocument()).setDocumentFilter(new Recorder());
        pause.setRepeats(false);

        historyList.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        historyList.setFocusable(false);
        JPanel side = new JPanel(new BorderLayout(0, 6));
        side.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        side.add(new JLabel("Undo history (oldest at top)"), BorderLayout.NORTH);
        side.add(new JScrollPane(historyList), BorderLayout.CENTER);
        side.add(counts, BorderLayout.SOUTH);
        side.setPreferredSize(new Dimension(300, 0));

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(new JScrollPane(text), BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
        add(status, BorderLayout.SOUTH);
        setJMenuBar(menus());

        setSize(900, 560);
        setLocationRelativeTo(null);
        newHistory(DEFAULT_LIMIT);
    }

    private JMenuBar menus() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        JMenuItem newItem = new JMenuItem("New");
        newItem.addActionListener(e -> newDocument());
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        file.add(newItem);
        file.add(exit);

        JMenu edit = new JMenu("Edit");
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        undoItem.addActionListener(e -> undo());
        redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
        redoItem.addActionListener(e -> redo());
        edit.add(undoItem);
        edit.add(redoItem);

        JMenu settings = new JMenu("Settings");
        JMenu limits = new JMenu("History limit");
        ButtonGroup group = new ButtonGroup();
        for (int value : LIMITS) {
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(String.valueOf(value), value == DEFAULT_LIMIT);
            item.addActionListener(e -> newHistory(value));
            group.add(item);
            limits.add(item);
        }
        settings.add(limits);

        bar.add(file);
        bar.add(edit);
        bar.add(settings);
        return bar;
    }

    // ---------- calls into EditHistory ----------

    private interface Call<R> {
        R run();
    }

    /** Runs one call into the student's EditHistory; an exception is shown in the status bar. */
    private <R> R ask(String what, Call<R> call) {
        if (history == null) {
            return null;
        }
        try {
            return call.run();
        } catch (Throwable t) {
            failed = true;
            status.setText("EditHistory." + what + " failed: " + describe(t));
            return null;
        }
    }

    private static String describe(Throwable t) {
        String message = t.getMessage();
        return t.getClass().getSimpleName() + (message == null ? "" : ": " + message);
    }

    private void newHistory(int newLimit) {
        limit = newLimit;
        pause.stop();
        pending.setLength(0);
        try {
            history = new EditHistory(newLimit);
            status.setText("New history with limit " + newLimit);
        } catch (Throwable t) {
            history = null;
            status.setText("new EditHistory(" + newLimit + ") failed: " + describe(t));
        }
        refresh();
    }

    private void record(EditAction a) {
        ask("record(" + a + ")", () -> {
            history.record(a);
            return null;
        });
    }

    // ---------- menu actions ----------

    private void undo() {
        flush();
        if (history == null) {
            status.setText("There is no history: new EditHistory(" + limit + ") failed");
            return;
        }
        failed = false;
        EditAction a = ask("undo()", () -> history.undo());
        if (a != null) {
            apply(a.inverse(), "Undo " + a);
        } else if (!failed) {
            status.setText("Nothing to undo");
        }
        refresh();
    }

    private void redo() {
        flush();
        if (history == null) {
            status.setText("There is no history: new EditHistory(" + limit + ") failed");
            return;
        }
        failed = false;
        EditAction a = ask("redo()", () -> history.redo());
        if (a != null) {
            apply(a, "Redo " + a);
        } else if (!failed) {
            status.setText("Nothing to redo");
        }
        refresh();
    }

    private void newDocument() {
        pause.stop();
        pending.setLength(0);
        applying = true;
        try {
            text.setText("");
        } finally {
            applying = false;
        }
        status.setText("New document");
        ask("clear()", () -> {
            history.clear();
            return null;
        });
        refresh();
    }

    /** Changes the text without recording the change. */
    private void apply(EditAction a, String description) {
        applying = true;
        try {
            Document d = text.getDocument();
            if (a.isInsert()) {
                d.insertString(a.position(), a.text(), null);
                text.setCaretPosition(a.position() + a.text().length());
            } else {
                d.remove(a.position(), a.text().length());
                text.setCaretPosition(a.position());
            }
            status.setText(description);
        } catch (BadLocationException | RuntimeException e) {
            status.setText(description + " does not fit the current text, so it was not applied");
        } finally {
            applying = false;
        }
    }

    /** Shows what EditHistory reports. Only methods listed in TODO.md are called. */
    private void refresh() {
        historyModel.clear();
        String[] labels = ask("undoLabels()", () -> history.undoLabels());
        if (labels != null) {
            for (String label : labels) {
                historyModel.addElement(label == null ? "null" : label.replace("\n", "\\n"));
            }
            historyList.ensureIndexIsVisible(historyModel.size() - 1);
        }
        Boolean canUndo = ask("canUndo()", () -> history.canUndo());
        Boolean canRedo = ask("canRedo()", () -> history.canRedo());
        undoItem.setEnabled(pending.length() > 0 || !Boolean.FALSE.equals(canUndo));
        redoItem.setEnabled(!Boolean.FALSE.equals(canRedo));
        Integer undos = ask("undoSize()", () -> history.undoSize());
        Integer redos = ask("redoSize()", () -> history.redoSize());
        Integer used = ask("limit()", () -> history.limit());
        counts.setText("Undo: " + shown(undos) + "    Redo: " + shown(redos) + "    Limit: " + shown(used));
    }

    private static String shown(Integer value) {
        return value == null ? "?" : value.toString();
    }

    // ---------- grouping typing into words ----------

    /** Records the word in progress, if any. */
    private void flush() {
        pause.stop();
        if (pending.length() == 0) {
            return;
        }
        String s = pending.toString();
        pending.setLength(0);
        record(pendingInsert ? EditAction.insert(pendingStart, s) : EditAction.delete(pendingStart, s));
        refresh();
    }

    private void typed(int offset, String s) {
        if (s.length() == 1 && pendingInsert && pending.length() > 0
                && offset == pendingStart + pending.length()) {
            pending.append(s);
        } else {
            flush();
            if (s.length() > 1) {
                record(EditAction.insert(offset, s));   // a paste is one action
                refresh();
                return;
            }
            pendingInsert = true;
            pendingStart = offset;
            pending.append(s);
        }
        if (Character.isWhitespace(s.charAt(0))) {
            flush();
        } else {
            pause.restart();
        }
        refresh();
    }

    private void erased(int offset, String s) {
        boolean single = s.length() == 1 && pending.length() > 0;
        if (single && pendingInsert && offset == pendingStart + pending.length() - 1) {
            pending.setLength(pending.length() - 1);   // a typo fixed while typing the word
        } else if (single && !pendingInsert && offset + 1 == pendingStart) {
            pending.insert(0, s);                      // backspace continues
            pendingStart = offset;
        } else if (single && !pendingInsert && offset == pendingStart) {
            pending.append(s);                         // the Delete key continues
        } else {
            flush();
            if (s.length() > 1) {
                record(EditAction.delete(offset, s));  // a deleted selection is one action
                refresh();
                return;
            }
            pendingInsert = false;
            pendingStart = offset;
            pending.append(s);
        }
        pause.restart();
        refresh();
    }

    /** Sees every change to the text before Swing forgets what was deleted. */
    private final class Recorder extends DocumentFilter {

        @Override
        public void insertString(FilterBypass fb, int offset, String s, AttributeSet attrs)
                throws BadLocationException {
            super.insertString(fb, offset, s, attrs);
            if (!applying && s != null && !s.isEmpty()) {
                typed(offset, s);
            }
        }

        @Override
        public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
            String gone = fb.getDocument().getText(offset, length);
            super.remove(fb, offset, length);
            if (!applying && length > 0) {
                erased(offset, gone);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String s, AttributeSet attrs)
                throws BadLocationException {
            if (length > 0) {
                remove(fb, offset, length);
            }
            if (s != null && !s.isEmpty()) {
                insertString(fb, offset, s, attrs);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MiniPadApp().setVisible(true));
    }
}
