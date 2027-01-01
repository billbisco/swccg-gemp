package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 211_54 against the current card. */
public class Card_211_054_TextStates_Tests {
    @Test
    public void CyborgConstructPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "211_54o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "211_54", "Printed", LocalDate.of(2019, 8, 2),
                "Deploy on an alien of ability < 3. While at a Scomp link, Computer Interface is a Used Interrupt, and once per turn may use 1 Force to [upload] Computer Interface. Once per turn, if on Lobot, may [download] a trooper here.");
        assertEquals(4, card.getDestiny(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.DEVICE, Icon.CLOUD_CITY, Icon.VIRTUAL_SET_11));
    }

    private static VirtualTableScenario lobotAtScompLink(String construct, boolean inEnclosedVehicle) {
        var scn = started(cards("construct", construct, "lobot", "200_19", "interface", "5_40", "docking", "1_129", "landspeeder", "1_151"), cards());
        scn.MoveLocationToTable(scn.GetLSCard("docking"));
        if (inEnclosedVehicle) {
            scn.MoveCardsToLocation(scn.GetLSCard("docking"), scn.GetLSCard("landspeeder"));
            scn.BoardAsPassenger(scn.GetLSCard("landspeeder"), scn.GetLSCard("lobot"));
        }
        else
            scn.MoveCardsToLocation(scn.GetLSCard("docking"), scn.GetLSCard("lobot"));
        scn.AttachCardsTo(scn.GetLSCard("lobot"), scn.GetLSCard("construct"));
        ready(scn, LS, 5, Phase.CONTROL);
        return scn;
    }

    @Test
    public void CyborgConstructPrintedWorksAtAScompLinkAlsoInAnEnclosedVehicle() {
        for (String id : new String[]{"211_54o", "211_54"}) {
            for (boolean enclosed : new boolean[]{false, true}) {
                var scn = lobotAtScompLink(id, enclosed);
                assertEquals(!enclosed || id.equals("211_54o"), scn.LSCardActionAvailable(scn.GetLSCard("construct"), "Upload Computer Interface"));
            }
        }
    }

    @Test
    public void CyborgConstructPrintedTakesComputerInterfaceAndMakesItAUsedInterrupt() {
        var scn = lobotAtScompLink("211_54o", true);
        var computerInterface = scn.GetLSCard("interface");
        scn.MoveCardsToTopOfLSReserveDeck(computerInterface);
        scn.LSUseCardAction(scn.GetLSCard("construct"), "Upload Computer Interface");
        choose(scn, LS, computerInterface);
        scn.PassAllResponses();
        assertInHand(computerInterface);
        stepTo(scn, LS, Phase.CONTROL);
        scn.LSPlayCard(computerInterface);
        for (int i = 0; i < 30 && computerInterface.getZone() == Zone.VOID; i++)
            step(scn);
        settle(scn);
        assertInZone(Zone.USED_PILE, computerInterface);
    }
}
