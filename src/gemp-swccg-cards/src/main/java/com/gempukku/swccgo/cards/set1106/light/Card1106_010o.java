package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.cards.conditions.PresentAtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.UsedInterruptModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Hopping Mad (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * While C-3PO is present at a battleground site, Mantellian Savrip may not be canceled at all.
 */
public class Card1106_010o extends Card1106_010 {
    public Card1106_010o() {
        super();
        setGameText("Deploy on non-Episode I Threepio. Once per turn, you may [upload] How Did We Get Into This Mess?, Thank The Maker, We're Doomed, or Mantellian Savrip. Savrip may not be canceled while Threepio is present at a battleground site. You need only lose 3 Force to play Thank The Maker, and it is a Used Interrupt.");
        setTextState(new TextState("1106_10", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotBeCanceledModifier(self, Filters.Mantellian_Savrip, new PresentAtCondition(Filters.and(Filters.C3PO, Filters.hasAttached(self)), Filters.battleground_site)));
        modifiers.add(new UsedInterruptModifier(self, Filters.Thank_The_Maker));
        modifiers.add(new ModifyGameTextModifier(self, Filters.Thank_The_Maker, ModifyGameTextType.LEGACY__THANK_THE_MAKER__TREAT_5_AS_3));
        return modifiers;
    }
}
