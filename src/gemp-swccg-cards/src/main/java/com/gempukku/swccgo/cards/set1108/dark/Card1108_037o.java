package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.HereCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerBattleEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeTargetedByWeaponsModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.MoveCostModifier;
import com.gempukku.swccgo.logic.modifiers.PowerMultiplierModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Jabba The Hutt (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Doubles the power of every other alien in the battle for 2 lost Force; immune to attrition < 4; +2 Force to move.
 */
public class Card1108_037o extends Card1108_037 {
    public Card1108_037o() {
        super();
        setGameText("To move requires +2 Force. Once per game, you may [download] Scum And Villainy. During battle, you may lose 2 Force to cause all other aliens (without a maintenance cost) here to battle at double their power. May not be targeted by weapons while your other unique (•) alien leader here. Immune to attrition < 4.");
        setTextState(new TextState("1108_37", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MoveCostModifier(self, 2));
        modifiers.add(new MayNotBeTargetedByWeaponsModifier(self, new HereCondition(self, Filters.and(Filters.your(self), Filters.other(self), Filters.unique, Filters.alien_leader))));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 4));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId id1 = GameTextActionId.EARLIER_VERSION__SEARCH_ONCE_PER_GAME_1;
        if (GameConditions.isOncePerGame(game, self, id1)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, id1)) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Deploy Scum And Villainy from Reserve Deck");
            action1.appendUsage(
                    new OncePerGameEffect(action1));
            action1.appendEffect(
                    new DeployCardFromReserveDeckEffect(action1, Filters.Scum_And_Villainy, true));
            actions.add(action1);
        }
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (GameConditions.isOncePerBattle(game, self, playerId, gameTextSourceCardId, id2)
                && GameConditions.isInBattle(game, self)) {
            final TopLevelGameTextAction action2 = new TopLevelGameTextAction(self, gameTextSourceCardId, id2);
            action2.setText("Double power of all other aliens here");
            action2.appendUsage(
                    new OncePerBattleEffect(action2));
            action2.appendCost(
                    new LoseForceEffect(action2, playerId, 2, true));
            action2.appendEffect(
                    new AddUntilEndOfBattleModifierEffect(action2,
                            new PowerMultiplierModifier(self, Filters.and(Filters.other(self), Filters.alien, Filters.not(Icon.MAINTENANCE), Filters.participatingInBattle), 2),
                            "Doubles power of all other aliens here"));
            actions.add(action2);
        }
        return actions;
    }
}
