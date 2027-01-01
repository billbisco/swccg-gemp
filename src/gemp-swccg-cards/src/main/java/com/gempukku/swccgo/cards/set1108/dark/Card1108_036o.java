package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.HereCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.ResetPowerUntilEndOfTurnEffect;
import com.gempukku.swccgo.logic.effects.RespondableEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.EachBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.ForceGenerationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Hutt Bounty (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Deploys on the Tatooine site where Jabba is; works at related locations while he is there; once each turn makes a character at the same site as a gangster power = 0.
 */
public class Card1108_036o extends Card1108_036 {
    public Card1108_036o() {
        super();
        setGameText("Deploys on a Tatooine site where Jabba is present. While Jabba here, at related locations: your Force generation is +1 and you may add one to your battle destiny draws. Once per turn, you may make a character at the same site as a gangster power = 0 for remainder of turn.");
        addKeywords(Keyword.DEPLOYS_ON_SITE);
        setTextState(new TextState("1108_36", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.Tatooine_site, Filters.sameSiteAs(self, Filters.Jabba));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        Condition jabbaHere = new HereCondition(self, Filters.Jabba);
        modifiers.add(new ForceGenerationModifier(self, Filters.relatedLocation(self), jabbaHere, 1, playerId));
        modifiers.add(new EachBattleDestinyModifier(self, Filters.relatedLocation(self), jabbaHere, 1, playerId));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && GameConditions.canTarget(game, self, Filters.and(Filters.character, Filters.with(self, Filters.gangster)))) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Make a character power = 0");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            action1.appendTargeting(
                    new TargetCardOnTableEffect(action1, playerId, "Choose character", Filters.and(Filters.character, Filters.with(self, Filters.gangster))) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                            action1.addAnimationGroup(targetedCard);
                            action1.allowResponses("Make power = 0 for " + GameUtils.getCardLink(targetedCard),
                                    new RespondableEffect(action1) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            final PhysicalCard finalTarget = action1.getPrimaryTargetCard(targetGroupId);
                                            action1.appendEffect(
                                                    new ResetPowerUntilEndOfTurnEffect(action1, finalTarget, 0));
                                        }
                                    });
                        }
                    });
            actions.add(action1);
        }
        return actions;
    }
}
