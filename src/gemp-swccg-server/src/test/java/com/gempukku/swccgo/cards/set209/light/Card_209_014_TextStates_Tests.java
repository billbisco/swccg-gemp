package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertArrayEquals;

/**
 * Yoxgit (V) as first printed (209_14o): "Maz's Palace" is no location, so at Maz's Castle he costs his full
 * deploy and gets no power.
 */
public class Card_209_014_TextStates_Tests {
    private static int[] costAndPowerAt(String yoxgit, String site) {
        var scn = start("yoxgit=" + yoxgit + " castle=211_38 guest=5_80", "palace=6_162");
        var location = site.equals("palace") ? scn.GetDSCard(site) : scn.GetLSCard(site);
        scn.MoveLocationToTable(location);
        scn.MoveCardsToLSHand(scn.GetLSCard("yoxgit"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("yoxgit"), location);
        assertAtLocation(location, scn.GetLSCard("yoxgit"));
        return new int[]{pile - scn.GetLSForcePileCount(), scn.GetPower(scn.GetLSCard("yoxgit"))};
    }

    @Test
    public void YoxgitPrintedTextIsNotFreeNorStrongerAtMazsCastle() {
        assertArrayEquals(new int[]{0, 3}, costAndPowerAt("209_14", "castle"));
        assertArrayEquals(new int[]{2, 1}, costAndPowerAt("209_14o", "castle"));
    }

    @Test
    public void YoxgitPrintedTextIsFreeAndStrongerAtJabbasPalaceAndCloudCity() {
        assertArrayEquals(new int[]{0, 3}, costAndPowerAt("209_14o", "palace"));
        assertArrayEquals(new int[]{0, 3}, costAndPowerAt("209_14o", "guest"));
    }

    @Test
    public void YoxgitPrintedTextState() {
        var scn = start("yoxgit=209_14o", "");
        assertState(scn.GetLSCard("yoxgit").getBlueprint(), "209_14", "Printed", LocalDate.of(2018, 7, 6), "Deploys free to (and power +2 at) a Cloud City, Jabba's Palace, or Maz's Palace location. Once per turn, if you just drew an alien (or [Independent] starship) for destiny, may take that card into hand to cancel and redraw that destiny.");
    }
}
