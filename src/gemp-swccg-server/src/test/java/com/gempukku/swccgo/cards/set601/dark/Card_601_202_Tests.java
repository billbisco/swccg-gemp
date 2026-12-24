package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_202_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pursuit", "5_37"); // Captive Pursuit
                    put("solo", "15_14"); // Solo
                    put("wedge", "15_16"); // Wedge
                }},
                new HashMap<>() {{
                    put("tower", "601_202"); // Cloud City: Security Tower (V)
                    put("methods", "109_7"); // Any Methods Necessary
                    put("despair", "201_28"); // Despair (V)
                    put("aiiii", "5_130"); // Aiiii! Aaa! Agggggggggg!
                    put("fett", "15_157"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloudCitySecurityTowerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tower").getBlueprint();
        assertEquals("Cloud City: Security Tower", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.CLOUD_CITY);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
            add(Keyword.PRISON);
        }});
    }

    private VirtualTableScenario GetPreparedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tower"));
        return scn;
    }

    /** May the pending Dark Side choice from a card pile be made with this card? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void CloudCitySecurityTowerTakesDespairIntoHandWhenAnyMethodsNecessaryPlayed() {
        var scn = GetPreparedScenario();
        var tower = scn.GetDSCard("tower");
        var despair = scn.GetDSCard("despair");
        scn.MoveCardsToDSHand(scn.GetDSCard("methods"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(despair, scn.GetDSCard("fett"));
        scn.DSPlayCard(scn.GetDSCard("methods"), "Activate 1 Force");
        for (int i = 0; i < 4 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(tower)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(tower, "Take Despair into hand from Reserve Deck");
        assertTrue(DSMayChoose(scn, despair));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("fett")));
        scn.DSChooseCard(despair);
        scn.PassAllResponses();
        assertInHand(despair);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("methods"));
    }

    @Test
    public void CloudCitySecurityTowerCancelsAiiii() {
        var scn = GetPreparedScenario();
        var aiiii = scn.GetDSCard("aiiii");
        scn.MoveCardsToDSHand(aiiii);
        scn.gameState().imprisonCharacter(scn.game(), scn.GetLSCard("solo"), scn.GetDSCard("tower"));
        scn.MoveCardsToLocation(scn.GetDSCard("tower"), scn.GetDSCard("fett"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wedge"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSPlayCard(aiiii);
        scn.DSChooseCard(scn.GetLSCard("solo"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, aiiii);
        assertEquals(lost, scn.GetLSLostPileCount());
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void CloudCitySecurityTowerReleasesOneCaptiveForThreeForceOnlyIfOpponentControls() {
        for (boolean controls : new boolean[] {true, false}) {
            var scn = GetPreparedScenario();
            var tower = scn.GetDSCard("tower");
            var solo = scn.GetLSCard("solo");
            scn.MoveCardsToLocation(tower, solo);
            scn.gameState().imprisonCharacter(scn.game(), solo, tower);
            scn.MoveCardsToLocation(tower, scn.GetLSCard("wedge"));
            if (!controls)
                scn.MoveCardsToLocation(tower, scn.GetDSCard("fett"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(3);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(controls, scn.LSCardActionAvailable(tower, "Release a captive"));
            if (controls) {
                int force = scn.GetLSForcePileCount();
                scn.LSUseCardAction(tower, "Release a captive");
                scn.LSChooseCard(solo);
                scn.PassAllResponses();
                assertFalse(solo.isCaptive());
                assertAtLocation(tower, solo);
                assertEquals(force - 3, scn.GetLSForcePileCount());
            }
        }
    }

    @Test
    public void CloudCitySecurityTowerCancelsCaptivePursuit() {
        var scn = GetPreparedScenario();
        var pursuit = scn.GetLSCard("pursuit");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(pursuit);
        scn.MoveCardsToLocation(site, scn.GetDSCard("fett"), scn.GetLSCard("solo"), scn.GetLSCard("wedge"));
        scn.CaptureCardWith(scn.GetDSCard("fett"), scn.GetLSCard("solo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 8 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(pursuit)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(pursuit);
        scn.LSChooseCard(scn.GetLSCard("solo"));
        for (int i = 0; i < 8 && !pursuit.getZone().isLifeForce() && pursuit.getZone() != Zone.TOP_OF_LOST_PILE; ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertInZone(Zone.LOST_PILE, pursuit);
    }
}
