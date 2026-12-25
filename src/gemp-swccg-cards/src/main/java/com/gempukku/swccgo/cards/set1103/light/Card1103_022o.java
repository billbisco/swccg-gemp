package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.ControlsCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.cards.evaluators.PowerEvaluator;
import com.gempukku.swccgo.cards.evaluators.SubtractEvaluator;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.ForceGenerationModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.UseCalculationForDeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Title: They're On Dantooine (V)
 * Text state: o (Original Virtual Set 3 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Takes a squadron into hand for 1 Force each control phase. May be canceled, except by Alter and Point Man.
 */
public class Card1103_022o extends Card1103_022 {
    public Card1103_022o() {
        super();
        setGameText("Deploy on table. Dantooine sites are immune to No Escape. Your Force generation is +1 at each Dantooine site. Once during your control phase, may use 1 Force to [upload] a squadron. While you control a Dantooine site, your squadrons may deploy (deploy cost = squadron's power - 3). (Immune to Point Man.) [Immune to Alter]");
        setTextState(new TextState("1103_22", "Printed",
                "Original Virtual Set 3 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        Condition youControlDantooineSite = new ControlsCondition(self.getOwner(), Filters.Dantooine_site);

        List<Modifier> modifiers = new ArrayList<>();
        modifiers.add(new ImmuneToTitleModifier(self, Filters.Dantooine_site, Title.No_Escape));
        modifiers.add(new ForceGenerationModifier(self, Filters.Dantooine_site, 1, self.getOwner()));
        modifiers.add(new ImmuneToTitleModifier(self, self, "Point Man"));
        modifiers.add(new MayDeployToLocationModifier(self, Filters.and(Filters.your(self), Filters.squadron), youControlDantooineSite, Filters.location));
        modifiers.add(new UseCalculationForDeployCostModifier(self, Filters.and(Filters.your(self), Filters.squadron), youControlDantooineSite, new SubtractEvaluator(new PowerEvaluator(), 3)) {
            @Override
            public String getText(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard self) {
                return "Deploy cost = power - 3";
            }
        });
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.EARLIER_VERSION__SEARCH_1;
        // Check condition(s)
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.CONTROL)
                && GameConditions.canUseForce(game, playerId, 1)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Take squadron into hand from Reserve Deck");
            action.setActionMsg("Take a squadron into hand from Reserve Deck");
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            action.appendCost(
                    new UseForceEffect(action, playerId, 1));
            action.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.squadron, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
