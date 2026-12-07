/**
 * CSE201 Post-Lab 9 - one fighter in the Initiative game. Provided and complete.
 * Do not modify or submit this file.
 *
 * A unit has a fixed delay: the number of ticks between its turns. It keeps
 * the entry your queue returned for it, so the game can Haste, Slow or knock
 * it out without searching the heap.
 */
public class Unit {

    final String name;
    final boolean hero;
    final int maxHp;
    final int attack;
    final int delay;
    int hp;

    /** The entry the queue returned for this unit; null while the unit acts, and once it is knocked out. */
    Entry<Integer, Unit> entry;

    /** The game's own counter, taken on every insert and replaceKey: the turn-order bar's tie rule. */
    long ticket;

    /** How many turns this unit has taken. */
    int turns;

    Unit(String name, boolean hero, int maxHp, int attack, int delay) {
        this.name = name;
        this.hero = hero;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.attack = attack;
        this.delay = delay;
    }

    boolean isAlive() {
        return hp > 0;
    }

    @Override
    public String toString() {
        return name;
    }
}
