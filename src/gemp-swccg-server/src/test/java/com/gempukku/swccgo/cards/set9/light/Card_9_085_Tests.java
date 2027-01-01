package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tala 2 */
public class Card_9_085_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_85"); // Tala 2
                    put("tatooine", "1_127"); // Tatooine
                    put("blount", "9_21"); // Lieutenant Blount
                    put("pilot", "1_27"); // Rebel Pilot
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("garindan", "1_177"); // Garindan
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Tala2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tala 2", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(1, card.getPilotCapacity());
    }

    /** Tala 2 is at Tatooine with the given pilot. */
    private VirtualTableScenario GetPiloted(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard(pilot));
        scn.MoveCardsToDSHand(scn.GetDSCard("garindan"), scn.GetDSCard("trooper"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    private int GetForceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(card, site);
        return force - scn.GetDSForcePileCount();
    }
    @Test
    public void Tala2AddsTwoToDeployCostOfOpponentsSpiesToRelatedSitesWhenYourSpyAboard() {
        var scn = GetPiloted("blount");
        assertEquals(2 + 2, GetForceUsedToDeploy(scn, scn.GetDSCard("garindan"), scn.GetDSStartingLocation()));
        scn.LSPass();
        assertEquals(1, GetForceUsedToDeploy(scn, scn.GetDSCard("trooper"), scn.GetDSStartingLocation()));
    }
    @Test
    public void Tala2DoesNotAddToDeployCostElsewhereOrWithoutSpyAboard() {
        var scn = GetPiloted("blount");
        assertEquals(2, GetForceUsedToDeploy(scn, scn.GetDSCard("garindan"), scn.GetLSStartingLocation()));
        scn = GetPiloted("pilot");
        assertEquals(2, GetForceUsedToDeploy(scn, scn.GetDSCard("garindan"), scn.GetDSStartingLocation()));
    }
    @Test
    public void Tala2IsImmuneToAttritionLessThanFourOnlyWhenLieutenantBlountPiloting() {
        var scn = GetPiloted("blount");
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        scn = GetPiloted("pilot");
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), scn.GetLSCard("card")));
    }
    @Test
    public void Tala2MayBeCarriedLikeVehicle() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.GetLSCard("card").getBlueprint().isVehicleSlotOfStarshipCompatible());
    }
}
