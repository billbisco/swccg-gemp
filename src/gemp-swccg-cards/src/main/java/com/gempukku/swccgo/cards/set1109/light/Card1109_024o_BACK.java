package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import com.gempukku.swccgo.logic.effects.FlipCardEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.PutCardFromHandOnForcePileEffect;
import com.gempukku.swccgo.logic.effects.RetrieveCardEffect;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DrawCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.SatisfiesAllAttritionWhenForfeitedModifier;
import com.gempukku.swccgo.logic.modifiers.SatisfiesAllBattleDamageWhenForfeitedModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: This Place Can Be A Little Rough (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Your Corellian may be forfeited to satisfy everything; a card from hand becomes a draw; wins and shots with a non-repeating weapon activate and retrieve 1 Force. When it flips back, opponent may retrieve any one card.
 */
public class Card1109_024o_BACK extends Card1109_024_BACK {
    public Card1109_024o_BACK() {
        super();
        setGameText("While this side up, your Corellian present with another of your characters at a site may be forfeited to satisfy all battle damage and attrition against you. Replace the word \"Audience Chamber\" with the word \"Corellia\" in Palejo Reshad's game text. Once per turn may place one card from hand on top of Force Pile to draw one card from Reserve Deck. You may activate and retrieve 1 Force whenever you win a battle or fire a non-repeating weapon. Once per turn you may [download] a Corellian, BoShek, or Kessel Run. Flip this card if you do not occupy 2 battlegrounds (opponent may retrieve any one card).");
        setTextState(new TextState("1109_24_BACK", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        String playerId = self.getOwner();

        // Check condition(s)
        if (TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.canBeFlipped(game, self)
                && !GameConditions.occupies(game, playerId, 2, SpotOverride.INCLUDE_EXCLUDED_FROM_BATTLE, Filters.battleground)) {

            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setSingletonTrigger(true);
            action.setText("Flip");
            action.setActionMsg(null);
            // Perform result(s)
            action.appendEffect(
                    new FlipCardEffect(action, self));
            final String opponent = game.getOpponent(playerId);
            if (GameConditions.hasLostPile(game, opponent)) {
                action.appendEffect(
                        new PlayoutDecisionEffect(action, opponent,
                                new YesNoDecision("Do you want to retrieve any one card?") {
                                    @Override
                                    protected void yes() {
                                        action.appendEffect(
                                                new RetrieveCardEffect(action, opponent));
                                    }
                                }));
            }
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.addAll(Card1109_024o.remainderOfGame(self));
        Filter corellian = Filters.and(Filters.your(self), Filters.Corellian, Filters.character, Filters.at(Filters.site), Filters.presentWith(self, Filters.and(Filters.your(self), Filters.character)));
        modifiers.add(new SatisfiesAllBattleDamageWhenForfeitedModifier(self, corellian));
        modifiers.add(new SatisfiesAllAttritionWhenForfeitedModifier(self, corellian));
        modifiers.add(new ModifyGameTextModifier(self, Filters.title("Palejo Reshad"), ModifyGameTextType.LEGACY__PALEJO_RESHAD__TREAT_AUDIENCE_CHAMBER_AS_CORELLIA));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && GameConditions.hasHand(game, playerId) && GameConditions.hasReserveDeck(game, playerId)) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Place card from hand on Force Pile");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            action1.appendCost(
                    new PutCardFromHandOnForcePileEffect(action1, playerId));
            action1.appendEffect(
                    new DrawCardIntoHandFromReserveDeckEffect(action1, playerId));
            actions.add(action1);
        }
        GameTextActionId id2 = GameTextActionId.EARLIER_VERSION__SEARCH_2;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id2)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, id2)) {
            final TopLevelGameTextAction action2 = new TopLevelGameTextAction(self, gameTextSourceCardId, id2);
            action2.setText("Deploy a Corellian, BoShek, or Kessel Run from Reserve Deck");
            action2.appendUsage(
                    new OncePerTurnEffect(action2));
            action2.appendEffect(
                    new DeployCardFromReserveDeckEffect(action2, Filters.or(Filters.Corellian, Filters.title("BoShek"), Filters.title(Title.Kessel_Run)), true));
            actions.add(action2);
        }
        return actions;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if ((TriggerConditions.wonBattle(game, effectResult, playerId) || firedNonRepeatingWeapon(game, effectResult, playerId))) {
            final OptionalGameTextTriggerAction action1 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Activate and retrieve 1 Force");
            action1.appendEffect(
                    new ActivateForceEffect(action1, playerId, 1));
            action1.appendEffect(
                    new RetrieveForceEffect(action1, playerId, 1));
            actions.add(action1);
        }
        return actions;
    }

    private static boolean firedNonRepeatingWeapon(SwccgGame game, EffectResult effectResult, String playerId) {
        if (effectResult.getType() != EffectResult.Type.FIRED_WEAPON || !playerId.equals(effectResult.getPerformingPlayerId())) {
            return false;
        }
        FiredWeaponResult result = (FiredWeaponResult) effectResult;
        if (result.getPermanentWeaponFired() != null) {
            return !isRepeating(result.getPermanentWeaponFired().getTitle(game), result.getCardFiringWeapon());
        }
        return result.getWeaponCardFired() != null && !isRepeating(result.getWeaponCardFired().getBlueprint().getTitle(), result.getWeaponCardFired());
    }

    /** A repeating weapon is called so or may be fired repeatedly */
    private static boolean isRepeating(String title, PhysicalCard cardWithText) {
        String gameText = cardWithText != null ? cardWithText.getBlueprint().getGameText() : null;
        return (title != null && title.contains("Repeating")) || (gameText != null && gameText.contains("epeatedly"));
    }
}
