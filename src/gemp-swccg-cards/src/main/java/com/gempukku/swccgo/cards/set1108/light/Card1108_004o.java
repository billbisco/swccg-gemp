package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.cards.evaluators.CardMatchesEvaluator;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToLocationFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Bargaining Table (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Bigger bonuses (forfeit +2, +3 and deploy -2), and the alien deploys free to a Jabba's Palace site.
 * Superseded by the Players Committee sheet of Virtual Set 8 (text of 4 December 2006).
 */
public class Card1108_004o extends Card1108_004 {
    public Card1108_004o() {
        super();
        setGameText("Deploy on table. Your unique (•) aliens are forfeit +2. Your unique (•) non-smuggler aliens whose printed deploy costs are greater than or equal to their printed forfeit are deploy -2 and forfeit +1. Once per turn, you may [download] Attark, Crell, Ghoel, Laudica, Leslomy, Loje, or Vul (for free if to a Jabba's Palace site). [Immune to Alter]");
        setTextState(new TextState("1108_4", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Filter uniqueAliens = Filters.and(Filters.your(self), Filters.unique, Filters.alien);
        Filter printedDeployAtLeastForfeit = new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                Float deploy = physicalCard.getBlueprint().getDeployCost();
                Float forfeit = physicalCard.getBlueprint().getForfeit();
                return deploy != null && forfeit != null && deploy >= forfeit;
            }
        };

        List<Modifier> modifiers = new LinkedList<Modifier>();
        Filter costlyNonSmugglers = Filters.and(uniqueAliens, Filters.not(Filters.smuggler), printedDeployAtLeastForfeit);
        modifiers.add(new ForfeitModifier(self, uniqueAliens, new CardMatchesEvaluator(2, 3, costlyNonSmugglers)));
        modifiers.add(new DeployCostModifier(self, costlyNonSmugglers, -2));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        boolean mayDeploy = GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.EARLIER_VERSION__SEARCH_1)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.EARLIER_VERSION__SEARCH_2);
        GameTextActionId id1 = GameTextActionId.EARLIER_VERSION__SEARCH_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && mayDeploy && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, id1)) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Deploy alien from Reserve Deck");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            action1.appendEffect(
                    new DeployCardFromReserveDeckEffect(action1, Filters.or(Filters.title(Title.Attark), Filters.titleContains("Crell"), Filters.titleContains("Ghoel"), Filters.titleContains("Laudica"), Filters.titleContains("Leslomy"), Filters.titleContains("Loje"), Filters.titleContains("Vul")), true));
            actions.add(action1);
        }
        GameTextActionId id2 = GameTextActionId.EARLIER_VERSION__SEARCH_2;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id2)
                && mayDeploy && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, id2)) {
            final TopLevelGameTextAction action2 = new TopLevelGameTextAction(self, gameTextSourceCardId, id2);
            action2.setText("Deploy alien free to a Jabba's Palace site from Reserve Deck");
            action2.appendUsage(
                    new OncePerTurnEffect(action2));
            action2.appendEffect(
                    new DeployCardToLocationFromReserveDeckEffect(action2, Filters.or(Filters.title(Title.Attark), Filters.titleContains("Crell"), Filters.titleContains("Ghoel"), Filters.titleContains("Laudica"), Filters.titleContains("Leslomy"), Filters.titleContains("Loje"), Filters.titleContains("Vul")), Filters.Jabbas_Palace_site, true, true));
            actions.add(action2);
        }
        return actions;
    }
}
