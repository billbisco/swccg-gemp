package com.gempukku.swccgo.cards.set5.light;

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
import static org.junit.Assert.assertTrue;

/** Bright Hope */
public class Card_5_086_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_86"); // Bright Hope
                    put("system", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BrightHopeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Bright Hope", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.CLOUD_CITY);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
            add(Keyword.MEDIUM_TRANSPORT);
        }});
        assertEquals(1, card.getPilotCapacity());
        assertEquals(0, card.getPilotOrPassengerCapacity());
        assertEquals(6, card.getPassengerCapacity());
        assertEquals(0, card.getAstromechCapacity());
        assertEquals(0, card.getVehicleCapacity());
        assertEquals(0, card.getStarfighterOrTIECapacity());
        assertEquals(0, card.getCapitalStarshipCapacity());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
        add(ModelType.TRANSPORT);
        }});
    }

    @Test
    public void BrightHopeDeploysForPrintedCostAndPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        var location = scn.GetLSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(location);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("card"), location);
        assertAtLocation(location, scn.GetLSCard("card"));
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertEquals(1, scn.GetLSAbilityAtLocation(location));
        assertEquals(1, scn.GetPower(scn.GetLSCard("card")));
    }

    @Test

    public void BrightHopeDeploysAndMovesLikeStarfighter() {

        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.GetLSCard("card").getBlueprint().isDeploysLikeStarfighter());
        assertTrue(scn.GetLSCard("card").getBlueprint().isMovesLikeStarfighter());
    }
}
