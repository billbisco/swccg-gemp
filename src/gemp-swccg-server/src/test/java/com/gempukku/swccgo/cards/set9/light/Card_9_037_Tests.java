package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("optimism", "9_37");
                    put("luke", "1_19");
                    put("operative", "7_47");
                    put("guard", "1_26");
                }},
                new HashMap<>() {{
                    put("dsoperative", "7_190");
                    put("vader", "1_168");
                    put("nalhutta", "6_168");
                    put("swamp", "7_292");
                    put("waters", "2_119");
                    put("cantina", "1_290");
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
    public void LetsKeepALittleOptimismHereStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("optimism").getBlueprint();

        assertEquals("Let's Keep A Little Optimism Here", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    /** Tatooine is the Renegade planet and Light Side occupies Marketplace (or not), with the Effect on table. */
    private void Setup(VirtualTableScenario scn, boolean occupy) {
        var optimism = scn.GetLSCard("optimism");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.gameState().setRenegadePlanet(Title.Tatooine);
        scn.MoveCardsToLSSideOfTable(optimism);
        if (occupy) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
    }

    @Test
    public void LetsKeepALittleOptimismHereDeploysOnTable() {
        var scn = GetScenario();
        var optimism = scn.GetLSCard("optimism");

        scn.StartGame();
        scn.MoveCardsToLSHand(optimism);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(optimism);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, optimism);
    }

    @Test
    public void LetsKeepALittleOptimismHereMakesEveryOperativeForfeitZeroWhileYouOccupyRenegadePlanetLocation() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");
        var guard = scn.GetLSCard("guard");
        var dsoperative = scn.GetDSCard("dsoperative");
        //test1: yours and the opponent's
        //test2: not other characters
        Setup(scn, true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), operative, dsoperative, guard);
        assertEquals(0, scn.GetForfeit(operative)); //test1
        assertEquals(0, scn.GetForfeit(dsoperative));
        assertEquals(1, scn.GetForfeit(guard)); //test2
    }

    @Test
    public void LetsKeepALittleOptimismHereDoesNotChangeForfeitWhileYouDoNotOccupyRenegadePlanetLocation() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");
        var dsoperative = scn.GetDSCard("dsoperative");

        Setup(scn, false);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), operative, dsoperative);
        assertEquals(3, scn.GetForfeit(operative));
        assertEquals(2, scn.GetForfeit(dsoperative));
    }

    /** Total of a Dark Side Force drain at the jungle on Nal Hutta with its operative (adds 1) and Vader there. */
    private int OperativeDrainTotal(VirtualTableScenario scn, boolean occupy) {
        var dsoperative = scn.GetDSCard("dsoperative");
        var vader = scn.GetDSCard("vader");
        var nalhutta = scn.GetDSCard("nalhutta");
        var swamp = scn.GetDSCard("swamp");
        Setup(scn, occupy);
        scn.MoveLocationToTable(nalhutta);
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, vader, dsoperative);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(swamp);
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void LetsKeepALittleOptimismHereKeepsOperativesFromAddingToForceDrainsWhileYouOccupyRenegadePlanetLocation() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");
        //test1: 1 Light Side icon, without the 1 of the operative
        //test2: with it when the condition is not met
        assertEquals(1, OperativeDrainTotal(scn, true)); //test1
        assertEquals(1 + 1, OperativeDrainTotal(GetScenario(), false)); //test2
    }

    /** Total of a Light Side Force drain at the Cantina (2 Dark Side icons), where Dark Waters reduces it by 1. */
    private int ReducedDrainTotal(VirtualTableScenario scn, String renegadePlanet) {
        var optimism = scn.GetLSCard("optimism");
        var luke = scn.GetLSCard("luke");
        var waters = scn.GetDSCard("waters");
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.gameState().setRenegadePlanet(renegadePlanet);
        scn.MoveCardsToLSSideOfTable(optimism);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, luke);
        scn.AttachCardsTo(cantina, waters);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cantina);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void LetsKeepALittleOptimismHereKeepsYourForceDrainsFromBeingReducedWhileYouOccupyRenegadePlanetLocation() {
        var scn = GetScenario();
        //test1: the Cantina is on the Renegade planet
        //test2: it is not
        assertEquals(2, ReducedDrainTotal(scn, Title.Tatooine)); //test1
        assertEquals(1, ReducedDrainTotal(GetScenario(), Title.Bespin)); //test2
    }

    @Test
    public void LetsKeepALittleOptimismHereMayBePlacedOutOfPlayAtAnyTimeToRetrieveOneForce() {
        var scn = GetScenario();
        var optimism = scn.GetLSCard("optimism");
        //test1: during the opponent's turn
        Setup(scn, false);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(3));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSUseCardAction(optimism, "Place out of play to retrieve 1 Force"); //test1
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, optimism);
        assertEquals(2, scn.GetLSLostPileCount());
    }
}
