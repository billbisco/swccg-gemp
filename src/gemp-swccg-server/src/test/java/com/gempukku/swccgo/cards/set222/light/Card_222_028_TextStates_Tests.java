package com.gempukku.swccgo.cards.set222.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Twilight Is Upon Me (V) (222_28): older texts.  */
public class Card_222_028_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("twilight", id, "destiny", "221_66", "wokling", "8_42", "prophecy", "208_14", "luke", "1_19", "bay", "7_128", "mobile", "14_48", "dunes", "1_130"), cards("cantina", "1_290"));
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("destiny"));
        return scn;
    }

    @Test
    public void TwilightIsUponMePrintedText() {
        var twilight = start("222_28o").GetLSCard("twilight");
        assertTextState(twilight, "222_28", "Printed", LocalDate.of(2023, 10, 1));
        assertGameText("If His Destiny on table, deploy on table. Unless Wokling on table, your total Force generation is +1. Once per turn, may [download] a mobile docking bay. Once per game, during your move phase, may relocate Luke to same battleground as Prophecy Of The Force. [Immune to Alter.]", twilight);
        assertEquals(1, twilight.getBlueprint().getIconCount(Icon.VIRTUAL_SET_22));
    }

    @Test
    public void TwilightIsUponMePrintedAddsOneToYourForceGenerationUnlessWoklingOnTable() {
        var scn = start("222_28o");
        var query = scn.game().getModifiersQuerying();
        float before = query.getTotalForceGeneration(scn.gameState(), LS);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("twilight"));
        assertEquals(before + 1, query.getTotalForceGeneration(scn.gameState(), LS), 0);
        float withoutWokling = before;
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("wokling"));
        float withWokling = query.getTotalForceGeneration(scn.gameState(), LS);
        scn.MoveOutOfPlay(scn.GetLSCard("twilight"));
        assertEquals(query.getTotalForceGeneration(scn.gameState(), LS), withWokling, 0);
        assertEquals(before, withoutWokling, 0);
    }

    @Test
    public void TwilightIsUponMePrintedRelocatesLukeToProphecysBattlegroundOncePerGame() {
        for (String id : List.of("222_28o", "222_28")) {
            var scn = start(id);
            var luke = scn.GetLSCard("luke");
            var twilight = scn.GetLSCard("twilight");
            scn.MoveLocationToTable(scn.GetDSCard("cantina"));
            scn.MoveCardsToLSSideOfTable(twilight);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
            scn.AttachCardsTo(scn.GetDSCard("cantina"), scn.GetLSCard("prophecy"));
            scn.SkipToLSTurn(Phase.MOVE);
            assertEquals(id.equals("222_28o"), scn.LSCardActionAvailable(twilight, "Relocate Luke"));
            if (id.equals("222_28")) continue;
            int force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(twilight, "Relocate Luke");
            scn.PassAllResponses();
            assertAtLocation(scn.GetDSCard("cantina"), luke);
            assertEquals(force, scn.GetLSForcePileCount());
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
            scn.SkipToDSTurn();
            scn.SkipToLSTurn(Phase.MOVE);
            assertFalse(scn.LSCardActionAvailable(twilight, "Relocate Luke"));
        }
    }
}
