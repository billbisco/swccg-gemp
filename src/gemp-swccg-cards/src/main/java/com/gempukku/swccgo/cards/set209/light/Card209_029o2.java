package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameModifierEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 9
 * Type: Objective
 * Title: They Have No Idea We're Coming / Until We Win, Or The Chances Are Spent
 * Text state: o2 (PC-E2, 15 October 2020; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E2: takes any Rebel starship except Home One or the [Reflections III] Falcon from Reserve Deck (the current
 * card: Rogue One or a corvette), and Taking Them With Us may be deployed.
 */
public class Card209_029o2 extends Card209_029 {
    public Card209_029o2() {
        super();
        setGameText("Deploy Scarif system, Data Vault (with Stardust there), and Massassi War Room. For remainder of game, you may not deploy Jedi. Baze, Chirrut, and Rebel troopers are spies. While this side up, once per turn, may [download] a Rebel starship (except Home One or [Reflections III] Falcon) or a Scarif site. Flip this card if you control two Scarif locations.");
        addIcons(Icon.PREMIUM);
        setTextState(new TextState("209_29", "PC-E2",
                "Players Committee \"Errata Sheet 2020 October\", official text as of 15 October 2020; the card image is of 14 October 2020; same words on the images of March 2022",
                LocalDate.of(2020, 10, 15), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected RequiredGameTextTriggerAction getGameTextAfterDeploymentCompletedAction(String playerId, SwccgGame game, final PhysicalCard self, final int gameTextSourceCardId) {
        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);

        // You may not deploy Jedi (Taking Them With Us is not named by this text state).
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new MayNotDeployModifier(self, Filters.Jedi, playerId), null));

        // Baze, Chirrut, and Rebel troopers are spies.
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new KeywordModifier(self, Filters.or(Filters.Chirrut, Filters.Baze, Filters.and(Filters.Rebel, Filters.trooper)), Keyword.SPY), null));
        return action;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.THEY_HAVE_NO_IDEA_WERE_COMING__DOWNLOAD_SITE_OR_STARSHIP;

        // Check condition(s)
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            Filter starshipOrSite = Filters.or(Filters.Scarif_site, Filters.and(Filters.Rebel_starship, Filters.not(Filters.Home_One),
                    Filters.not(Filters.and(Icon.REFLECTIONS_III, Filters.Falcon))));

            TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy starship or location from Reserve Deck");
            action.setActionMsg("Deploy a Rebel starship (except Home One or [Reflections III] Falcon) or a Scarif site from Reserve Deck");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, starshipOrSite, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
