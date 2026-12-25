package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** TIE Advanced x1 */
public class Card_1_303_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("system", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                    put("card", "1_303"); // TIE Advanced x1
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TIEAdvancedX1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("TIE Advanced x1", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
        }});
        assertEquals(0, card.getPilotCapacity());
        assertEquals(0, card.getPilotOrPassengerCapacity());
        assertEquals(0, card.getPassengerCapacity());
        assertEquals(0, card.getAstromechCapacity());
        assertEquals(0, card.getVehicleCapacity());
        assertEquals(0, card.getStarfighterOrTIECapacity());
        assertEquals(0, card.getCapitalStarshipCapacity());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
        add(ModelType.TIE_ADVANCED_X1);
        }});
    }

    @Test
    public void TIEAdvancedX1DeploysForPrintedCostAndPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        var location = scn.GetLSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(location);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(2);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), location);
        assertAtLocation(location, scn.GetDSCard("card"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertEquals(1, scn.GetDSAbilityAtLocation(location));
        assertEquals(2, scn.GetPower(scn.GetDSCard("card")));
    }
}
