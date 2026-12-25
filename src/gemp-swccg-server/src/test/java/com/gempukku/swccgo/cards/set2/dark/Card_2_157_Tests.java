package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Mobquet A-1 Deluxe Floater */
public class Card_2_157_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "2_157"); // Mobquet A-1 Deluxe Floater
                    put("hunter", "2_85"); // Danz Borin
                    put("thief", "2_102"); // Reegesk
                    put("jabba", "6_109"); // Jabba The Hutt
                    put("vader", "1_168"); // Darth Vader
                    put("cantina", "1_290"); // Tatooine: Cantina
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MobquetA1DeluxeFloaterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Mobquet A-1 Deluxe Floater", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SCOMP_LINK);
            add(Icon.A_NEW_HOPE);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
            add(Keyword.LANDSPEEDER);
        }});
    }

    /** The vehicle, driven by the given character, and the force it costs to move it from the Cantina to Marketplace. */
    private int GetForceUsedToMove(VirtualTableScenario scn, PhysicalCardImpl driver) {
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), driver);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard("card"), scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void MobquetA1DeluxeFloaterMovesForFreeWithBountyHunterAboard() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(0, GetForceUsedToMove(scn, scn.GetDSCard("hunter")));
    }

    @Test
    public void MobquetA1DeluxeFloaterMovesForFreeWithJabbaAboard() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(0, GetForceUsedToMove(scn, scn.GetDSCard("jabba")));
    }

    @Test
    public void MobquetA1DeluxeFloaterUsesOneForceToMoveWithoutJabbaOrBountyHunterAboard() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1, GetForceUsedToMove(scn, scn.GetDSCard("vader")));
    }

    @Test
    public void MobquetA1DeluxeFloaterMayAddOneDriverAndOnePassenger() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        assertEquals(1, scn.GetPassengerCapacity(scn.GetDSCard("card")));
    }

    /** Light Side starts a battle at Marketplace against the given character with the vehicle at the Cantina. */
    private void BattleNextToVehicle(VirtualTableScenario scn, PhysicalCardImpl defender) {
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), defender);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
    }

    @Test
    public void MobquetA1DeluxeFloaterMayMoveForFreeAsReactToBattleWhereThiefIsParticipating() {
        var scn = GetScenario();
        scn.StartGame();
        BattleNextToVehicle(scn, scn.GetDSCard("thief"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void MobquetA1DeluxeFloaterMayNotReactToBattleWithoutThiefSmugglerOrBountyHunter() {
        var scn = GetScenario();
        scn.StartGame();
        BattleNextToVehicle(scn, scn.GetDSFiller(1));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
