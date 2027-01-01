package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Set 9
 * Type: Effect
 * Title: Stardust
 * Text state: o (Printed, 6 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed opponent loses 2 Force, and Stardust is relocated to Data Vault only when its game text is
 * active: "(for any reason, even if inactive)" was added on 8 October 2022.
 */
public class Card209_018o extends Card209_018 {
    public Card209_018o() {
        super();
        setGameText("Deploy on Data Vault. At any time, may relocate Stardust to your spy present. During your control phase, if on your spy at a battleground you occupy, opponent loses 2 Force. If about to leave table, relocate to Data Vault (if possible). [Immune to Alter.]");
        setTextState(new TextState("209_18", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 9, 6 July 2018)",
                LocalDate.of(2018, 7, 6), LocalDate.of(2020, 10, 15)));
    }

    @Override
    protected int forceLost() {
        return 2;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggersWhenInactiveInPlay(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
