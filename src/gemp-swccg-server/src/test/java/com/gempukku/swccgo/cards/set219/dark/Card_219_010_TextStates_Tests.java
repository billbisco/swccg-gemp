package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Lothal (219_10): older texts.  */
public class Card_219_010_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("ghost", "207_17", "phantom", "208_27", "hera", "204_3", "luke", "1_19", "xwing", "1_146", "falconUnpiloted", "1_143"),
                cards("lothal", id, "capital", "219_12", "lab", "219_11", "tie", "1_304", "tarkin", "1_179", "st", "1_194", "st2", "1_194", "piett", "215_22", "destroyer", "1_302"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("lothal"));
        return scn;
    }

    @Test
    public void LothalOlderTexts() {
        var o = start("219_10o").GetDSCard("lothal");
        assertTextState(o, "219_10", "Printed", LocalDate.of(2022, 8, 10));
        assertLocationTexts("While you control, at related battleground sites you control with an Imperial leader, your Force drains are +1.", "If Ghost and Phantom piloted here, Force drain +1 here. If no Rebel starships piloted here, Force drain -1 here.", o);
        assertEquals(1, o.getBlueprint().getIconCount(Icon.LIGHT_FORCE));
        var e1 = start("219_10o1").GetDSCard("lothal");
        assertTextState(e1, "219_10", "PC-E1", LocalDate.of(2022, 12, 12));
        assertLocationTexts("While you occupy with an admiral, gains one [Dark Side] icon.", "While you control, opponent occupies with an admiral, or Lothal converted, gains one [Light Side] icon.", e1);
        assertEquals(0, e1.getBlueprint().getIconCount(Icon.LIGHT_FORCE));
        assertEquals(2, e1.getBlueprint().getIconCount(Icon.DARK_FORCE));
        var e2 = start("219_10o2").GetDSCard("lothal");
        assertTextState(e2, "219_10", "PC-E2", LocalDate.of(2023, 3, 6));
        assertLocationTexts("While you occupy, gains one [Dark Side] icon.", "While you occupy, gains one [Light Side] icon. Unless Ghost or Phantom piloted here, Force drain -1 here.", e2);
        assertEquals(1, e2.getBlueprint().getIconCount(Icon.LIGHT_FORCE));
    }

    private int darkDrainAtLab(boolean controlLothal, String character) {
        var scn = start("219_10o");
        scn.MoveLocationToTable(scn.GetDSCard("lab"));
        if (controlLothal) scn.MoveCardsToLocation(scn.GetDSCard("lothal"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetDSCard("lab"), scn.GetDSCard(character));
        scn.SkipToPhase(Phase.CONTROL);
        return drain(scn, DS, scn.GetDSCard("lab"));
    }

    @Test
    public void LothalPrintedAddsToYourForceDrainsAtRelatedBattlegroundSitesWithImperialLeader() {
        assertEquals(1 + 1, darkDrainAtLab(true, "tarkin"));
        assertEquals(1, darkDrainAtLab(true, "st"));
        assertEquals(1, darkDrainAtLab(false, "tarkin"));
    }

    private int lightDrain(String id, String... aboard) {
        var scn = start(id);
        var lothal = scn.GetDSCard("lothal");
        if (List.of(aboard).contains("ghost")) {
            scn.MoveCardsToLocation(lothal, scn.GetLSCard("ghost"));
            scn.BoardAsPilot(scn.GetLSCard("ghost"), scn.GetLSCard("hera"));
        }
        if (List.of(aboard).contains("phantom")) {
            scn.MoveCardsToLocation(lothal, scn.GetLSCard("phantom"));
            scn.BoardAsPilot(scn.GetLSCard("phantom"), scn.GetLSCard("luke"));
        }
        if (List.of(aboard).contains("xwing")) scn.MoveCardsToLocation(lothal, scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return drain(scn, LS, lothal);
    }

    @Test
    public void LothalPrintedForceDrainPlusOneWithGhostAndPhantomPilotedHere() {
        assertEquals(2 + 1, lightDrain("219_10o", "ghost", "phantom"));
        assertEquals(2, lightDrain("219_10o", "ghost"));
        assertEquals(2, lightDrain("219_10o", "xwing"));
    }

    @Test
    public void LothalErrataTwoForceDrainMinusOneUnlessGhostOrPhantomPilotedHere() {
        assertEquals(2 - 1, lightDrain("219_10o2", "xwing"));
        assertEquals(2, lightDrain("219_10o2", "ghost"));
        assertEquals(2, lightDrain("219_10o2", "phantom"));
        assertEquals(2, lightDrain("219_10", "xwing"));
    }

    @Test
    public void LothalErrataOneGainsIconsWithAnAdmiralOrWhileLightSideControls() {
        var scn = start("219_10o1");
        var lothal = scn.GetDSCard("lothal");
        assertEquals(0, scn.GetIconCount(lothal, Icon.LIGHT_FORCE));
        assertEquals(2, scn.GetIconCount(lothal, Icon.DARK_FORCE));
        scn.MoveCardsToLocation(lothal, scn.GetDSCard("destroyer"));
        assertEquals(2, scn.GetIconCount(lothal, Icon.DARK_FORCE));
        assertEquals(0, scn.GetIconCount(lothal, Icon.LIGHT_FORCE));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("piett"));
        assertEquals(3, scn.GetIconCount(lothal, Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(lothal, Icon.LIGHT_FORCE));

        scn = start("219_10o1");
        scn.MoveCardsToLocation(scn.GetDSCard("lothal"), scn.GetLSCard("xwing"));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("lothal"), Icon.LIGHT_FORCE));
        scn.MoveCardsToLocation(scn.GetDSCard("lothal"), scn.GetDSCard("tie"));
        assertEquals(0, scn.GetIconCount(scn.GetDSCard("lothal"), Icon.LIGHT_FORCE));
    }

    @Test
    public void LothalErrataOneGainsLightSideIconWhileConverted() {
        var scn = game(cards("lightLothal", "219_38"), cards("lothal", "219_10o1"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("lightLothal"));
        scn.MoveCardsToDSHand(scn.GetDSCard("lothal"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("lothal"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("lothal"));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("lothal"), Icon.LIGHT_FORCE));
    }

    @Test
    public void LothalErrataTwoGainsLightSideIconWhileYouOccupy() {
        var scn = start("219_10o2");
        var lothal = scn.GetDSCard("lothal");
        assertEquals(1, scn.GetIconCount(lothal, Icon.LIGHT_FORCE));
        scn.MoveCardsToLocation(lothal, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        assertEquals(2, scn.GetIconCount(lothal, Icon.LIGHT_FORCE));
        assertEquals(3, scn.GetIconCount(lothal, Icon.DARK_FORCE));
    }
}
