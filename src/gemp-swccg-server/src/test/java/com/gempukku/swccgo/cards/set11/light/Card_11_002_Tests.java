package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_11_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("deneb", "11_2");
                    put("graak", "8_16");
                    put("luke", "1_19");
                    put("dune", "1_130");
                }},
                new HashMap<>(),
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
    public void DenebBothStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("deneb").getBlueprint();

        assertEquals("Deneb Both", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ITHORIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    /** Deneb deploys to the Marketplace. */
    private void DeployDeneb(VirtualTableScenario scn) {
        var deneb = scn.GetLSCard("deneb");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(deneb);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(deneb);
        scn.LSChooseCard(dsLocation);
        scn.PassAllResponses();
    }

    @Test
    public void DenebBothDrawsUpToTwoCardsWhenDeployed() {
        var scn = GetScenario();
        //test1: 1 or 2, not none
        //test2: draws them from the Reserve Deck

        scn.StartGame();
        DeployDeneb(scn);
        assertEquals(1, scn.LSGetChoiceMin()); //test1
        assertEquals(2, scn.LSGetChoiceMax());
        int hand = scn.GetLSHandCount();
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSDecided(2);
        scn.PassAllResponses();
        assertEquals(hand + 2, scn.GetLSHandCount()); //test2
        assertEquals(reserve - 2, scn.GetLSReserveDeckCount());
    }

    /** Luke Force drains at the Marketplace; Dark Side has 5 cards in its Force Pile. */
    private void ForceDrain(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.LSForceDrainAt(dsLocation);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void DenebBothOpponentMustLoseForceDrainFromForcePileAtSameSite() {
        var scn = GetScenario();
        var deneb = scn.GetLSCard("deneb");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, deneb);
        ForceDrain(scn);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSForcePile()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSReserveDeck()));
    }

    @Test
    public void DenebBothOpponentMustLoseForceDrainFromForcePileAtAdjacentSite() {
        var scn = GetScenario();
        var deneb = scn.GetLSCard("deneb");
        var dune = scn.GetLSCard("dune");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(dune);
        assertTrue(scn.IsAdjacentTo(dune, dsLocation));
        scn.MoveCardsToLocation(dune, deneb);
        ForceDrain(scn);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSForcePile()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSReserveDeck()));
    }

    @Test
    public void DenebBothOpponentMayLoseForceFromAnywhereWithGraakOnTable() {
        var scn = GetScenario();
        var deneb = scn.GetLSCard("deneb");
        var graak = scn.GetLSCard("graak");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, deneb);
        scn.MoveCardsToLocation(lsLocation, graak);
        ForceDrain(scn);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSReserveDeck()));
    }

    @Test
    public void DenebBothOpponentMayLoseForceFromAnywhereWithoutHer() {
        var scn = GetScenario();

        scn.StartGame();
        ForceDrain(scn);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSReserveDeck()));
    }

    @Test
    public void DenebBothOpponentMayLoseForceFromReserveDeckIfForcePileIsEmpty() {
        var scn = GetScenario();
        var deneb = scn.GetLSCard("deneb");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, deneb, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.LSForceDrainAt(dsLocation);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSReserveDeck()));
    }
}
