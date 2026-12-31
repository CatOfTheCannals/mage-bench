package mage.abilities.condition.common;

import mage.abilities.Ability;
import mage.abilities.condition.Condition;
import mage.constants.Zone;
import mage.game.Game;

import java.io.Serializable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * One condition object is shared by every copy of a card's ability, for the whole game. The zone change counter must therefore be
 * remembered per ability on the stack: with a single number, a card that left and came back (The Akroan War returned or cast again)
 * was compared with its first life and its effect silently did nothing.
 */
public class SourceRemainsInZoneCondition implements Condition {

    private final Zone zone;
    private final Map<UUID, Integer> timesChangedZones = new ConcurrentHashMap<>();

    public SourceRemainsInZoneCondition(Zone zone) {
        this.zone = zone;
    }

    @Override
    public boolean apply(Game game, Ability source) {
        int now = game.getState().getZoneChangeCounter(source.getSourceId());
        int first = timesChangedZones.computeIfAbsent(source.getId(), id -> now); // only set on first execution of this ability
        return first == now && zone.equals(game.getState().getZone(source.getSourceId()));
    }

    @Override
    public String toString() {
        return "for as long as {this} remains on the " + zone.toString();
    }
}
