package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.AttachedCondition;
import com.gempukku.swccgo.cards.effects.InsteadOfFiringWeaponEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CancelImmunityToAttritionUntilEndOfBattleEffect;
import com.gempukku.swccgo.logic.effects.RespondableEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotBeStolenModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 8
 * Type: Weapon
 * Subtype: Character
 * Title: Darth Vader's Lightsaber (V)
 * Text state: o (Printed, 8 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed Vader is power +1 and the lightsaber may cancel a present Jedi's immunity to attrition instead
 * of firing; PC-E1 replaced both with the 'throw' for an attrition destiny. The cancellation lasts until end of
 * the battle, as for the other cards that cancel immunity to attrition without naming a duration.
 */
public class Card208_059o extends Card208_059 {
    public Card208_059o() {
        super();
        setGameText("Deploy on Vader. While on Vader, may not be stolen and he is power +1. Instead of firing, may cancel the immunity to attrition of a Jedi present. May target a character for free. Draw two destiny. Target hit, and its forfeit = 0, if total destiny > defense value.");
        setTextState(new TextState("208_59", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 8)",
                LocalDate.of(2018, 7, 8), LocalDate.of(2020, 5, 12)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new MayNotBeStolenModifier(self, new AttachedCondition(self, Filters.Vader)));
        modifiers.add(new PowerModifier(self, Filters.and(Filters.Vader, Filters.hasAttached(self)), 1));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        final Filter jediPresent = Filters.and(Filters.Jedi, Filters.present(self), Filters.participatingInBattle);

        // Instead of firing, may cancel the immunity to attrition of a Jedi present.
        if (GameConditions.isInBattle(game, self)
                && Filters.canBeFired(self, 0).accepts(game, self)
                && GameConditions.canTarget(game, self, jediPresent)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
            action.setText("Cancel a Jedi's immunity to attrition");
            // Choose target(s)
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose Jedi", jediPresent) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                            action.addAnimationGroup(targetedCard);
                            // Allow response(s)
                            action.allowResponses("Cancel " + GameUtils.getCardLink(targetedCard) + "'s immunity to attrition instead of firing " + GameUtils.getCardLink(self),
                                    new RespondableEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            PhysicalCard finalTarget = action.getPrimaryTargetCard(targetGroupId);
                                            // Perform result(s)
                                            action.appendEffect(
                                                    new InsteadOfFiringWeaponEffect(action, self,
                                                            new CancelImmunityToAttritionUntilEndOfBattleEffect(action, finalTarget,
                                                                    "Cancels " + GameUtils.getCardLink(finalTarget) + "'s immunity to attrition")));
                                        }
                                    });
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }
}
