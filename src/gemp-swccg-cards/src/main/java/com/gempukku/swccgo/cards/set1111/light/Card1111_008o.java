package com.gempukku.swccgo.cards.set1111.light;

import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.MayNotForceDrainAtLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotMoveModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Let's Keep A Little Optimism Here (V)
 * Text state: o (Original Virtual Set 11 slip (24 December 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Targets opponent's character with the highest printed power, and opponent may not initiate Force drains there. Droids may carry it.
 * Superseded by the Players Committee sheet of Virtual Set 11 (text of 25 June 2007).
 */
public class Card1111_008o extends Card1111_008 {
    public Card1111_008o() {
        super();
        setGameText("Deploy on your character present at a battleground site; character may not leave. Target opponent's character with the highest printed power. Opponent may not initiate a Force drain at target's location. Utinni Effect canceled when reached by target. [Immune to Alter]");
        addImmuneToCardTitle(Title.Alter);
        setTextState(new TextState("1111_8", "Printed",
                "Original Virtual Set 11 slip (24 December 2005)",
                LocalDate.of(2005, 12, 24), LocalDate.of(2007, 6, 25)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.your(self), Filters.character, Filters.presentAt(Filters.battleground_site));
    }

    @Override
    protected Filter getGameTextValidTargetFilterToRemainAttachedTo(final SwccgGame game, final PhysicalCard self) {
        return Filters.character;
    }

    @Override
    protected Filter getGameTextValidUtinniEffectTargetFilter(String playerId, SwccgGame game, PhysicalCard self, PhysicalCard deployTarget, TargetId targetId) {
        return HIGHEST_POWER;
    }

    @Override
    protected Filter getGameTextValidUtinniEffectTargetFilterToRemainTargeting(SwccgGame game, PhysicalCard self, TargetId targetId) {
        return Filters.character;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        Filter darkJediTarget = Filters.targetedByCardOnTableAsTargetId(self, TargetId.UTINNI_EFFECT_TARGET_1);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        // The character may not move, nor be carried away by a vehicle or starship he is aboard
        Filter character = Filters.hasAttached(self);
        modifiers.add(new MayNotMoveModifier(self, Filters.or(character, Filters.and(Filters.or(Filters.vehicle, Filters.starship), Filters.hasAboard(self, character)))));
        modifiers.add(new MayNotForceDrainAtLocationModifier(self, Filters.sameLocationAs(self, darkJediTarget), game.getOpponent(playerId)));
        return modifiers;
    }

    /** Opponent's character with the highest printed power. */
    private static final Filter HIGHEST_POWER = new Filter() {
        @Override
        public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
            Filter candidates = Filters.and(Filters.owner(physicalCard.getOwner()), Filters.character);
            if (!Filters.character.accepts(gameState, modifiersQuerying, physicalCard))
                return false;
            Float power = physicalCard.getBlueprint().getPower();
            if (physicalCard.getBlueprint().getSide() != Side.DARK || power == null || !candidates.accepts(gameState, modifiersQuerying, physicalCard))
                return false;
            for (PhysicalCard other : Filters.filterActive(gameState.getGame(), null, candidates)) {
                if (other.getBlueprint().getPower() != null && other.getBlueprint().getPower() > power)
                    return false;
            }
            return true;
        }
    };
}
