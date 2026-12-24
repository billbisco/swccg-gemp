package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.cards.evaluators.CardMatchesEvaluator;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 8
 * Type: Effect
 * Title: Bargaining Table
 */
public class Card1108_004 extends AbstractNormalEffect {
    public Card1108_004() {
        super(Side.LIGHT, 4, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Bargaining_Table, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_8, Rarity.V);
        setVirtualSuffix(true);
        setLore("The alcoves of Jabba's palace are good places to make deals and place bets. Jabba gets a cut of the profits, of course.");
        setGameText("Deploy on table. Your unique (•) aliens are forfeit +1. Your unique (•) non-smuggler aliens with printed deploy costs greater than or equal to their printed forfeit are deploy -1 and forfeit +1. May [download] one Attark, Crell, Ghoel, Laudica, Leslomy, Loje, or Vul. (Immune to Alter.)");
        addIcons(Icon.JABBAS_PALACE);
        addImmuneToCardTitle(Title.Alter);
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
        modifiers.add(new ForfeitModifier(self, uniqueAliens, new CardMatchesEvaluator(1, 2, costlyNonSmugglers)));
        modifiers.add(new DeployCostModifier(self, costlyNonSmugglers, -1));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OVS__BARGAINING_TABLE__DEPLOY_ALIEN;

        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.DEPLOY)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            Filter aliens = Filters.or(
                    Filters.title(Title.Attark),
                    Filters.titleContains("Crell"),
                    Filters.titleContains("Ghoel"),
                    Filters.titleContains("Laudica"),
                    Filters.titleContains("Leslomy"),
                    Filters.titleContains("Loje"),
                    Filters.titleContains("Vul"));

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy alien from Reserve Deck");
            action.setActionMsg("Deploy Attark, Crell, Ghoel, Laudica, Leslomy, Loje, or Vul from Reserve Deck");
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, aliens, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
