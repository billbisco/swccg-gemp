package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.conditions.PlayCardOptionIdCondition;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;
import com.gempukku.swccgo.logic.modifiers.MayMoveOtherCardsAsReactToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: A New Hope
 * Title: Solomahal
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Solomahal]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed the warrior may 'react' only to an adjacent site, not to any site it could reach. "Any warrior" and
 * "any scout" are either player's, as "any" on other printed Effects (Rycar Ryjerd, Card1_063o); a warrior's own player
 * moves it.
 */
public class Card2_038o extends Card2_038 {
    public Card2_038o() {
        super();
        setGameText("Deploy on any warrior to give that warrior scout skill. That warrior may now move to an adjacent site as a 'react.' OR Deploy on any scout. That scout is power +2 when 'reacting.' (Immune to Alter.)");
        setTextState(new TextState("2_38", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    /** As printed: "any" warrior or scout, so it may also deploy on an opponent's character. */
    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        if (playCardOptionId == PlayCardOptionId.PLAY_CARD_OPTION_1) {
            return Filters.warrior;
        }
        return Filters.scout;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Condition onWarrior = new PlayCardOptionIdCondition(self, PlayCardOptionId.PLAY_CARD_OPTION_1);
        Filter attachedTo = Filters.hasAttached(self);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new KeywordModifier(self, attachedTo, onWarrior, Keyword.SCOUT));
        modifiers.add(new MayMoveOtherCardsAsReactToLocationModifier(self, "Move as 'react'", onWarrior, self.getAttachedTo().getOwner(), attachedTo, Filters.adjacentSite(self)));
        return modifiers;
    }
}
