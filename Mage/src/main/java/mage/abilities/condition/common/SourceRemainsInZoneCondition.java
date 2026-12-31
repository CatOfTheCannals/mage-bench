package mage.abilities.condition.common;

import mage.abilities.Ability;
import mage.abilities.condition.Condition;
import mage.constants.Zone;
import mage.game.Game;

/**
 * For effects that last "for as long as {this} remains on the battlefield".
 * <p>
 * The source must be the same object that started the effect: a card that left the zone and came back is a new object (400.7).
 *
 * @author LevelX2
 */
public class SourceRemainsInZoneCondition implements Condition {

    private final Zone zone;

    public SourceRemainsInZoneCondition(Zone zone) {
        this.zone = zone;
    }

    @Override
    public boolean apply(Game game, Ability source) {
        // conditions are shared by all copies of the card's ability, so don't store any data here
        return source.getStackMomentSourceZCC() == game.getState().getZoneChangeCounter(source.getSourceId())
                && zone.equals(game.getState().getZone(source.getSourceId()));
    }

    @Override
    public String toString() {
        return "for as long as {this} remains on the " + zone.toString();
    }
}
