package com.gempukku.swccgo.cards.set106.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.SetWhileInPlayDataEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Premium (Official Tournament Sealed Deck)
 * Title: Rebel Trooper Recruit
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, the recruit adds 1 to the power of one non-unique Rebel warrior present all the time it is there, not for the
 * remainder of a turn once per turn. With more than one such warrior present the first one deployed gets it until you
 * choose another (GEMP lets you change the choice once per turn).
 */
public class Card106_006o extends Card106_006 {
    public Card106_006o() {
        super();
        setGameText("Deploys free to same site as a Rebel leader. Adds 1 to power of one non-unique Rebel warrior present. When forfeited at same site as a Rebel 'veteran' (a leader or non-recruit trooper), also satisfies all remaining attrition against you.");
        setTextState(new TextState("106_6", "Printed",
                "Official Tournament Sealed Deck printing (Decipher, May 1998)",
                LocalDate.of(1998, 5, 1), LocalDate.of(2017, 5, 31)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        // As printed: adds 1 to power of one non-unique Rebel warrior present all the time
        modifiers.add(new PowerModifier(self, assistedWarrior(self, warriorFilter(self)), 1));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        final Filter otherWarriorFilter = Filters.and(warriorFilter(self), Filters.not(assistedWarrior(self, warriorFilter(self))));

        // Check condition(s)
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId)
                && GameConditions.canTarget(game, self, otherWarriorFilter)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId);
            action.setText("Add 1 to another warrior's power instead");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Choose target(s)
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose warrior", otherWarriorFilter) {
                        @Override
                        protected void cardTargeted(int targetGroupId, final PhysicalCard targetedCard) {
                            action.addAnimationGroup(targetedCard);
                            // Allow response(s)
                            action.allowResponses("Add 1 to " + GameUtils.getCardLink(targetedCard) + "'s power",
                                    new UnrespondableEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            // Perform result(s)
                                            action.appendEffect(
                                                    new SetWhileInPlayDataEffect(action, self, new WhileInPlayData(targetedCard)));
                                        }
                                    }
                            );
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }

    private static Filter warriorFilter(PhysicalCard self) {
        return Filters.and(Filters.non_unique, Filters.Rebel, Filters.warrior, Filters.present(self));
    }

    /**
     * Accepts the one warrior that the card adds power to: the one last chosen while it is still a possible one, otherwise
     * the first possible one on table. (Also used by the printed Stormtrooper Cadet.)
     */
    public static Filter assistedWarrior(PhysicalCard self, final Filter possibleWarriors) {
        final int permCardId = self.getPermanentCardId();
        return new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                if (!possibleWarriors.accepts(gameState, modifiersQuerying, physicalCard))
                    return false;
                PhysicalCard self = gameState.findCardByPermanentId(permCardId);
                PhysicalCard chosen = self.getWhileInPlayData() != null ? self.getWhileInPlayData().getPhysicalCard() : null;
                PhysicalCard assisted = null;
                for (PhysicalCard possible : Filters.filterActive(gameState.getGame(), self, possibleWarriors)) {
                    if (chosen != null && possible.getCardId() == chosen.getCardId())
                        return possible.getCardId() == physicalCard.getCardId();
                    if (assisted == null || possible.getCardId() < assisted.getCardId())
                        assisted = possible;
                }
                return assisted != null && assisted.getCardId() == physicalCard.getCardId();
            }
        };
    }
}
