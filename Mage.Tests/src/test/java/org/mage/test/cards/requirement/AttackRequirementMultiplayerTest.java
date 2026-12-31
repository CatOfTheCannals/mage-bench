package org.mage.test.cards.requirement;

import mage.constants.MultiplayerAttackOption;
import mage.constants.PhaseStep;
import mage.constants.RangeOfInfluence;
import mage.constants.Zone;
import mage.game.FreeForAll;
import mage.game.Game;
import mage.game.GameException;
import mage.game.mulligan.MulliganType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestMultiPlayerBase;

/**
 * 508.1d
 * The active player checks each creature they control to see whether it's affected by any requirements (effects that say a
 * creature attacks if able, or that it attacks if some condition is met).
 */
public class AttackRequirementMultiplayerTest extends CardTestMultiPlayerBase {

    @Override
    protected Game createNewGameAndPlayers() throws GameException {
        // Player order: A -> D -> C -> B
        Game game = new FreeForAll(MultiplayerAttackOption.MULTIPLE, RangeOfInfluence.ALL, MulliganType.GAME_DEFAULT.getMulligan(0), 20, 7);
        playerA = createPlayer(game, "PlayerA");
        playerB = createPlayer(game, "PlayerB");
        playerC = createPlayer(game, "PlayerC");
        playerD = createPlayer(game, "PlayerD");
        return game;
    }

    @Test
    public void test_RequiredDefenderLost_OtherCreaturesStillAttack() {
        setLife(playerA, 3);
        // {T}: Target creature an opponent controls attacks you this turn if able.
        addCard(Zone.BATTLEFIELD, playerA, "Alluring Siren");
        //
        addCard(Zone.BATTLEFIELD, playerD, "Grizzly Bears"); // must be checked before berserkers
        addCard(Zone.BATTLEFIELD, playerD, "Berserkers of Blood Ridge"); // 4/4, attacks each combat if able
        addCard(Zone.BATTLEFIELD, playerD, "Mountain");
        addCard(Zone.HAND, playerD, "Lightning Bolt");

        activateAbility(2, PhaseStep.UPKEEP, playerA, "{T}: Target creature an opponent controls attacks you this turn if able.", "Grizzly Bears");
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerD, "Lightning Bolt", playerA); // A lost, bears have nobody to attack
        addTarget(playerD, playerC); // defender for berserkers

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertTapped("Grizzly Bears", false);
        assertTapped("Berserkers of Blood Ridge", true);
        assertLife(playerC, 20 - 4);
    }
}
