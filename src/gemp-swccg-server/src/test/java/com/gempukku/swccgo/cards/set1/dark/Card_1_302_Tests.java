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

/** Imperial-Class Star Destroyer */
public class Card_1_302_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("system", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                    put("card", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ImperialClassStarDestroyerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Imperial-Class Star Destroyer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertEquals(6, card.getPilotCapacity());
        assertEquals(0, card.getPilotOrPassengerCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(0, card.getAstromechCapacity());
        assertEquals(2, card.getVehicleCapacity());
        assertEquals(4, card.getStarfighterOrTIECapacity());
        assertEquals(0, card.getCapitalStarshipCapacity());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
        add(ModelType.IMPERIAL_CLASS_STAR_DESTROYER);
        }});
    }

    @Test
    public void ImperialClassStarDestroyerDeploysForPrintedCostAndPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        var location = scn.GetLSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(location);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(8);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), location);
        assertAtLocation(location, scn.GetDSCard("card"));
        assertEquals(force - 8, scn.GetDSForcePileCount());
        assertEquals(1, scn.GetDSAbilityAtLocation(location));
        assertEquals(8, scn.GetPower(scn.GetDSCard("card")));
    }
}
