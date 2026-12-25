package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Lothal: Advanced Projects Laboratory (219_11): older texts.  */
public class Card_219_011_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("trooper", "1_28", "alien", "1_30"), cards("lab", id, "thrawn", "207_30", "project", "219_24", "pryce", "219_7", "project2", "219_25"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("lab"));
        return scn;
    }

    @Test
    public void LothalAdvancedProjectsLaboratoryPrintedText() {
        var lab = start("219_11o").GetDSCard("lab");
        assertTextState(lab, "219_11", "Printed", LocalDate.of(2022, 8, 10));
        assertLocationTexts("Once per game, may [download] TIE Defender Project or Thrawn here.", "If you control with a Rebel, Force drain +1 here.", lab);
    }

    @Test
    public void LothalAdvancedProjectsLaboratoryPrintedDeploysThrawnButNotPryceHereOncePerGame() {
        // TIE Defender Project itself has no GEMP card
        var scn = start("219_11o");
        var lab = scn.GetDSCard("lab");
        ready(scn, DS, Phase.DEPLOY, 8);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("thrawn"), scn.GetDSCard("pryce"));
        scn.DSUseCardAction(lab, "Deploy a card here");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, DS, scn.GetDSCard("thrawn")));
        assertFalse(mayChoose(scn, DS, scn.GetDSCard("pryce")));
        scn.DSChooseCard(scn.GetDSCard("thrawn"));
        scn.PassAllResponses();
        assertAtLocation(lab, scn.GetDSCard("thrawn"));
        scn.SkipToLSTurn();
        ready(scn, DS, Phase.DEPLOY, 8);
        assertFalse(scn.DSCardActionAvailable(lab, "Deploy a card here"));
    }

    @Test
    public void LothalAdvancedProjectsLaboratoryPrintedForceDrainPlusOneIfYouControlWithARebel() {
        for (String character : List.of("trooper", "alien")) {
            var scn = start("219_11o");
            scn.MoveCardsToLocation(scn.GetDSCard("lab"), scn.GetLSCard(character));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(character.equals("trooper") ? 2 : 1, drain(scn, LS, scn.GetDSCard("lab")));
        }
    }
}
