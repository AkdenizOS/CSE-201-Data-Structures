/**
 * CSE201 Post-Lab 4 - your deliverable.
 *
 * Read TODO.md before you start. The internal representation is up to you, for
 * example a few parallel boolean[][] grids.
 *
 * The cascade in reveal must be recursive. Do not simulate it with a Stack,
 * Queue, Deque, LinkedList or any other collection. Loops are fine elsewhere,
 * for example when counting neighbouring mines or building the view.
 *
 * Methods that receive coordinates outside the board must not throw; they
 * return the value TODO.md states. Do not add a package declaration.
 */
public class MineField {

    /** mines[r][c] is true when the cell holds a mine. Store your own copy. */
    public MineField(boolean[][] mines) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int rows() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int cols() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean isMine(int r, int c) {
        throw new UnsupportedOperationException("Not implemented");
    }

    /** Mines among the up to eight neighbours; -1 for invalid coordinates. */
    public int adjacentMines(int r, int c) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean isRevealed(int r, int c) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean isFlagged(int r, int c) {
        throw new UnsupportedOperationException("Not implemented");
    }

    /** Flags or unflags a hidden cell and returns the new flag state. */
    public boolean toggleFlag(int r, int c) {
        throw new UnsupportedOperationException("Not implemented");
    }

    /** Reveals cells and returns how many became revealed by this call. */
    public int reveal(int r, int c) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean isLost() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean isWon() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int hiddenSafeCells() {
        throw new UnsupportedOperationException("Not implemented");
    }

    /** A new array describing every cell: '#', 'F', '*' or '0' to '8'. */
    public char[][] view() {
        throw new UnsupportedOperationException("Not implemented");
    }
}
