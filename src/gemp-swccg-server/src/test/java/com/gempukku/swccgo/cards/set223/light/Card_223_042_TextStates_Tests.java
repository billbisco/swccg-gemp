package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Passage To The Alderaan System (223_42): older texts.  */
public class Card_223_042_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("passage", id, "falcon", "1_143", "han", "1_11", "falconAnh", "220_7", "falcon7", "204_35", "leia", "1_17", "tatooine", "1_127"),
                cards("destroyer", "1_302", "kessel", "1_288"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("passage"));
        return scn;
    }

    @Test
    public void PassageToTheAlderaanSystemPrintedText() {
        var passage = start("223_42o").GetLSCard("passage");
        assertTextState(passage, "223_42", "Printed", LocalDate.of(2024, 7, 20));
        assertGameText("If Stolen Data Tapes on table, deploy on table. Once per game, may simultaneously deploy non-[Episode VII] Falcon and non-[Episode VII] Han (for -1 Force each) from hand and/or Reserve Deck; reshuffle. At Tatooine system, Imperial starships may not have their deploy cost modified. [Immune to Alter.]", passage);
    }

    @Test
    public void PassageToTheAlderaanSystemPrintedDeploysFalconAndHanForOneLessEach() {
        // The Premiere cards have no [A New Hope] icon, which the current text needs
        var scn = start("223_42o");
        var passage = scn.GetLSCard("passage");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        scn.MoveCardsToLSHand(falcon, scn.GetLSCard("falcon7"));
        ready(scn, LS, Phase.DEPLOY, 8);
        scn.MoveCardsToTopOfLSReserveDeck(han);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(passage, "Deploy a starfighter and pilot");
        assertTrue(mayChoose(scn, LS, falcon));
        assertFalse(mayChoose(scn, LS, scn.GetLSCard("falcon7")));
        scn.LSChooseCard(falcon);
        scn.LSChooseCards(falcon, han);
        scn.PassAllResponses();
        if (mayChoose(scn, LS, scn.GetLSCard("tatooine"))) scn.LSChooseCard(scn.GetLSCard("tatooine"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), falcon);
        assertTrue(scn.IsAboardAsPilot(falcon, han));
        assertEquals(3 - 1 + 3 - 1, force - scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(passage));
    }

    private int destroyerPays(String id) {
        var scn = start(id);
        scn.MoveCardsToDSHand(scn.GetDSCard("destroyer"));
        scn.ApplyAdHocModifier(new DeployCostModifier(scn.GetDSStartingLocation(), Filters.Star_Destroyer, -2));
        ready(scn, DS, Phase.DEPLOY, 12);
        return pays(scn, DS, scn.GetDSCard("destroyer"), scn.GetLSCard("tatooine"));
    }

    @Test
    public void PassageToTheAlderaanSystemPrintedStopsDeployCostModifiersForImperialStarshipsAtTatooine() {
        assertEquals(8, destroyerPays("223_42o"));
        assertEquals(8 - 2, destroyerPays("223_42"));
    }

    @Test
    public void PassageToTheAlderaanSystemPrintedDoesNotTakeAGeneralOrSenatorIntoHand() {
        var scn = start("223_42o");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("leia"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("passage"), "Take card into hand"));
    }
}
