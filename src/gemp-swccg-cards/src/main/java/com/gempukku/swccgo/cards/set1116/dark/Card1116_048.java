package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.AttachedCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AttachCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;

import java.util.Collections;
import java.util.List;

/**
 * Set: Virtual Set 16: Revenge Of The Sith
 * Type: Effect
 * Title: Order 66 (V)
 */
public class Card1116_048 extends AbstractNormalEffect {
    public Card1116_048() {
        this(ExpansionSet.VIRTUAL_ORIGINAL_SET_16);
        addIcons(Icon.CORUSCANT);
        setVirtualSuffix(true);
    }

    /** The same card in another set (the Virtual Block 5 printing 1250_20, which has no [Coruscant] icon). */
    protected Card1116_048(ExpansionSet expansionSet) {
        super(Side.DARK, 7, PlayCardZoneOption.ATTACHED, "Order 66", Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setLore("Hologram.");
        setGameText("Deploy on Sidious. If with [Virtual Set 16] Expand The Empire during your control phase: relocate this card to an [Episode I] Jedi at a battleground or Senate (otherwise, retrieve 1 Force). If on a Jedi, add one battle destiny here, and if that Jedi just lost, relocate this card to Sidious.");
        addKeyword(Keyword.HOLOGRAM);
        addIcons(Icon.EPISODE_I);
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.Sidious;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        return Collections.<Modifier>singletonList(new AddsBattleDestinyModifier(self, new AttachedCondition(self, Filters.Jedi), 1));
    }

    /** The Expand The Empire that this printing names: [Virtual Set 16]. */
    protected Filter expandTheEmpire() {
        return Filters.and(Filters.Expand_The_Empire, new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().getExpansionSet() == ExpansionSet.VIRTUAL_ORIGINAL_SET_16;
            }
        });
    }

    private Filter relocationTargets(PhysicalCard self) {
        return Filters.and(Icon.EPISODE_I, Filters.Jedi, Filters.at(Filters.or(Filters.battleground, Filters.Galactic_Senate)),
                Filters.not(Filters.sameCardId(self.getAttachedTo())));
    }

    private boolean canRelocate(SwccgGame game, PhysicalCard self) {
        return self.getAttachedTo() != null
                && GameConditions.canSpot(game, self, Filters.and(Filters.here(self), expandTheEmpire()))
                && GameConditions.canSpot(game, self, relocationTargets(self));
    }

    private void resolveControl(Action action, String owner, PhysicalCard self, SwccgGame game) {
        if (!canRelocate(game, self)) {
            action.appendEffect(new RetrieveForceEffect(action, owner, 1));
            return;
        }
        action.appendEffect(new ChooseCardOnTableEffect(action, owner, "Choose an Episode I Jedi at a battleground or Senate",
                relocationTargets(self)) {
            @Override
            protected void cardSelected(PhysicalCard target) {
                action.appendEffect(new AttachCardFromTableEffect(action, self, target));
            }
        });
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(String playerId, SwccgGame game,
                                                                    PhysicalCard self, int sourceId) {
        if (!GameConditions.isOnceDuringYourPhase(game, self, playerId, sourceId, Phase.CONTROL)) return null;
        TopLevelGameTextAction action = new TopLevelGameTextAction(self, sourceId);
        action.setText(canRelocate(game, self) ? "Relocate Order 66 to an Episode I Jedi" : "Retrieve 1 Force with Order 66");
        action.appendUsage(new OncePerPhaseEffect(action));
        resolveControl(action, playerId, self, game);
        return List.of(action);
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult result,
                                                                                   PhysicalCard self, int sourceId) {
        String owner = self.getOwner();
        if (!TriggerConditions.isEndOfYourPhase(game, self, result, Phase.CONTROL)
                || !GameConditions.isOnceDuringYourPhase(game, self, owner, sourceId, Phase.CONTROL)) return null;
        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, sourceId);
        action.setText(canRelocate(game, self) ? "Relocate Order 66 to an Episode I Jedi" : "Retrieve 1 Force with Order 66");
        resolveControl(action, owner, self, game);
        return List.of(action);
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextLeavesTableRequiredTriggers(SwccgGame game,
            EffectResult result, PhysicalCard self, int sourceId) {
        if (!(result instanceof LostCardFromTableResult loss) || loss.getCard() != self) return null;
        PhysicalCard bearer = loss.getFromAttachedTo();
        if (bearer == null || !Filters.Jedi.accepts(game, bearer)
                || GameUtils.getZoneFromZoneTop(bearer.getZone()) != Zone.LOST_PILE) return null;
        PhysicalCard sidious = Filters.findFirstActive(game, self, Filters.and(Filters.your(self), Filters.Sidious));
        if (sidious == null) return null;

        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, sourceId);
        action.setText("Relocate Order 66 to Sidious");
        action.appendEffect(new PassthruEffect(action) {
            @Override
            protected void doPlayEffect(SwccgGame game) {
                if (GameUtils.getZoneFromZoneTop(self.getZone()) == Zone.LOST_PILE
                        && Filters.onTable.accepts(game, sidious)) {
                    GameState state = game.getGameState();
                    state.sendMessage(GameUtils.getCardLink(self) + " relocates to " + GameUtils.getCardLink(sidious));
                    state.removeCardFromZone(self);
                    state.attachCard(self, sidious);
                }
            }
        });
        return List.of(action);
    }
}
