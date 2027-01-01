package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Special Edition
 * Title: Intruder Missile
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, the missile deploys on any "YT-class freighter", so also on a YT-2400 such as Outrider; the errata limits it to
 * the YT-1300 Transport. GEMP has no YT-class model type, so the class is read from the card's title and lore.
 */
public class Card7_159o extends Card7_159 {
    public Card7_159o() {
        super();
        setGameText("Deploy on your B-wing, Z-95, YT-class freighter or Falcon. May target a capital starship for free. Draw destiny. Add 3 if that capital starship was targeted by another weapon this turn. Target hit if total destiny > defense value. After firing, place Missile in Used Pile.");
        setTextState(new TextState("7_159", "Printed",
                "Special Edition printing (Decipher, November 1998)",
                LocalDate.of(1998, 11, 1), LocalDate.of(2013, 4, 16)));
    }

    private static Filter deploysOnFilter() {
        // As printed: any YT-class freighter (YT-1300, YT-2400), not only the YT-1300 Transport
        return Filters.or(Filters.B_wing, Filters.Z_95, Filters.YT_1300_Transport, Filters.Outrider,
                Filters.and(Filters.starship, Filters.or(Filters.loreContains("YT-1300"), Filters.loreContains("YT-2400"))), Filters.Falcon);
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.your(self), deploysOnFilter());
    }

    @Override
    protected Filter getGameTextValidToUseWeaponFilter(final SwccgGame game, final PhysicalCard self) {
        return deploysOnFilter();
    }
}
