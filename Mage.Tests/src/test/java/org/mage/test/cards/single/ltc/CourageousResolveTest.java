package org.mage.test.cards.single.ltc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * {@link mage.cards.c.CourageousResolve Courageous Resolve} {2}{W}
 * Instant
 * Up to one target creature you control gains protection from each of your opponents until end of turn. Draw a card.
 * Fateful hour - If you have 5 or less life, you can't lose life this turn, you can't lose the game this turn, and your
 * opponents can't win the game this turn.
 * <p>
 * Ruling: Courageous Resolve checks your life total only at the time it resolves. If it's 5 or less at that time, even if
 * you gain life later in the turn, you'll still be unable to lose life or lose the game that turn.
 */
public class CourageousResolveTest extends CardTestPlayerBase {

    @Test
    public void test_FatefulHour_NotActiveOnLaterLifeLoss() {
        setLife(playerA, 8);
        addCard(Zone.HAND, playerA, "Courageous Resolve"); // {2}{W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 3);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        //
        addCard(Zone.HAND, playerB, "Lightning Bolt", 2); // {R}
        addCard(Zone.BATTLEFIELD, playerB, "Mountain", 2);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Courageous Resolve", "Grizzly Bears"); // resolves at 8 life
        castSpell(1, PhaseStep.BEGIN_COMBAT, playerB, "Lightning Bolt", playerA); // 8 -> 5
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerB, "Lightning Bolt", playerA); // 5 -> 2

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLife(playerA, 8 - 3 - 3);
    }

    @Test
    public void test_FatefulHour_StillActiveAfterLifeGain() {
        setLife(playerA, 5);
        addCard(Zone.HAND, playerA, "Courageous Resolve"); // {2}{W}
        addCard(Zone.HAND, playerA, "Chaplain's Blessing"); // gain 5 life, {W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 4);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        //
        addCard(Zone.HAND, playerB, "Lightning Bolt"); // {R}
        addCard(Zone.BATTLEFIELD, playerB, "Mountain");

        castSpell(1, PhaseStep.UPKEEP, playerA, "Courageous Resolve", "Grizzly Bears"); // resolves at 5 life
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Chaplain's Blessing"); // 5 -> 10
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerB, "Lightning Bolt", playerA); // can't lose life

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLife(playerA, 5 + 5);
        assertGraveyardCount(playerB, "Lightning Bolt", 1);
    }
}
