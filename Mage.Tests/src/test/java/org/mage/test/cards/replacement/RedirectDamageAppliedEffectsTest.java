package org.mage.test.cards.replacement;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * 614.5. A replacement effect doesn't invoke itself repeatedly; it gets only one opportunity to affect an event or any
 * modified events that may replace that event.
 * <p>
 * Damage that is doubled first and redirected after that must not be doubled again.
 */
public class RedirectDamageAppliedEffectsTest extends CardTestPlayerBase {

    private void runRedirect(String aura, String auraMana, int auraManaAmount, String firstReplacement) {
        addCard(Zone.HAND, playerA, aura); // all damage that would be dealt to you is dealt to enchanted creature instead
        addCard(Zone.BATTLEFIELD, playerA, auraMana, auraManaAmount);
        addCard(Zone.BATTLEFIELD, playerA, "Wall of Frost"); // 0/7
        // If a source would deal damage to a permanent or player, it deals double that damage instead.
        addCard(Zone.BATTLEFIELD, playerB, "Furnace of Rath");
        // {T}: Prodigal Pyromancer deals 1 damage to any target.
        addCard(Zone.BATTLEFIELD, playerB, "Prodigal Pyromancer");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, aura, "Wall of Frost");
        activateAbility(2, PhaseStep.PRECOMBAT_MAIN, playerB, "{T}: {this} deals", playerA);
        setChoice(playerA, firstReplacement);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertLife(playerA, 20);
        assertDamageReceived(playerA, "Wall of Frost", 2);
    }

    @Test
    public void test_Pariah_DoubleFirst() {
        runRedirect("Pariah", "Plains", 3, "Furnace of Rath");
    }

    @Test
    public void test_Pariah_RedirectFirst() {
        runRedirect("Pariah", "Plains", 3, "Pariah");
    }

    @Test
    public void test_WithGreatPower_DoubleFirst() {
        runRedirect("With Great Power . . .", "Plains", 4, "Furnace of Rath");
    }

    @Test
    public void test_WithGreatPower_RedirectFirst() {
        runRedirect("With Great Power . . .", "Plains", 4, "With Great Power . . .");
    }
}
