package com.gempukku.swccgo.cards.set1111.light;

import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.SuspendsCardModifier;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Han's Toolkit (V)
 * Text state: o (Original Virtual Set 11 slip (24 December 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Presence Of The Force is suspended too.
 */
public class Card1111_006o extends Card1111_006 {
    public Card1111_006o() {
        super();
        setGameText("Deploy on Han or Falcon. While Han piloting Falcon at a battleground, non-[Immune to Alter] Effects (except Emperor's Power and Search And Destroy) are suspended.");
        setTextState(new TextState("1111_6", "Printed",
                "Original Virtual Set 11 slip (24 December 2005)",
                LocalDate.of(2005, 12, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Filter hanPilotingFalconAtBattleground = Filters.and(Filters.Han, Filters.piloting(Filters.Falcon), Filters.at(Filters.battleground));
        Filter effectsToSuspend = Filters.and(Filters.Effect, Filters.not(Filters.immune_to_Alter),
                Filters.not(Filters.or(Filters.title(Title.Emperors_Power), Filters.title(Title.Search_And_Destroy))));
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new SuspendsCardModifier(self, effectsToSuspend, new OnTableCondition(self, hanPilotingFalconAtBattleground)));
        return modifiers;
    }
}
