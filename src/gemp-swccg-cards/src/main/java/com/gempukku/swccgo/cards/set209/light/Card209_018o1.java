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
 * Text state: o1 (PC-E1, 15 October 2020; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E1: opponent loses 1 Force; Stardust is still relocated to Data Vault only when its game text is active.
 */
public class Card209_018o1 extends Card209_018 {
    public Card209_018o1() {
        super();
        setGameText("Deploy on Data Vault. At any time, may relocate Stardust to your spy present. During your control phase, if on your spy at a battleground you occupy, opponent loses 1 Force. If about to leave table, relocate to Data Vault (if possible). [Immune to Alter.]");
        setTextState(new TextState("209_18", "PC-E1",
                "Players Committee \"Errata Sheet 2020 October\", official text as of 15 October 2020; the card image is of 14 October 2020",
                LocalDate.of(2020, 10, 15), LocalDate.of(2022, 10, 8)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggersWhenInactiveInPlay(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
