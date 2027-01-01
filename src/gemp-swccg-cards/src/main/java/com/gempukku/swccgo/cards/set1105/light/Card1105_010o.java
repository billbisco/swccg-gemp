package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.ThreeTimesPerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseStackedCardEffect;
import com.gempukku.swccgo.logic.effects.choose.PlayStackedCardEffect;
import com.gempukku.swccgo.logic.effects.choose.StackCardsFromOutsideDeckEffect;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.SpecialFlagModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Ineffective Maneuver (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Each Defensive Shield costs 2 Force from Life Force; a character hit by a permanent weapon is forfeit -3, not reset to its printed forfeit -3.
 */
public class Card1105_010o extends Card1105_010 {
    public Card1105_010o() {
        super();
        setGameText("Before any starting cards are revealed, deploy on table with up to 5 cards from outside your deck face-down under here. Cards under here do not count toward your deck limit. Thrice per game, may lose 2 Force to play a Defensive Shield from here, as if from hand. Permanent weapons do not cause forfeit = 0; characters hit by them are forfeit -3 (may not be modified).");
        setTextState(new TextState("1105_10", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2003, 6, 19)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        String playerId = self.getOwner();
        if (TriggerConditions.justDeployed(game, effectResult, self)) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.skipInitialMessageAndAnimation();
            action.appendEffect(
                    new StackCardsFromOutsideDeckEffect(action, playerId, 0, 5, self, Filters.any));
            return Collections.singletonList(action);
        }
        // Characters hit by [Permanent Weapon] weapons are forfeit = (printed forfeit -3)
        if (TriggerConditions.justHit(game, effectResult, Filters.character)
                && ((HitResult) effectResult).getHitByPermanentWeapon() != null) {
            PhysicalCard characterHit = ((HitResult) effectResult).getCardHit();
            Float printedForfeit = characterHit.getBlueprint().getForfeit();
            if (printedForfeit != null) {
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
                action.setText("Reset forfeit of " + GameUtils.getFullName(characterHit));
                action.setActionMsg("Make " + GameUtils.getCardLink(characterHit) + " forfeit = printed forfeit - 3");
                action.appendEffect(
                        new AddUntilEndOfTurnModifierEffect(action,
                                new ForfeitModifier(self, Filters.sameCardId(characterHit), -3),
                                "Makes " + GameUtils.getCardLink(characterHit) + " forfeit -3"));
                return Collections.singletonList(action);
            }
        }
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__INEFFECTIVE_MANEUVER_V__PLAY_SHIELD;
        Filter filter = Filters.and(Filters.Defensive_Shield, Filters.playable(self));
        if (GameConditions.isThreeTimesPerGame(game, self, gameTextActionId)
                && GameConditions.hasStackedCards(game, self, filter)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Play a Defensive Shield");
            action.appendUsage(
                    new ThreeTimesPerGameEffect(action));
            action.appendTargeting(
                    new ChooseStackedCardEffect(action, playerId, self, filter) {
                        @Override
                        protected void cardSelected(PhysicalCard selectedCard) {
                            action.appendEffect(
                                    new PlayStackedCardEffect(action, self, selectedCard));
                        }
                    }
            );
            action.appendCost(
                    new LoseForceEffect(action, playerId, 2, true));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new SpecialFlagModifier(self, ModifierFlag.PERMANENT_WEAPONS_SUBTRACT_THREE_FROM_FORFEIT));
        return modifiers;
    }
}
