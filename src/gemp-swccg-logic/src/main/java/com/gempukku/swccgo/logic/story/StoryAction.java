package com.gempukku.swccgo.logic.story;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.AbstractTopLevelRuleAction;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

/** Something a story lets a player do on top of SWCCG, free of charge: take over a ship, leave with a friend. */
class StoryAction extends AbstractTopLevelRuleAction {
    private boolean _done;

    StoryAction(PhysicalCard shownOn, String playerId, String text, final StoryRules.What what, final Integer cardId) {
        super(shownOn, playerId);
        setText(text);
        appendEffect(new PassthruEffect(this) {
            @Override
            protected void doPlayEffect(SwccgGame game) {
                _done = true;
                what.happen(game, cardId);
            }
        });
    }

    @Override
    public Effect nextEffect(SwccgGame game) {
        return getNextEffect();
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return _done;
    }
}
