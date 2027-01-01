package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("farmer", "7_33");
                    put("lars", "1_132");
                    put("cantina", "1_128");
                    put("crell", "6_2");
                    put("vaporator", "1_41");
                    put("hydroponics", "1_37");
                    put("caller", "1_34");
                }},
                new HashMap<>() {{
                    put("chamber", "6_162");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MoistureFarmerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("farmer").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Light Side deploys the farmer to the site for exactly this much Force. */
    private void LSDeploysFarmer(VirtualTableScenario scn, PhysicalCardImpl site, int cost) {
        var farmer = scn.GetLSCard("farmer");
        scn.MoveCardsToLSHand(farmer);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(farmer, site);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void MoistureFarmerDeploysForOneLessToExteriorTatooineSite() {
        var scn = GetScenario();

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        LSDeploysFarmer(scn, site, 1);
    }

    @Test
    public void MoistureFarmerDeploysForOneLessToFarm() {
        var scn = GetScenario();
        var lars = scn.GetLSCard("lars");

        scn.StartGame();
        scn.MoveLocationToTable(lars);
        LSDeploysFarmer(scn, lars, 1);
    }

    @Test
    public void MoistureFarmerDeploysForFullCostToInteriorTatooineSite() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        LSDeploysFarmer(scn, cantina, 2);
    }

    @Test
    public void MoistureFarmerDeploysForFullCostElsewhere() {
        var scn = GetScenario();

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        LSDeploysFarmer(scn, chasm, 2);
    }

    @Test
    public void MoistureFarmerPowerAndForfeitPlusOneWhenArdonCrellAtAudienceChamber() {
        var scn = GetScenario();
        //test1: not while he is elsewhere
        var farmer = scn.GetLSCard("farmer");
        var crell = scn.GetLSCard("crell");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(site, farmer, crell);
        assertEquals(1, scn.GetPower(farmer)); //test1
        assertEquals(3, scn.GetForfeit(farmer));
        scn.MoveCardsToLocation(chamber, crell);
        assertEquals(2, scn.GetPower(farmer));
        assertEquals(4, scn.GetForfeit(farmer));
    }

    /** Light Side takes the card into hand for free in the control phase; only the two named cards may be chosen, once per phase. */
    private void LSTakes(VirtualTableScenario scn, PhysicalCardImpl card) {
        var farmer = scn.GetLSCard("farmer");
        var vaporator = scn.GetLSCard("vaporator");
        var hydroponics = scn.GetLSCard("hydroponics");
        var caller = scn.GetLSCard("caller");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, farmer);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(vaporator, hydroponics, caller);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(farmer);
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(card);
        scn.PassAllResponses();
        assertInHand(card);
        assertEquals(force, scn.GetLSForcePileCount());
        scn.DSPass();
        scn.LSExpectDecision("Choose Control action");
        assertFalse(scn.LSCardActionAvailable(farmer));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(farmer));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(farmer));
    }

    @Test
    public void MoistureFarmerTakesVaporatorIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var vaporator = scn.GetLSCard("vaporator");

        scn.StartGame();
        LSTakes(scn, vaporator);
    }

    @Test
    public void MoistureFarmerTakesHydroponicsStationIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var hydroponics = scn.GetLSCard("hydroponics");

        scn.StartGame();
        LSTakes(scn, hydroponics);
    }
}
