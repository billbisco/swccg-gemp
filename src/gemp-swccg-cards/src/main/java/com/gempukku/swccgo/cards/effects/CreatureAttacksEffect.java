package com.gempukku.swccgo.cards.effects;

import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.effects.AttackEffect;
import com.gempukku.swccgo.logic.effects.choose.ChoosePlayerBySideEffect;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.util.Collection;

/**
 * An effect that has a creature (or the lead creature of a pack) attack a non-creature outside of battle phase. This is a
 * normal attack (Advanced Rulebook, "Attacks - The Steps Of An Attack"): the creature's owner chooses a side of the Force
 * that has a potential target, then one of that side's potential targets is randomly selected.
 */
public class CreatureAttacksEffect extends AbstractSubActionEffect {
    private final PhysicalCard _creature;
    private final boolean _asPack;

    public CreatureAttacksEffect(Action action, PhysicalCard creature) {
        this(action, creature, false);
    }

    /** @param asPack true if a card has the pack attack, which works in every format */
    public CreatureAttacksEffect(Action action, PhysicalCard creature, boolean asPack) {
        super(action);
        _creature = creature;
        _asPack = asPack;
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(SwccgGame game) {
        final SubAction subAction = new SubAction(_action);
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        final String playerId = _creature.getOwner();
                        final Collection<PhysicalCard> targets = Filters.filterActive(game, _creature, SpotOverride.INCLUDE_ALL,
                                Filters.nonCreatureCanBeAttackedByCreature(_creature, false));
                        if (targets.isEmpty()) {
                            return;
                        }
                        boolean yours = Filters.canSpot(targets, game, Filters.your(playerId));
                        boolean opponents = Filters.canSpot(targets, game, Filters.opponents(playerId));
                        if (yours && opponents) {
                            subAction.appendEffect(
                                    new ChoosePlayerBySideEffect(subAction, playerId) {
                                        @Override
                                        protected String getChoiceText() {
                                            return "Choose whose non-creature to attack";
                                        }
                                        @Override
                                        protected void playerChosen(SwccgGame game, String playerChosen) {
                                            attackRandomly(subAction, game, Filters.filter(targets, game, Filters.owner(playerChosen)));
                                        }
                                    });
                        }
                        else {
                            attackRandomly(subAction, game, targets);
                        }
                    }
                });
        return subAction;
    }

    private void attackRandomly(SubAction subAction, SwccgGame game, Collection<PhysicalCard> targets) {
        if (targets.isEmpty()) {
            return;
        }
        PhysicalCard target = GameUtils.getRandomCards(game, targets, 1).get(0);
        game.getGameState().sendMessage(GameUtils.getCardLink(target) + " randomly chosen to be attacked");
        game.getGameState().cardAffectsCard(_creature.getOwner(), _creature, target);
        AttackEffect attack = new AttackEffect(subAction, target, _creature);
        subAction.appendEffect(_asPack ? attack.asPack() : attack);
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return true;
    }
}
