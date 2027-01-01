package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Jabba's Palace
 * Title: Taym Dren-garen
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, while Taym is at Audience Chamber your Tusken Raiders are also "not limited to four per site": the limit
 * printed on Tusken Raider (1_196o). The errata dropped it with that limit, so it makes a difference only for the
 * printed Tusken Raider.
 */
public class Card6_124o extends Card6_124 {
    public Card6_124o() {
        super();
        setLore("Instigator of several Sand People raids on Tatooine. Keeps the Tusken Raiders well supplied so they can keep the local authorities distracted from Jabba's activities.");
        setGameText("When on Tatooine, may cancel any result of Krayt Dragon Bones. While at Audience Chamber, all your Tusken Raiders are power = 3, forfeit +2 and not limited to four per site.");
        setTextState(new TextState("6_124", "Printed",
                "Jabba's Palace printing (Decipher, 29 April 1998)",
                LocalDate.of(1998, 4, 29), LocalDate.of(2002, 1, 29)));
    }

    /**
     * Determines if a Tusken Raider may ignore its printed limit of four at one site.
     * @param game the game
     * @param tuskenRaider the Tusken Raider
     * @return true if its owner has this Taym Dren-garen active at Audience Chamber
     */
    public static boolean isNotLimitedToFourPerSite(SwccgGame game, PhysicalCard tuskenRaider) {
        for (PhysicalCard taym : Filters.filterActive(game, tuskenRaider, Filters.and(Filters.your(tuskenRaider), Filters.title("Taym Dren-garen"), Filters.at(Filters.Audience_Chamber)))) {
            if (taym.getBlueprint() instanceof Card6_124o && !game.getModifiersQuerying().isGameTextCanceled(game.getGameState(), taym)) {
                return true;
            }
        }
        return false;
    }
}
