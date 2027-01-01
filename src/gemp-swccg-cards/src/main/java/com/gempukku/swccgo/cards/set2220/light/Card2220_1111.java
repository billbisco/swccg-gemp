package com.gempukku.swccgo.cards.set2220.light;

import com.gempukku.swccgo.cards.set1220.light.Card1220_111;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Virtual Block 2
 * Type: Effect
 * Title: Advantage (V)
 * The PC card image of the errata of 2012-09-21 on 1220_111. It prints "opponent's total power is -4" without the "may make" of the
 * announced errata and of the Virtual Cards Master List (the current card), so the reduction is not optional.
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2220_1111 extends Card1220_111 {
    public Card2220_1111() {
        super();
        setGameText("Deploy on your battleground. Once per battle, if opponent's card is hit by a non-[Permanent Weapon] weapon, opponent's total power is -4 (-2 if hit by a lightsaber).");
        setLegacyVersion(new LegacyVersion("1220_111", "PC card image",
                "PC card image with the errata mark (image server folder Virtual2-Light, file dated 2013-02-25)", LocalDate.of(2013, 2, 25), LocalDate.of(2013, 4, 27)));
    }

    @Override
    protected boolean mayDecline() {
        return false;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        String playerId = self.getOwner();
        if (!canReduceOpponentsPower(game, effectResult, self, playerId, gameTextSourceCardId))
            return null;
        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        reduceOpponentsPower(action, game, effectResult, self, playerId);
        return Collections.singletonList(action);
    }
}
