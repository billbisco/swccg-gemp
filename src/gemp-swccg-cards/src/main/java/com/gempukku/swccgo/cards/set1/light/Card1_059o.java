package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ImmuneToWeaponDestinyLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ResetArmorModifier;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Premiere
 * Title: Plastoid Armor
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Plastoid Armor]] and its image (Premiere-L-plastoidarmor-decipher-archive.gif);
 * superseded by the Players Committee Advanced Rulebook 2.0, Appendix A (27 August 2012; not in version 1.7.1 of
 * 2007). As printed, the character gains immunity to weapon destiny &lt; 6 (a weapon whose total weapon destiny is
 * less than 6 has no result), not armor = 5. Otherwise this state plays as the bare card (Card1_059).
 */
public class Card1_059o extends Card1_059 {
    public Card1_059o() {
        super();
        setGameText("Deploy on a Death Star site where a Stormtrooper was just lost. Target one of your characters not on Death Star. When target reaches Utinni Effect, steal 'armor'. Character gains spy skill, power +2, forfeit +2 and immunity to weapon destiny < 6.");
        setTextState(new TextState("1_59", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2012, 8, 27)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.removeIf(modifier -> modifier instanceof ResetArmorModifier);
        Filter targetAttachedTo = Filters.and(Filters.hasAttached(self), Filters.or(Filters.targetedByCardOnTableAsTargetId(self, TargetId.UTINNI_EFFECT_TARGET_1),
                Filters.and(Filters.character, Filters.hasAttached(Filters.and(self, Filters.Effect)))));
        modifiers.add(new ImmuneToWeaponDestinyLessThanModifier(self, targetAttachedTo, 6));
        return modifiers;
    }
}
