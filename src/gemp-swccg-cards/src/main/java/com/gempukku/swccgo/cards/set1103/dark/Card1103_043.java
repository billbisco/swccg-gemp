package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.cards.AbstractAlien;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.asking.AskHint;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RespondableEffect;
import com.gempukku.swccgo.logic.effects.choose.StealCardIntoHandFromLostPileEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.Collections;
import java.util.List;

/**
 * Set: Virtual Set 3: Revolution
 * Type: Character
 * Subtype: Alien
 * Title: Reegesk
 */
public class Card1103_043 extends AbstractAlien {
    public Card1103_043() {
        super(Side.DARK, 3, 1, 1, 1, 3, Title.Reegesk, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_3, Rarity.V);
        setVirtualSuffix(true);
        setLore("Ranat thief and scavenger from Aralia. Regularly trades with Jawas. Adept at pilfering items without alerting the owner. Willing to steal anything, even trash.");
        setGameText("During opponent's turn, if present at a battleground site, may steal a device, droid, starfighter, vehicle, or weapon in opponent's Lost Pile into your hand.");
        addIcons(Icon.A_NEW_HOPE);
        addKeywords(Keyword.THIEF, Keyword.SCAVENGER);
        setSpecies(Species.RANAT);
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__REEGESK_V__STEAL_FROM_LOST_PILE;
        final Filter stealFilter = Filters.or(Filters.device, Filters.droid, Filters.starfighter, Filters.vehicle, Filters.weapon);

        if (GameConditions.isOpponentsTurn(game, playerId)
                && GameConditions.isPresentAt(game, self, Filters.battleground_site)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canStealCardsFromLostPile(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setOpponentMeant(game.getOpponent(playerId));
            action.setText("Steal card from Lost Pile");
            action.setAskHint(AskHint.MOMENT);
            action.setActionMsg("Steal a device, droid, starfighter, vehicle, or weapon from opponent's Lost Pile into hand");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Allow response(s) (e.g. Shoo! Shoo! canceling the attempt to steal)
            action.allowResponses("Steal a device, droid, starfighter, vehicle, or weapon from opponent's Lost Pile into hand",
                    new RespondableEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            action.appendEffect(
                                    new StealCardIntoHandFromLostPileEffect(action, playerId, stealFilter));
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }
}
