package org.mage.test.cards.single.tdc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * {@link mage.cards.p.ProtectorOfTheWastes Protector of the Wastes} {4}{W}{W}
 * Creature - Dragon 5/5
 * Flying
 * When this creature enters or becomes monstrous, exile up to two target artifacts and/or enchantments controlled by
 * different players.
 * {4}{W}: Monstrosity 3.
 */
public class ProtectorOfTheWastesTest extends CardTestPlayerBase {

    private static final String protector = "Protector of the Wastes";

    @Test
    public void test_EntersByAnotherCard() {
        // Return target creature card from your graveyard to the battlefield.
        addCard(Zone.HAND, playerA, "Zombify"); // {3}{B}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 4);
        addCard(Zone.GRAVEYARD, playerA, protector);
        addCard(Zone.BATTLEFIELD, playerA, "Ornithopter"); // artifact
        //
        addCard(Zone.BATTLEFIELD, playerB, "Sol Ring");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Zombify", protector);
        addTarget(playerA, "Sol Ring");
        addTarget(playerA, "Ornithopter"); // another controller

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, protector, 1);
        assertExileCount(playerB, "Sol Ring", 1);
        assertExileCount(playerA, "Ornithopter", 1);
    }

    @Test
    public void test_BecomesMonstrous() {
        addCard(Zone.BATTLEFIELD, playerA, protector);
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 5);
        addCard(Zone.BATTLEFIELD, playerA, "Ornithopter"); // artifact
        //
        addCard(Zone.BATTLEFIELD, playerB, "Sol Ring");

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{4}{W}: Monstrosity 3");
        addTarget(playerA, "Sol Ring");
        addTarget(playerA, "Ornithopter"); // another controller

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPowerToughness(playerA, protector, 5 + 3, 5 + 3);
        assertExileCount(playerB, "Sol Ring", 1);
        assertExileCount(playerA, "Ornithopter", 1);
    }

    @Test
    public void test_EventWithoutSource() {
        // an aura that enters without being cast has no source in its enters event, it must not break the game
        // while the protector is in any zone of any player

        // Return all enchantment cards from your graveyard to the battlefield.
        addCard(Zone.HAND, playerA, "Replenish"); // {3}{W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 4);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears"); // 2/2
        addCard(Zone.GRAVEYARD, playerA, "Holy Strength"); // +1/+2
        //
        addCard(Zone.HAND, playerB, protector);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Replenish");
        setChoice(playerA, "Grizzly Bears"); // creature to enchant

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPowerToughness(playerA, "Grizzly Bears", 2 + 1, 2 + 2);
    }
}
