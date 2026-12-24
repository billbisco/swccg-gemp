package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_009_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("connix", "209_9"); // Lieutenant Kaydel Connix
                    put("transport", "213_58"); // Leia's Resistance Transport
                    put("evacuation", "3_35"); // Evacuation Control
                    put("red6", "208_28"); // Red Squadron 6, a [Resistance] X-wing
                    put("medium", "7_144"); // Medium Bulk Freighter
                    put("falcon", "1_143"); // Millennium Falcon
                    put("xwing", "1_146"); // X-wing
                    put("wedge", "15_16"); // Wedge
                    put("yavin", "1_135"); // Yavin 4
                    put("ruins", "2_68"); // Yavin 4: Massassi Ruins
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LieutenantKaydelConnixStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("connix").getBlueprint();
        assertEquals("Lieutenant Kaydel Connix", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.PILOT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    /** May the pending Light Side choice from a card pile be made with this card? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void LieutenantKaydelConnixAddsTwoToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("connix"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("falcon")));
    }

    @Test
    public void LieutenantKaydelConnixTakesTransportOrEvacuationControlIntoHandForOneForceOncePerGame() {
        var scn = GetScenario();
        var connix = scn.GetLSCard("connix");
        var transport = scn.GetLSCard("transport");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), connix);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToBottomOfLSReserveDeck(transport, scn.GetLSCard("evacuation"), scn.GetLSCard("red6"), scn.GetLSCard("medium"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(connix, "Take a card into hand");
        scn.PassForceUseResponses();
        assertTrue(LSMayChoose(scn, transport));
        assertTrue(LSMayChoose(scn, scn.GetLSCard("evacuation")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("red6")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("medium")));
        scn.LSChooseCard(transport);
        scn.PassAllResponses();
        assertInHand(transport);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(connix, "Take a card into hand"));
    }

    /** Force used to land the X-wing at the Massassi Ruins, or to take off from there, with Connix at this place. */
    private int ForceUsed(boolean landing, String connixLocation) {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        var ruins = scn.GetLSCard("ruins");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(ruins, scn.gameState().getLocationPlacement(scn.game(), ruins, "Yavin 4", null).getFirst());
        scn.MoveCardsToLocation(landing ? yavin : ruins, xwing);
        scn.MoveCardsToLocation(connixLocation == null ? scn.GetLSStartingLocation() : scn.GetLSCard(connixLocation), scn.GetLSCard("connix"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(xwing, landing ? "Land" : "Take off");
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(landing ? ruins : yavin))
            scn.LSChooseCard(landing ? ruins : yavin);
        scn.PassAllResponses();
        assertAtLocation(landing ? ruins : yavin, xwing);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void LieutenantKaydelConnixMakesLandingAndTakingOffToOrFromHereFree() {
        assertEquals(1, ForceUsed(true, null));
        assertEquals(0, ForceUsed(true, "ruins"));
        assertEquals(1, ForceUsed(false, null));
        assertEquals(0, ForceUsed(false, "ruins"));
    }

    @Test
    public void LieutenantKaydelConnixMakesShuttlingToHereFree() {
        assertEquals(0, ForceUsedToShuttle(true));
        assertEquals(1, ForceUsedToShuttle(false));
    }

    /** Force used to shuttle Wedge from the Massassi Ruins to the transport at Yavin 4. */
    private int ForceUsedToShuttle(boolean connix) {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        var ruins = scn.GetLSCard("ruins");
        var wedge = scn.GetLSCard("wedge");
        var transport = scn.GetLSCard("transport");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(ruins, scn.gameState().getLocationPlacement(scn.game(), ruins, "Yavin 4", null).getFirst());
        scn.MoveCardsToLocation(yavin, transport);
        scn.MoveCardsToLocation(ruins, wedge);
        if (connix)
            scn.MoveCardsToLocation(ruins, scn.GetLSCard("connix"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(wedge, "Shuttle");
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(transport))
            scn.LSChooseCard(transport);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(transport, wedge));
        return force - scn.GetLSForcePileCount();
    }
}
