package com.gempukku.swccgo.cards.set502.dark;

import com.gempukku.swccgo.cards.AbstractImperial;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToLocationFromReserveDeckEffect;

import java.util.Collections;
import java.util.List;

/**
 * Set: Campaign
 * Type: Character
 * Subtype: Imperial
 * Title: Captain Kosh
 */
public class Card502_002 extends AbstractImperial {
    public Card502_002() {
        super(Side.DARK, 2, 3, 2, 3, 4, "Captain Kosh", Uniqueness.UNIQUE, ExpansionSet.CAMPAIGN, Rarity.PM);
        setLore("Leader of the sandtroopers at the Mos Eisley docks. Writes his reports before he asks his questions.");
        setGameText("Once per turn, during your deploy phase, may deploy one Sandtrooper from Reserve Deck to same site; reshuffle.");
        hideFromDeckBuilder(); // only the story campaigns have it
        addIcons(Icon.WARRIOR);
        addKeywords(Keyword.LEADER);
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(String playerId, SwccgGame game, PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.CAPTAIN_KOSH__DOWNLOAD_SANDTROOPER;

        if (GameConditions.isDuringYourPhase(game, self, Phase.DEPLOY)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.isAtLocation(game, self, Filters.site)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId, "Sandtrooper")) {
            TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy Sandtrooper from Reserve Deck");
            action.setActionMsg("Deploy a Sandtrooper from Reserve Deck");
            action.appendUsage(new OncePerTurnEffect(action));
            action.appendEffect(new DeployCardToLocationFromReserveDeckEffect(action, Filters.title("Sandtrooper"), Filters.sameSite(self), true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
