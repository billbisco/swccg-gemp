package com.gempukku.swccgo.cards.set1111.light;

import com.gempukku.swccgo.cards.AbstractRepublic;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RespondableCancelDestinyEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.DestinyDrawnResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Obi-Wan Kenobi, Jedi Knight (V)
 * Text state: o (Original Virtual Set 11 slip (24 December 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Deploy 6; your Disarmed may be deployed during a move phase; while with a Dark Jedi, once per turn, he cancels any one destiny just drawn here for free. No bonus at [Episode I] sites.
 */
public class Card1111_011o extends AbstractRepublic {
    public Card1111_011o() {
        super(Side.LIGHT, 1, 6, 6, 6, 8, "Obi-Wan Kenobi, Jedi Knight", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_11, Rarity.V);
        setVirtualSuffix(true);
        setLore("Padawan learner promoted to Jedi Knight after his encounter with Darth Maul. Has sworn to train Anakin Skywalker, even if the Jedi Council forbids it.");
        setGameText("[Pilot] 1. Once per game, may [upload] Disarmed. \"Control phase\" on your Disarmed may be treated as \"move phase\". While with a Dark Jedi (unless Obi-Wan's Journal on table), once per turn may cancel one just drawn destiny here. Immune to attrition < 5.");
        addPersona(Persona.OBIWAN);
        addIcons(Icon.REFLECTIONS_III, Icon.EPISODE_I, Icon.PILOT, Icon.WARRIOR);
        setTextState(new TextState("1111_11", "Printed",
                "Original Virtual Set 11 slip (24 December 2005)",
                LocalDate.of(2005, 12, 24), LocalDate.of(2006, 12, 4)));
    }



    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 1));
        modifiers.add(new ModifyGameTextModifier(self, Filters.and(Filters.your(self), Filters.title(Title.Disarmed)), ModifyGameTextType.LEGACY__DISARMED__CONTROL_PHASE_MAY_BE_TREATED_AS_MOVE_PHASE));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 5));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OVS__OBIWAN_JEDI_KNIGHT__TAKE_DISARMED;
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Take Disarmed into hand from Reserve Deck");
            action.appendUsage(new OncePerGameEffect(action));
            action.appendEffect(new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.title(Title.Disarmed), true));
            return java.util.Collections.singletonList(action);
        }
        return null;
    }



    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && TriggerConditions.isDestinyJustDrawn(game, effectResult) && GameConditions.canCancelDestiny(game, playerId) && GameConditions.isWith(game, self, Filters.Dark_Jedi) && !GameConditions.canSpot(game, self, Filters.ObiWans_Journal) && isDestinyHere(game, effectResult, self)) {
            final OptionalGameTextTriggerAction action1 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Cancel destiny");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            action1.appendEffect(
                    new RespondableCancelDestinyEffect(action1, game));
            actions.add(action1);
        }
        return actions;
    }

    /** Drawn in a battle, attack or duel here, or by a card here */
    private static boolean isDestinyHere(SwccgGame game, EffectResult effectResult, PhysicalCard self) {
        if (GameConditions.isDuringBattle(game)) {
            return GameConditions.isDuringBattleAt(game, Filters.sameLocation(self));
        }
        if (GameConditions.isDuringDuelWithParticipant(game, Filters.any)) {
            return GameConditions.isDuringDuelWithParticipant(game, Filters.at(Filters.sameLocation(self)));
        }
        PhysicalCard source = ((DestinyDrawnResult) effectResult).getSourceAction().getActionSource();
        return source != null && Filters.at(Filters.sameLocation(self)).accepts(game, source);
    }
}
