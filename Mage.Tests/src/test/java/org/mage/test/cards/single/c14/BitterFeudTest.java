package org.mage.test.cards.single.c14;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * {@link mage.cards.b.BitterFeud Bitter Feud} {4}{R}
 * Enchantment
 * As this enchantment enters, choose two players.
 * If a source controlled by one of the chosen players would deal damage to the other chosen player or a permanent that
 * player controls, that source deals double that damage to that player or permanent instead.
 */
public class BitterFeudTest extends CardTestPlayerBase {

    @Test
    public void test_DoubleDamageToPlayerAndPermanent() {
        addCard(Zone.HAND, playerA, "Bitter Feud"); // {4}{R}
        addCard(Zone.HAND, playerA, "Lightning Bolt", 2); // 3 damage, {R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 7);
        //
        addCard(Zone.BATTLEFIELD, playerB, "Wall of Frost"); // 0/7

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Bitter Feud");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Lightning Bolt", "Wall of Frost");

        // no strict mode: TestPlayer adds only one player per target choice, AI chooses both players of the game
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLife(playerB, 20 - 3 * 2);
        assertDamageReceived(playerB, "Wall of Frost", 3 * 2);
    }

    @Test
    public void test_NoDoubleDamageToOwnPermanent() {
        addCard(Zone.HAND, playerA, "Bitter Feud"); // {4}{R}
        addCard(Zone.HAND, playerA, "Lightning Bolt"); // 3 damage, {R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 6);
        addCard(Zone.BATTLEFIELD, playerA, "Wall of Frost"); // 0/7

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Bitter Feud");
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Lightning Bolt", "Wall of Frost");

        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertDamageReceived(playerA, "Wall of Frost", 3);
    }
}
