package com.gempukku.swccgo.logic.modifiers.querying;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Values of a battle belong to a side, which can have several players (docs/multiplayer-battles.md). They are read once
 * for the side: "opponent's total power -3" is -3 for three defenders together. With two players a side is a player.
 */
public interface BattleSideQuery extends BaseQuery {
    /** A modifier and the player of the side it is for. */
    record SideModifier(Modifier modifier, String player) {
    }

    /** Everybody on this player's side of the battle that goes on; only the player when nobody else is on it. */
    default List<String> getSideInBattle(GameState gameState, String playerId) {
        BattleSides sides = gameState.getBattleState() == null ? null : gameState.getBattleState().getSides();
        List<String> side = sides == null ? Collections.<String>emptyList() : sides.sideOf(playerId);
        return side.isEmpty() ? Collections.singletonList(playerId) : side;
    }

    /** The modifiers of this type that affect the card and are for one of these players, each effect once. */
    default List<SideModifier> getModifiersForSide(GameState gameState, ModifierType type, PhysicalCard card, List<String> players) {
        List<SideModifier> found = new ArrayList<>();
        for (Modifier modifier : getModifiersAffectingCard(gameState, type, card)) {
            for (String player : players) {
                if (modifier.isForPlayer(player) && (players.size() == 1 || !isAgainstAlly(gameState, modifier, player, players) && !isCounted(gameState, found, modifier))) {
                    found.add(new SideModifier(modifier, player));
                    break;
                }
            }
        }
        return found;
    }

    /** In a free-for-all an effect on "opponent" is on everybody else, but in a battle not on who fights on the same side. */
    private boolean isAgainstAlly(GameState gameState, Modifier modifier, String player, List<String> players) {
        PhysicalCard source = modifier.getSource(gameState);
        return source != null && player.equals(modifier.getForPlayer()) && !source.getOwner().equals(player) && players.contains(source.getOwner());
    }

    /** The Cumulative Rule for a side: one effect of one title counts once, whichever ally has it or it is aimed at. */
    private boolean isCounted(GameState gameState, List<SideModifier> found, Modifier modifier) {
        PhysicalCard source = modifier.getSource(gameState);
        for (SideModifier other : found) {
            Modifier counted = other.modifier();
            if (counted.getSameLineMark() != null && counted.getSameLineMark() == modifier.getSameLineMark())
                return true;
            PhysicalCard countedSource = counted.getSource(gameState);
            // Copies for one player were compared already
            if (!modifier.isCumulative() && source != null && countedSource != null && !Objects.equals(counted.getForPlayer(), modifier.getForPlayer())
                    && source.getTitle().equals(countedSource.getTitle()) && counted.getClass() == modifier.getClass()
                    && Objects.equals(counted.getClauseIdentity(), modifier.getClauseIdentity()))
                return true;
        }
        return false;
    }
}
