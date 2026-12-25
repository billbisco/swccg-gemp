package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.cards.conditions.InBattleAtCondition;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayTargetAdjacentSiteModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Premiere
 * Title: Blaster Scope
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Blaster Scope]] and its image (Premiere-D-blasterscope-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, it deploys only on an Imperial Blaster or Blaster Rifle card, and allows the adjacent-site target only during a battle where the scope is present.
 * Otherwise this state plays as the bare card (Card1_199).
 */
public class Card1_199o extends Card1_199 {
    public Card1_199o() {
        super();
        setGameText("Deploy on an Imperial Blaster or Blaster Rifle. Where present during battle, scope allows that weapon to target any character or vehicle at an adjacent site.");
        setTextState(new TextState("1_199", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.your(self), Filters.or(Filters.title("Imperial Blaster"), Filters.title("Blaster Rifle")));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayTargetAdjacentSiteModifier(self, Filters.hasAttached(self), new InBattleAtCondition(self, Filters.site)));
        return modifiers;
    }
}
