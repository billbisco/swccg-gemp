package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameModifierEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToTargetFromHandEffect;
import com.gempukku.swccgo.logic.modifiers.ChangeCardSubtypeModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.NotUniqueModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Jabba's Palace
 * Title: Elom
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, Elom allows a Plastoid Armor to deploy on any Rebel or alien at the same mobile site, in addition to its
 * own deployment, and only that armor becomes not unique and immune to Alter for the remainder of the game. (The errata
 * changes every Plastoid Armor for the remainder of the game as soon as an Elom is on table.)
 */
public class Card6_012o extends Card6_012 {
    public Card6_012o() {
        super();
        setGameText("Power +3 at same site as any Imperial. Allows Plastoid Armor to deploy on any Rebel or alien at same mobile site (as if 'stolen'); that armor is not unique and is immune to Alter for remainder of game.");
        setTextState(new TextState("6_12", "Printed",
                "Jabba's Palace printing (Decipher, 29 April 1998)",
                LocalDate.of(1998, 4, 29), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // As printed: Plastoid Armor changes only when it deploys because of Elom (action below)
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        // Plastoid Armor deploys on a character with Elom, so not on Elom himself (as with the current text)
        final Filter wearerFilter = Filters.and(Filters.other(self), Filters.or(Filters.Rebel, Filters.alien), Filters.atSameSite(self));

        // Check condition(s)
        if (GameConditions.isDuringYourPhase(game, self, Phase.DEPLOY)
                && GameConditions.isAtLocation(game, self, Filters.mobile_site)
                && GameConditions.hasInHand(game, playerId, Filters.Plastoid_Armor)
                && GameConditions.canSpot(game, self, wearerFilter)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId);
            action.setText("Deploy Plastoid Armor on a Rebel or alien here");
            // Choose target(s)
            action.appendTargeting(
                    new ChooseCardFromHandEffect(action, playerId, Filters.Plastoid_Armor) {
                        @Override
                        protected void cardSelected(SwccgGame game, PhysicalCard armor) {
                            Filter thatArmor = Filters.samePermanentCardId(armor);
                            // Perform result(s): that armor is now a 'disguise' that is not unique and is immune to Alter
                            action.appendEffect(
                                    new AddUntilEndOfGameModifierEffect(action, new ChangeCardSubtypeModifier(self, thatArmor, CardSubtype.NORMAL), null));
                            action.appendEffect(
                                    new AddUntilEndOfGameModifierEffect(action, new ModifyGameTextModifier(self, thatArmor, ModifyGameTextType.PLASTOID_ARMOR__CHANGE_DEPLOYMENT), null));
                            action.appendEffect(
                                    new AddUntilEndOfGameModifierEffect(action, new NotUniqueModifier(self, thatArmor), null));
                            action.appendEffect(
                                    new AddUntilEndOfGameModifierEffect(action, new ImmuneToTitleModifier(self, thatArmor, Title.Alter), null));
                            action.appendEffect(
                                    new DeployCardToTargetFromHandEffect(action, playerId, thatArmor, wearerFilter));
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }
}
