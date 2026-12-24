package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Strike Planning (V): the first published text (221_6o), another card altogether than today's (221_6). */
public class Card_221_006_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String objective) {
        var scn = table(cards("planning=221_6o", "bare=221_6", "mothma=8_22", "madine=8_14", "leia=1_17", "obiwan=201_4", "ben=1_21", "tapes=203_14", "dune=1_130", "salm=9_9"),
                cards("storm=1_194"), StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, outside("anh=215_17", "team=8_78"), StartingSetup.NoDSShields);
        if (objective != null) scn.MoveCardsToSideOfTable(scn.GetLSCard(objective));
        return scn;
    }

    @Test
    public void StrikePlanningOriginalText() {
        identity("221_6o", "Printed", "If an [A New Hope] objective on table, deploy on table. Twice per game, may [upload] Mon Mothma or any general. During your first turn, while Stolen Data Tapes at Dune Sea, [Set 1] Obi-Wan deploys -6 there. [Immune to Alter.]",
                Icon.EFFECT, Icon.DEATH_STAR_II, Icon.VIRTUAL_SET_21);
    }

    @Test
    public void StrikePlanningOriginalDeploysWithANewHopeObjectiveInsteadOfRebelStrikeTeam() {
        for (String objective : new String[]{"anh", "team", null}) {
            var scn = start(objective);
            scn.MoveCardsToLSHand(scn.GetLSCard("planning"), scn.GetLSCard("bare"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals("anh".equals(objective), scn.LSDeployAvailable(scn.GetLSCard("planning")));
            assertEquals("team".equals(objective), scn.LSDeployAvailable(scn.GetLSCard("bare")));
        }
    }

    @Test
    public void StrikePlanningOriginalTakesMonMothmaOrAnyGeneralIntoHandTwicePerGame() {
        //test1: not another leader; test2: twice; test3: not a third time
        var scn = start("anh");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("planning"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("mothma"), scn.GetLSCard("madine"), scn.GetLSCard("salm"), scn.GetLSCard("leia"));
        for (String name : List.of("mothma", "madine")) {
            scn.LSUseCardAction(scn.GetLSCard("planning"), "Take card into hand");
            for (int i = 0; i < 10 && !mayChoose(scn, LS, scn.GetLSCard(name)); i++) step(scn);
            refuse(mayChoose(scn, LS, scn.GetLSCard("salm")) || mayChoose(scn, LS, scn.GetLSCard("leia"))); //test1
            scn.LSChooseCard(scn.GetLSCard(name));
            settle(scn);
            assertInHand(scn.GetLSCard(name)); //test2
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("planning"), "Take card into hand")); //test3
    }

    @Test
    public void StrikePlanningOriginalMakesSetOneObiWanDeploySixLessToDuneSeaWithTheTapesInYourFirstTurn() {
        //test1: first turn, tapes there; test2: another Obi-Wan or another site; test3: tapes elsewhere; test4: second turn
        var scn = start("anh");
        var dune = scn.GetLSCard("dune");
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("planning"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(5, deployCost(scn, scn.GetLSCard("obiwan"), dune), E); //test3
        scn.AttachCardsTo(dune, scn.GetLSCard("tapes"));
        float ben = deployCost(scn, scn.GetLSCard("ben"), scn.GetLSStartingLocation());
        assertEquals(0, deployCost(scn, scn.GetLSCard("obiwan"), dune), E); //test1
        assertEquals(5, deployCost(scn, scn.GetLSCard("obiwan"), scn.GetLSStartingLocation()), E); //test2
        assertEquals(ben, deployCost(scn, scn.GetLSCard("ben"), dune), E);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(5, deployCost(scn, scn.GetLSCard("obiwan"), dune), E); //test4
    }
}
