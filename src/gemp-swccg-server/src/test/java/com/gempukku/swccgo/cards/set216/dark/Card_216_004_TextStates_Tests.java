package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextOnSideOfLocationModifier;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.siteInfo;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.onTable;
import static org.junit.Assert.assertEquals;

/** Coruscant: The Works: original text (2021) and the side of the current text. */
public class Card_216_004_TextStates_Tests {
    @Test
    public void CoruscantTheWorksOriginalText() {
        siteInfo("216_4o", "Printed", LocalDate.of(2021, 9, 3),
                "If opponent's [Special Edition] objective on table, gains one [Light Side] icon and Force drain +2 here.",
                "May [download] non-[Theed Palace] Sidious here.");
    }

    @Test
    public void CoruscantTheWorksObjectiveTextIsLightSideTextOriginallyAndDarkSideTextNow() {
        for (String id : new String[]{"216_4o", "216_4"}) {
            // Hunt Down And Destroy The Jedi, a [Special Edition] objective
            var scn = scenario("D:works=" + id, "D:x=1_194", "L:luke=1_19");
            var works = scn.GetDSCard("works");
            scn.StartGame();
            scn.MoveLocationToTable(works);
            assertEquals(0, scn.GetIconCount(works, Icon.LIGHT_FORCE));
            onTable(scn, scn.DS, "7_297");
            scn.MoveCardsToLocation(works, scn.GetLSCard("luke"));
            var query = scn.game().getModifiersQuerying();
            assertEquals(id, 1, scn.GetIconCount(works, Icon.LIGHT_FORCE));
            float withObjective = query.getForceDrainAmount(scn.gameState(), works, scn.LS);
            // Cancel the game text on the Light Side of The Works
            scn.ApplyAdHocModifier(new CancelsGameTextOnSideOfLocationModifier(scn.GetDSStartingLocation(), works, scn.LS));
            var x = scn.GetDSCard("x");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), x);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSExecuteAdHocEffect(x, new LoseCardFromTableEffect(new TopLevelGameTextAction(x, x.getCardId()), x)); // table changed
            settle(scn);
            boolean original = id.endsWith("o");
            assertEquals(id, original ? 0 : 1, scn.GetIconCount(works, Icon.LIGHT_FORCE));
            assertEquals(id, withObjective - (original ? 2 : 0), query.getForceDrainAmount(scn.gameState(), works, scn.LS), 0.001);
        }
    }
}
