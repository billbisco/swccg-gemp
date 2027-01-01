package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inReserveDeck;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Mustafar as first printed (210_39o): takes a Mustafar site from Reserve Deck for 1 Force once per turn; Vader
 * adds no Force icons.
 */
public class Card_210_039_TextStates_Tests {
    private static VirtualTableScenario withMustafar(String mustafar) {
        var scn = start("", "mustafar=" + mustafar + " castle=209_50 platform=216_9 cantina=1_290 custom=1_306 vader=1_168");
        scn.MoveLocationToTable(scn.GetDSCard("mustafar"));
        return scn;
    }

    @Test
    public void MustafarPrintedTextTakesAMustafarSiteFromReserveDeckForOneForce() {
        //test1: a Mustafar site only, 1 Force; test2: once per turn; test3: not the current card
        var scn = withMustafar("210_39o");
        var mustafar = scn.GetDSCard("mustafar");
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        inReserveDeck(scn, scn.GetDSCard("castle"), scn.GetDSCard("platform"), scn.GetDSCard("cantina"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(mustafar, "Deploy a Mustafar site");
        for (int i = 0; i < 6 && !mayChoose(scn, DS, scn.GetDSCard("castle")); i++)
            step(scn);
        assertTrue(mayChoose(scn, DS, scn.GetDSCard("platform")));
        assertFalse(mayChoose(scn, DS, scn.GetDSCard("cantina")));
        scn.DSChooseCard(scn.GetDSCard("castle"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("castle"));
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(mustafar, "Deploy a Mustafar site")); //test2
        scn = withMustafar("210_39");
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("mustafar"), "Mustafar site")); //test3
    }

    private static int icons(VirtualTableScenario scn, Icon icon) {
        return scn.game().getModifiersQuerying().getIconCount(scn.gameState(), scn.GetDSCard("mustafar"), icon);
    }

    @Test
    public void MustafarPrintedTextGainsNoForceIconsFromVader() {
        for (String id : new String[]{"210_39", "210_39o"}) {
            var scn = withMustafar(id);
            var mustafar = scn.GetDSCard("mustafar");
            scn.MoveCardsToLocation(mustafar, scn.GetDSCard("custom"));
            scn.BoardAsPilot(scn.GetDSCard("custom"), scn.GetDSCard("vader"));
            assertEquals(id, id.equals("210_39") ? 3 : 2, icons(scn, Icon.DARK_FORCE));
            assertEquals(id, id.equals("210_39") ? 2 : 1, icons(scn, Icon.LIGHT_FORCE));
        }
    }

    @Test
    public void MustafarPrintedTextState() {
        var mustafar = withMustafar("210_39o").GetDSCard("mustafar").getBlueprint();
        assertEquals("210_39", mustafar.getTextState().currentId());
        assertEquals("Printed", mustafar.getTextState().label());
        assertEquals(LocalDate.of(2019, 1, 7), mustafar.getTextState().printedOn());
        assertEquals("Once per turn, may use 1 Force to [download] a Mustafar site.", mustafar.getLocationDarkSideGameText());
        assertEquals("While Vader on table, unless Amidala at a Mustafar location, Force drain -1 here.", mustafar.getLocationLightSideGameText());
    }
}
