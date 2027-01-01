package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.cards.AbstractImmediateEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.InPlayDataSetCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayCardAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AttachCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.EachTrainingDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotAttemptJediTestsModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Dagobah
 * Type: Effect
 * Subtype: Immediate
 * Title: At Peace
 */
public class Card4_019 extends AbstractImmediateEffect {
    public Card4_019() {
        super(Side.LIGHT, 3, PlayCardZoneOption.ATTACHED, "At Peace", Uniqueness.UNIQUE, ExpansionSet.DAGOBAH, Rarity.R);
        setLore("To recover from the strenuous Jedi training routine and revitalize the mind and body, an apprentice must rest to be calm and at peace.");
        setGameText("Deploy on an apprentice at the beginning of your turn. Apprentice may not attempt Jedi Tests until end of your next turn. At any time, may relocate Immediate Effect from apprentice to a Jedi Test. Apprentice adds 3 to training destiny of this test. (Immune to Control.)");
        addIcons(Icon.DAGOBAH);
        addImmuneToCardTitle(Title.Control);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotAttemptJediTestsModifier(self, getRestingApprenticeFilter(self), new InPlayDataSetCondition(self)));
        modifiers.add(new EachTrainingDestinyModifier(self, Filters.hasAttached(self),  3));
        return modifiers;
    }

    /** The apprentice this was deployed on (remembered when this is relocated to a Jedi Test before the rest is over). */
    private static Filter getRestingApprenticeFilter(PhysicalCard self) {
        final int permCardId = self.getPermanentCardId();
        return new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                PhysicalCard self = gameState.findCardByPermanentId(permCardId);
                PhysicalCard attachedTo = self.getAttachedTo();
                WhileInPlayData data = self.getWhileInPlayData();
                PhysicalCard remembered = data != null ? data.getPhysicalCard() : null;
                PhysicalCard apprentice = remembered != null ? remembered : attachedTo;
                return apprentice != null && Filters.sameCardId(apprentice).accepts(gameState, modifiersQuerying, physicalCard);
            }
        };
    }

    @Override
    protected List<PlayCardAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.isStartOfYourTurn(game, effectResult, self)
            && GameConditions.canSpot(game, self, SpotOverride.INCLUDE_ALL, Filters.apprentice)) {
            PlayCardAction action = getPlayCardAction(playerId, game, self, self, true, 0, null, null, null, null, null, false, 0, Filters.apprentice, null);
            if (action != null) {
                self.setWhileInPlayData(new WhileInPlayData((float) game.getGameState().getPlayersLatestTurnNumber(playerId)));
                return Collections.singletonList(action);
            }
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggersAlwaysWhenInPlay(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        String playerId = self.getOwner();
        // Check condition(s)
        if (GameConditions.cardHasWhileInPlayDataSet(self)
                && TriggerConditions.isEndOfYourTurn(game, effectResult, playerId)
                && GameConditions.isTurnNumber(game, Math.round(self.getWhileInPlayData().getFloatValue()) + 1)) {
            self.setWhileInPlayData(null);
        }
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (!GameConditions.isAttachedTo(game, self, Filters.Jedi_Test)
                && GameConditions.canSpot(game, self, getJediTestFilter())) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId);
            action.setText("Relocate to a Jedi Test");
            // Choose target(s)
            action.appendTargeting(
                    new ChooseCardOnTableEffect(action, playerId, "Choose Jedi Test", getJediTestFilter()) {
                        @Override
                        protected void cardSelected(final PhysicalCard jediTest) {
                            action.addAnimationGroup(jediTest);
                            action.setActionMsg("Relocate " + GameUtils.getCardLink(self) + " to " + GameUtils.getCardLink(jediTest));
                            // Perform result(s)
                            action.appendEffect(
                                    new PassthruEffect(action) {
                                        @Override
                                        protected void doPlayEffect(SwccgGame game) {
                                            // The apprentice still may not attempt Jedi Tests until the rest is over
                                            if (GameConditions.cardHasWhileInPlayDataSet(self))
                                                self.setWhileInPlayData(new WhileInPlayData(self.getWhileInPlayData().getFloatValue(), self.getAttachedTo()));
                                        }
                                    });
                            action.appendEffect(
                                    new AttachCardFromTableEffect(action, self, jediTest));
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }

    protected static Filter getJediTestFilter() {
        return Filters.and(Filters.Jedi_Test, Filters.not(Filters.completed_Jedi_Test));
    }
}
