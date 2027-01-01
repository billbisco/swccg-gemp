package com.gempukku.swccgo.cards.set106.dark;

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

/** Chall Bekan (printed) */
public class Card_106_011o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "106_11o"); // ?
                    put("alien", "2_104"); // Rodian
                    put("other", "2_97"); // Mosep
                    put("ship", "1_305"); // TIE Scout
                    put("vehicle", "3_157"); // Blizzard Walker
                    put("tatooine", "1_289"); // Tatooine
                    put("lars", "1_294"); // Tatooine: Lars' Moisture Farm
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ChallBekanPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Chall Bekan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.MORSEERIAN, card.getSpecies());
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
    public void ChallBekanPrintedMayTakeNonUniqueAlienIntoHandWhenDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("alien"), scn.GetDSCard("other"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("alien"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("alien"));
    }

    @Test
    public void ChallBekanPrintedAddsTwoToPowerOfStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("ship"));
        scn.BoardAsPilot(scn.GetDSCard("ship"), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("ship")));
    }

    @Test
    public void ChallBekanPrintedAddsNothingToPowerOfVehicle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vehicle"));
        scn.BoardAsPilot(scn.GetDSCard("vehicle"), scn.GetDSCard("card"));
        assertEquals(6, scn.GetPower(scn.GetDSCard("vehicle")));
    }

    /** Deploys an alien to the given site with Chall Bekan at Marketplace; returns the Force used. */
    private int GetForceUsed(PhysicalCardImpl site, VirtualTableScenario scn) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("alien"), site);
        return force - scn.GetDSForcePileCount();
    }
    private VirtualTableScenario GetDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("lars"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alien"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        return scn;
    }

    @Test
    public void ChallBekanPrintedMakesOwnAliensDeployOneLessToSameOrAdjacentTatooineSite() {
        var same = GetDeployPhase();
        assertEquals(1, GetForceUsed(same.GetDSStartingLocation(), same));
        var adjacent = GetDeployPhase();
        assertEquals(1, GetForceUsed(adjacent.GetDSCard("lars"), adjacent));
        var elsewhere = GetDeployPhase();
        assertEquals(2, GetForceUsed(elsewhere.GetLSStartingLocation(), elsewhere));
    }
}
