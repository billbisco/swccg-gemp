package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Lothal: Jedi Temple (219_41): older texts.  */
public class Card_219_041_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start() {
        var scn = game(cards("temple", "219_41o", "ezra", "210_14", "luke", "1_19", "town", "219_42"), cards("trooper", "1_194", "vader", "1_168"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("temple"));
        return scn;
    }

    @Test
    public void LothalJediTemplePrintedText() {
        var temple = start().GetLSCard("temple");
        assertTextState(temple, "219_41", "Printed", LocalDate.of(2022, 8, 10));
        assertEquals("Ezra and Kanan deploy -1 here. Unless you occupy, Vader may not deploy here and opponent's characters, vehicles, and starships deploy and move to here for +3 Force.", temple.getBlueprint().getLocationLightSideGameText());
    }

    private int trooperPays(boolean lightOccupies) {
        var scn = start();
        if (lightOccupies) scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        ready(scn, DS, Phase.DEPLOY, 8);
        return pays(scn, DS, scn.GetDSCard("trooper"), scn.GetLSCard("temple"));
    }

    @Test
    public void LothalJediTemplePrintedOpponentsCharactersDeployPlusThreeUnlessYouOccupy() {
        assertEquals(1 + 3, trooperPays(false));
        assertEquals(1, trooperPays(true));
    }

    @Test
    public void LothalJediTemplePrintedOpponentsCharactersMoveHereForPlusThree() {
        var scn = start();
        scn.MoveLocationToTable(scn.GetLSCard("town"));
        scn.MoveCardsToLocation(scn.GetLSCard("town"), scn.GetDSCard("trooper"));
        ready(scn, DS, Phase.MOVE, 6);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard("trooper"), scn.GetLSCard("temple"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("temple"), scn.GetDSCard("trooper"));
        assertEquals(1 + 3, force - scn.GetDSForcePileCount());
    }

    @Test
    public void LothalJediTemplePrintedEzraDeploysMinusOneHere() {
        var scn = start();
        scn.MoveCardsToLSHand(scn.GetLSCard("ezra"));
        ready(scn, LS, Phase.DEPLOY, 8);
        assertEquals(4 - 1, pays(scn, LS, scn.GetLSCard("ezra"), scn.GetLSCard("temple")));
    }
}
