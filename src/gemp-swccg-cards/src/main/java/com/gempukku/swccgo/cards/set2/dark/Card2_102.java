package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.cards.AbstractAlien;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromLostPileEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeStackedCardIntoHandEffect;

import java.util.LinkedList;
import java.util.List;


/**
 * Set: A New Hope
 * Type: Character
 * Subtype: Alien
 * Title: Reegesk
 */
public class Card2_102 extends AbstractAlien {
    public Card2_102() {
        super(Side.DARK, 3, 3, 1, 1, 3, Title.Reegesk, Uniqueness.UNIQUE, ExpansionSet.A_NEW_HOPE, Rarity.U2);
        setLore("Ranat thief and scavenger from Aralia. Regularly trades with Jawas. Adept at pilfering items without alerting the owner. Willing to steal anything, even trash.");
        setGameText("Once each turn during your control phase, may lose 1 Force to search through opponent's Lost Pile or Crash Site Memorial and take one vehicle, droid, weapon or device into your hand to use as your own.");
        addIcons(Icon.A_NEW_HOPE);
        addKeywords(Keyword.THIEF, Keyword.SCAVENGER);
        setSpecies(Species.RANAT);
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.REEGESK__TAKE_CARD_FROM_OPPONENTS_LOST_PILE_OR_CRASH_SITE_MEMORIAL;

        // Check condition(s)
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.CONTROL)) {
            String opponent = game.getOpponent(playerId);
            Filter filter = Filters.or(Filters.vehicle, Filters.droid, Filters.weapon, Filters.device);
            Filter crashSiteMemorialFilter = Filters.and(Filters.opponents(self), Filters.Crash_Site_Memorial, Filters.hasStacked(filter));

            List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
            if (GameConditions.canTakeCardsIntoHandFromOpponentsLostPile(game, playerId, self, gameTextActionId)) {

                final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
                action.setText("Take card from Lost Pile");
                action.setActionMsg("Take a vehicle, droid, weapon, or device into hand from opponent's Lost Pile");
                // Update usage limit(s)
                action.appendUsage(
                        new OncePerPhaseEffect(action));
                // Pay cost(s)
                action.appendCost(
                        new LoseForceEffect(action, playerId, 1, true));
                // Perform result(s)
                action.appendEffect(
                        new TakeCardIntoHandFromLostPileEffect(action, playerId, opponent, filter, false) {
                            @Override
                            protected void cardTakenIntoHand(PhysicalCard card) {
                                // Achievements (report only): Reegesk took this card from the opponent's Lost Pile.
                                AchievementListener listener = game.getAchievementListener();
                                if (listener != null)
                                    listener.onCardFact(game, playerId, "reegesk-take", card);
                            }
                        });
                actions.add(action);
            }

            // Check condition(s)
            if (GameConditions.canSpot(game, self, crashSiteMemorialFilter)) {

                final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
                action.setText("Take card from Crash Site Memorial");
                // Update usage limit(s)
                action.appendUsage(
                        new OncePerPhaseEffect(action));
                // Pay cost(s)
                action.appendCost(
                        new LoseForceEffect(action, playerId, 1, true));
                // Perform result(s)
                action.appendEffect(
                        new TakeStackedCardIntoHandEffect(action, playerId, crashSiteMemorialFilter, filter));
                action.appendEffect(
                        new PassthruEffect(action) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                // Achievements (report only): Reegesk took a card from the opponent's Crash Site Memorial.
                                AchievementListener listener = game.getAchievementListener();
                                if (listener != null)
                                    listener.onCardFact(game, playerId, "reegesk-take", self);
                            }
                        });
                actions.add(action);
            }
            return actions;
        }
        return null;
    }
}
