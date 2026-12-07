import java.util.List;

/**
 * CSE201 Post-Lab 9 - the two battles of the Initiative game. Provided and
 * complete. Do not modify or submit this file.
 *
 * Each battle lists its heroes first, then its enemies. The game inserts the
 * units into the queue in exactly this order, each with its delay as its key.
 * Nothing here is random: a battle played the same way always ends the same way.
 */
final class Battles {

    private Battles() {
    }

    //                                        name      hero   HP  attack delay
    static Unit knight()          { return new Unit("Knight", true,  40,  7, 12); }
    static Unit mage()            { return new Unit("Mage",   true,  25, 10, 10); }
    static Unit rogue()           { return new Unit("Rogue",  true,  24,  6,  8); }
    static Unit ogre()            { return new Unit("Ogre",   false, 60, 14, 14); }
    static Unit slime(String name) { return new Unit(name,    false, 20,  4,  9); }

    /** Tick delay before a summoned Slime's first turn. */
    static final int SUMMON_DELAY = 9;

    /** The tutorial: Knight and Rogue against two Slimes. Attacking alone wins it. */
    static List<Unit> tutorial() {
        return List.of(knight(), rogue(), slime("Slime A"), slime("Slime B"));
    }

    /** The Ogre fight: three heroes against two Slimes and the Ogre, who summons more Slimes. */
    static List<Unit> ogreFight() {
        return List.of(knight(), mage(), rogue(), slime("Slime A"), slime("Slime B"), ogre());
    }
}
