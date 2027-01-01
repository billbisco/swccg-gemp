package com.gempukku.swccgo.cards.set106.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

/** Arleil Schous (printed) */
public class Card_106_001o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "106_1o"); // ?
                    put("alien", "2_1"); // Arcona
                    put("other", "1_14"); // Kabe
                    put("ship", "2_70"); // Red 2
                    put("vehicle", "3_66"); // Rogue 1
                    put("tatooine", "1_127"); // Tatooine
                    put("lars", "1_132"); // Tatooine: Lars' Moisture Farm
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ArleilSchousPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Arleil Schous", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.DEFEL, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void ArleilSchousPrintedMayTakeNonUniqueAlienIntoHandWhenDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("alien"), scn.GetLSCard("other"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("alien"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("alien"));
    }

    @Test
    public void ArleilSchousPrintedAddsTwoToPowerOfStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ship"));
        scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("card"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("ship")));
    }

    @Test
    public void ArleilSchousPrintedAddsNothingToPowerOfVehicle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("vehicle"));
        scn.BoardAsPilot(scn.GetLSCard("vehicle"), scn.GetLSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("vehicle")));
    }

    /** Deploys an alien to the given site with Arleil Schous at Marketplace; returns the Force used. */
    private int GetForceUsed(PhysicalCardImpl site, VirtualTableScenario scn) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("alien"), site);
        return force - scn.GetLSForcePileCount();
    }
    private VirtualTableScenario GetDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("lars"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alien"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        return scn;
    }

    @Test
    public void ArleilSchousPrintedMakesOwnAliensDeployOneLessToSameOrAdjacentTatooineSite() {
        var same = GetDeployPhase();
        assertEquals(1, GetForceUsed(same.GetDSStartingLocation(), same));
        var adjacent = GetDeployPhase();
        assertEquals(1, GetForceUsed(adjacent.GetLSCard("lars"), adjacent));
        var elsewhere = GetDeployPhase();
        assertEquals(2, GetForceUsed(elsewhere.GetLSStartingLocation(), elsewhere));
    }
}
