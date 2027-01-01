package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 11
 * Type: Effect
 * Title: Make Ten Men Feel Like A Hundred
 * Text state: o (Printed, 2 August 2019; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed: Saw is a Resistance Agent too and may be taken from Reserve Deck once per game (PC-E2, 14
 * October 2020, dropped both), and Rebel spies are deploy -1 everywhere (PC-E1, 22 March 2020: to Scarif).
 */
public class Card211_029o extends Card211_029 {
    public Card211_029o() {
        super();
        setGameText("If Stardust on table, deploy on table. Saw is a Resistance Agent and spy. Once per game, may [download] Saw. Rebel spies are deploy -1. Once per battle, if you just drew a Rebel spy for destiny, may retrieve 1 Force. Nightfall is canceled. [Immune to Alter.]");
        setTextState(new TextState("211_29", "Printed",
                "PC card image, 2 August 2019 (Virtual Set 11 release); same words on the playtest image of 1 August 2019",
                LocalDate.of(2019, 8, 2), LocalDate.of(2020, 3, 22)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new KeywordModifier(self, Filters.Saw, Keyword.SPY));
        modifiers.add(new KeywordModifier(self, Filters.Saw, Keyword.RESISTANCE_AGENT));
        modifiers.add(rebelSpiesDeployModifier(self));
        return modifiers;
    }

    /** Rebel spies are deploy -1, wherever they deploy. */
    protected Modifier rebelSpiesDeployModifier(PhysicalCard self) {
        return new DeployCostModifier(self, Filters.and(Filters.Rebel, Filters.spy), -1);
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.MAKE_TEN_MEN_FEEL_LIKE_A_HUNDRED__DOWNLOAD_SAW;

        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy Saw from Reserve Deck");
            action.setActionMsg("Deploy Saw from Reserve Deck");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerGameEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.Saw, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
