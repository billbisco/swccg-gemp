package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.cards.AbstractAlien;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.CancelDestinyAndCauseRedrawEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeDestinyCardIntoHandEffect;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.DrawsBattleDestinyIfUnableToOtherwiseModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 15: Galactic Frontier
 * Type: Character
 * Subtype: Alien
 * Title: Sebulba (V)
 */
public class Card1115_061 extends AbstractAlien {
    public Card1115_061() {
        super(Side.DARK, 2, 3, 3, 2, 5, "Sebulba", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_15, Rarity.V);
        setVirtualSuffix(true);
        setLore("Bad tempered Dug from Pixelito. He was about to turn Jar Jar into orange goo, until Anakin intervened.");
        setGameText("Adds 2 to power of any combat vehicle he pilots. Brisky Morning Munchen is canceled. Draws one battle destiny if unable to otherwise. Once per turn, if any podrace total > 0, may take your just drawn destiny into hand to cancel and redraw that destiny.");
        addIcons(Icon.TATOOINE, Icon.EPISODE_I, Icon.PILOT, Icon.WARRIOR);
        setSpecies(Species.DUG);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 2, Filters.combat_vehicle));
        modifiers.add(new DrawsBattleDestinyIfUnableToOtherwiseModifier(self, 1));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(SwccgGame game, Effect effect, PhysicalCard self, int sourceId) {
        if (TriggerConditions.isPlayingCard(game, effect, Filters.title(Title.Brisky_Morning_Munchen))
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, sourceId);
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            return List.of(action);
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult result, PhysicalCard self, int sourceId) {
        if (TriggerConditions.isTableChanged(game, result)
                && GameConditions.canTargetToCancel(game, self, Filters.title(Title.Brisky_Morning_Munchen))) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, sourceId);
            CancelCardActionBuilder.buildCancelCardAction(action, Filters.title(Title.Brisky_Morning_Munchen), "Brisky Morning Munchen");
            return List.of(action);
        }
        return null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult result, PhysicalCard self, int sourceId) {
        GameTextActionId id = GameTextActionId.ANY_CARD__CANCEL_AND_REDRAW_A_DESTINY;
        var state = game.getGameState();
        var querying = game.getModifiersQuerying();
        if (TriggerConditions.isDestinyJustDrawnBy(game, result, playerId)
                && (querying.getHighestRaceTotal(state, playerId) > 0
                    || querying.getHighestRaceTotal(state, game.getOpponent(playerId)) > 0)
                && GameConditions.isOncePerTurn(game, self, playerId, sourceId, id)
                && GameConditions.canTakeDestinyCardIntoHand(game, playerId)
                && GameConditions.canCancelDestinyAndCauseRedraw(game, playerId)) {
            OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, sourceId, id);
            action.setText("Take destiny into hand and redraw");
            action.appendUsage(new OncePerTurnEffect(action));
            action.appendCost(new TakeDestinyCardIntoHandEffect(action));
            action.appendEffect(new CancelDestinyAndCauseRedrawEffect(action));
            return List.of(action);
        }
        return null;
    }
}
