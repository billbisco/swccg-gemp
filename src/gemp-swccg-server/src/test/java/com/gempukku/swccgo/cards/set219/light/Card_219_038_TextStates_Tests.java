package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Lothal (219_38): older texts.  */
public class Card_219_038_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("lothal", id, "ghost", "207_17", "hera", "204_3", "luke", "1_19", "ship", "207_15", "falcon", "1_143", "xwing", "1_146"),
                cards("darkLothal", "219_10", "chimaera", "219_2", "thrawn", "10_40", "destroyer", "1_302", "tie", "1_304", "tarkin", "1_179", "vader", "1_168"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("lothal"));
        return scn;
    }

    @Test
    public void LothalOlderTexts() {
        var o = start("219_38o").GetLSCard("lothal");
        assertTextState(o, "219_38", "Printed", LocalDate.of(2022, 8, 10));
        assertLocationTexts("Unless Chimaera or Thrawn here, Force drain -1 here.", "Ghost deploys -2 here. While Ghost piloted here, opponent's battle destiny draws are -1 here.", o);
        var e1 = start("219_38o1").GetLSCard("lothal");
        assertTextState(e1, "219_38", "PC-E1", LocalDate.of(2022, 12, 12));
        assertLocationTexts("Unless Thrawn here, Force drain -1 here and This Is MY Ship! is [Immune to Sense]. While Lothal converted, gains one [Dark Side] icon.", "Hera deploys -1 here. Once per game, may [upload] This Is MY Ship!", e1);
    }

    /** Ghost and Hera deploy here together. */
    private int ghostAndHeraPay(String id) {
        var scn = start(id);
        scn.MoveCardsToLSHand(scn.GetLSCard("ghost"), scn.GetLSCard("hera"));
        ready(scn, LS, Phase.DEPLOY, 9);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("ghost"));
        for (int i = 0; i < 10 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            if (scn.GetLSCard("hera").getZone() == Zone.HAND && mayChoose(scn, LS, scn.GetLSCard("hera"))) scn.LSChooseCard(scn.GetLSCard("hera"));
            else if (mayChoose(scn, LS, scn.GetLSCard("lothal"))) scn.LSChooseCard(scn.GetLSCard("lothal"));
            else step(scn);
        }
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("ghost"), scn.GetLSCard("hera")));
        assertAtLocation(scn.GetLSCard("lothal"), scn.GetLSCard("ghost"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void LothalOlderTextsMakeGhostOrHeraDeployForLess() {
        // Ghost's own game text already makes it deploy -2 to Lothal, so with the printed text it is free
        assertEquals((3 - 2) + 4, ghostAndHeraPay("219_38"));
        assertEquals(0 + 4, ghostAndHeraPay("219_38o"));
        assertEquals((3 - 2) + (4 - 1), ghostAndHeraPay("219_38o1"));
    }

    private int darkDrain(String id, String starship, String pilot) {
        var scn = start(id);
        scn.MoveCardsToLocation(scn.GetLSCard("lothal"), scn.GetDSCard(starship));
        if (pilot != null) scn.BoardAsPilot(scn.GetDSCard(starship), scn.GetDSCard(pilot));
        scn.SkipToPhase(Phase.CONTROL);
        return drain(scn, DS, scn.GetLSCard("lothal"));
    }

    @Test
    public void LothalOlderTextsForceDrainMinusOneUnlessChimaeraOrThrawnHere() {
        assertEquals(2 - 1, darkDrain("219_38o", "destroyer", null));
        assertEquals(2, darkDrain("219_38o", "chimaera", null));
        assertEquals(2, darkDrain("219_38o", "destroyer", "thrawn"));
        assertEquals(2 - 1, darkDrain("219_38o1", "chimaera", null));
        assertEquals(2, darkDrain("219_38o1", "destroyer", "thrawn"));
        assertEquals(2, darkDrain("219_38", "destroyer", null));
    }

    private int darkDestiny(boolean ghostPiloted) {
        var scn = start("219_38o");
        var lothal = scn.GetLSCard("lothal");
        scn.MoveCardsToLocation(lothal, scn.GetLSCard("ghost"), scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
        if (ghostPiloted) scn.BoardAsPilot(scn.GetLSCard("ghost"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSStartBattleAndSkipToWeaponsSegment(lothal);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        stepUntil(scn, scn::IsReachedDamageSegment);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void LothalPrintedOpponentsBattleDestinyMinusOneWhileGhostPilotedHere() {
        assertEquals(darkDestiny(false) - 1, darkDestiny(true));
    }

    @Test
    public void LothalErrataOneTakesThisIsMyShipIntoHandOncePerGame() {
        var scn = start("219_38o1");
        var lothal = scn.GetLSCard("lothal");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("ship"));
        scn.LSUseCardAction(lothal, "This Is MY Ship!");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("ship"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("ship"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(lothal, "This Is MY Ship!"));
    }

    @Test
    public void LothalErrataOneMakesThisIsMyShipImmuneToSenseUnlessThrawnHere() {
        var scn = start("219_38o1");
        var query = scn.game().getModifiersQuerying();
        assertTrue(query.isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("ship"), Title.Sense));
        scn.MoveCardsToLocation(scn.GetLSCard("lothal"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("thrawn"));
        assertFalse(query.isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("ship"), Title.Sense));
    }
}
