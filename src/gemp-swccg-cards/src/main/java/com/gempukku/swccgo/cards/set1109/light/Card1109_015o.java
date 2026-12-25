package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.AbstractRebel;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ModifyDestinyEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.AgendaModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeTargetedByModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotHaveGameTextCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Mon Mothma (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Rebel only (the slip has no Republic icon), politics 5, deploy cost 2, forfeit 7; game text may not be canceled; once each turn adds or subtracts her ability to an Epic Event destiny draw for 1 Force.
 */
public class Card1109_015o extends AbstractRebel {
    public Card1109_015o() {
        super(Side.LIGHT, 1, 2, 3, 4, 7, "Mon Mothma", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_9, Rarity.V);
        setVirtualSuffix(true);
        setPolitics(5);
        setLore("Native of Chandrila. Leader of the Alliance. A former member of the Imperial Senate where she was a formidable opponent of then-Senator Palpatine. Friend of Bail Organa.");
        setGameText("Agendas: order, peace. Mon Mothma's game text may not be canceled. Once per game, may [download] any one battleground. Once per turn, may use 1 Force to add or subtract Mon Mothma's ability to or from any Epic Event destiny draw (except Epic Duel). Emperor may not target characters with politics here.");
        addPersona(Persona.MON_MOTHMA);
        addIcons(Icon.ENDOR);
        addKeywords(Keyword.FEMALE, Keyword.SENATOR, Keyword.LEADER);
        setTextState(new TextState("1109_15", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AgendaModifier(self, Agenda.ORDER, Agenda.PEACE));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotHaveGameTextCanceledModifier(self));
        modifiers.add(new MayNotBeTargetedByModifier(self, Filters.and(Filters.character_with_politics, Filters.here(self)), Filters.Emperor));
        return modifiers;
    }



    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OVS__MON_MOTHMA__DEPLOY_BATTLEGROUND;

        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy battleground from Reserve Deck");
            action.appendUsage(
                    new OncePerGameEffect(action));
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.battleground, true));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        final float ability = game.getModifiersQuerying().getAbility(game.getGameState(), self);
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && TriggerConditions.isDestinyJustDrawnFor(game, effectResult, Filters.and(Filters.Epic_Event, Filters.not(Filters.Epic_Duel))) && GameConditions.canUseForce(game, playerId, 1) && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1) && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2)) {
            final OptionalGameTextTriggerAction action1 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Add Mon Mothma's ability to Epic Event destiny");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            action1.appendCost(
                    new UseForceEffect(action1, playerId, 1));
            action1.appendEffect(
                    new ModifyDestinyEffect(action1, ability));
            actions.add(action1);
        }
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id2)
                && TriggerConditions.isDestinyJustDrawnFor(game, effectResult, Filters.and(Filters.Epic_Event, Filters.not(Filters.Epic_Duel))) && GameConditions.canUseForce(game, playerId, 1) && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1) && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2)) {
            final OptionalGameTextTriggerAction action2 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id2);
            action2.setText("Subtract Mon Mothma's ability from Epic Event destiny");
            action2.appendUsage(
                    new OncePerTurnEffect(action2));
            action2.appendCost(
                    new UseForceEffect(action2, playerId, 1));
            action2.appendEffect(
                    new ModifyDestinyEffect(action2, -ability));
            actions.add(action2);
        }
        return actions;
    }
}
