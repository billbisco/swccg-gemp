package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.modifiers.MayNotPlayModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Sunsdown (V)
 * Text state: o (Original Virtual Set 2 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * You may not play Dark Hours; an opponent's Dark Hours is not canceled.
 */
public class Card1102_046o extends Card1102_046 {
    public Card1102_046o() {
        super();
        setGameText("Deploy on table. Once per game target a system. At related sites, \"nighttime conditions\" are in effect and spies deploy -2. You may not play Dark Hours. (Immune to Alter.)");
        setTextState(new TextState("1102_46", "Printed",
                "Original Virtual Set 2 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.add(new MayNotPlayModifier(self, Filters.title(Title.Dark_Hours), self.getOwner()));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(final SwccgGame game, Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
