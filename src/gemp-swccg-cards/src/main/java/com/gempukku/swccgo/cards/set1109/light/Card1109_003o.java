package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.cards.conditions.PresentCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayNotBeTargetedByModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.NoBattleDamageModifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Chief Chirpa (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Safe only with another Ewok present; you take no battle damage at Chief Chirpa's Hut while he is there.
 */
public class Card1109_003o extends Card1109_003 {
    public Card1109_003o() {
        super();
        setGameText("Deploys only on Endor. Ewoks on Endor are power +1. May not be targeted by opponent while another Ewok present. While at Chief Chirpa's Hut, you take no battle damage there. Ewok Catapults may also target non-Dark Jedi characters, who are lost instead of crashed.");
        setTextState(new TextState("1109_3", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new PowerModifier(self, Filters.and(Filters.Ewok, Filters.on(Title.Endor)), 1));
        modifiers.add(new ModifyGameTextModifier(self, Filters.title(Title.Ewok_Catapult), ModifyGameTextType.LEGACY__CHIRPA_V__EWOK_CATAPULT_TARGETS_CHARACTERS));
        modifiers.add(new MayNotBeTargetedByModifier(self, new PresentCondition(self, Filters.and(Filters.other(self), Filters.Ewok)), Filters.opponents(self)));
        modifiers.add(new NoBattleDamageModifier(self, Filters.Chief_Chirpas_Hut, new AtCondition(self, Filters.Chief_Chirpas_Hut), self.getOwner()));
        return modifiers;
    }
}
