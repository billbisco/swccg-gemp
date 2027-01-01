package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.CancelDestinyEffect;
import com.gempukku.swccgo.logic.effects.PlaceCardInLostPileFromTableEffect;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.modifiers.DefinedByGameTextDeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Count Me In (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Deploys free and retrieves 2 Force; cancels opponent's battle destiny draws at non-Naboo sites where they do not have total ability > 3; may be lost to cancel a character weapon destiny.
 */
public class Card1109_005o extends Card1109_005 {
    public Card1109_005o() {
        super();
        setGameText("Deploy on Leia or Back Door; retrieve 2 Force. Attrition against opponent is +1. When opponent draws battle destiny at a non-Naboo site, unless they have total ability > 3 there, cancel the destiny draw(s). May place Effect in Lost Pile to cancel a character weapon destiny.");
        setTextState(new TextState("1109_5", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DefinedByGameTextDeployCostModifier(self, 0));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.justDeployed(game, effectResult, self)) {
            final RequiredGameTextTriggerAction action1 = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Retrieve 2 Force");
            action1.appendEffect(
                    new RetrieveForceEffect(action1, playerId, 2));
            actions.add(action1);
        }
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (TriggerConditions.isBattleDestinyJustDrawnBy(game, effectResult, opponent) && GameConditions.isDuringBattleAt(game, Filters.and(Filters.site, Filters.not(Filters.Naboo_site))) && GameConditions.canCancelDestiny(game, playerId) && game.getModifiersQuerying().getTotalAbilityAtLocation(game.getGameState(), opponent, game.getGameState().getBattleLocation()) <= 3) {
            final RequiredGameTextTriggerAction action2 = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, id2);
            action2.setText("Cancel opponent's battle destiny");
            action2.appendEffect(
                    new CancelDestinyEffect(action2));
            actions.add(action2);
        }
        return actions;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        GameTextActionId id3 = GameTextActionId.OTHER_CARD_ACTION_3;
        if (TriggerConditions.isWeaponDestinyJustDrawn(game, effectResult, Filters.character_weapon) && GameConditions.canCancelDestiny(game, playerId)) {
            final OptionalGameTextTriggerAction action3 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id3);
            action3.setText("Place in Lost Pile to cancel weapon destiny");
            action3.appendCost(
                    new PlaceCardInLostPileFromTableEffect(action3, self));
            action3.appendEffect(
                    new CancelDestinyEffect(action3));
            actions.add(action3);
        }
        return actions;
    }
}
