package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Disarmed
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Disarmed]] and its image (Premiere-D-disarmed-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, the characters with weapons only have to be at the same site, so a character aboard a vehicle there counts too; the errata says present.
 * Otherwise this state plays as the bare card (Card1_214).
 */
public class Card1_214o extends Card1_214 {
    public Card1_214o() {
        super();
        setGameText("If both players have a character with a weapon at same site, deploy on that opponent's character during any control phase (even opponent's control phase). Character loses weapon, is power -1 and may no longer carry weapons. (Immune to Alter.)");
        setTextState(new TextState("1_214", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.opponents(self), Filters.character_with_a_weapon, Filters.canBeTargetedBy(self, TargetingReason.TO_BE_DISARMED),
                Filters.at(Filters.sameSiteAs(self, Filters.and(Filters.your(self), Filters.character_with_a_weapon))));
    }
}
