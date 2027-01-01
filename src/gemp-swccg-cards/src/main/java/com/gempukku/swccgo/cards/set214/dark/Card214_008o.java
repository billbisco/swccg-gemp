package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotMoveToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set 14: Palpatine, Emperor Returned
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 * Superseded by the Players Committee errata sheet (12 December 2022).
 */
public class Card214_008o extends Card214_008 {
    public Card214_008o() {
        super();
        setGameText("Never deploys or moves (even if carried) to a location with a [Light Side] icon. Once per turn, may draw bottom card of your Force Pile. Once per game, if about to be lost, may take him into hand. Immune to attrition.");
        setTextState(new TextState("214_8", "Printed",
                "PC card image, 18 March 2021",
                LocalDate.of(2021, 3, 18), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        return Collections.singletonList(new MayNotDeployToLocationModifier(self, Filters.forceIcon(self, Icon.LIGHT_FORCE)));
    }

    @Override
    protected List<Modifier> getGameTextWhileInPlayEvenIfGameTextCanceledModifiers(SwccgGame game, PhysicalCard self) {
        return Collections.singletonList(new MayNotMoveToLocationModifier(self, Filters.or(self, Filters.hasAttachedWithRecursiveChecking(self)), Filters.forceIcon(self, Icon.LIGHT_FORCE)));
    }
}
