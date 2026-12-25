package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Let's Keep A Little Optimism Here */
public class Card_13_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_30"); // Let's Keep A Little Optimism Here
                    put("luke", "1_19"); // Luke Skywalker
                    put("operative", "7_1"); // Alderaan Operative
                    put("guard", "1_14"); // Kabe
                }},
                new HashMap<>() {{
                    put("dsoperative", "7_190"); // Nal Hutta Operative
                    put("vader", "1_168"); // Darth Vader
                    put("nalhutta", "6_168"); // Nal Hutta
                    put("swamp", "7_292"); // Swamp
                    put("waters", "2_119"); // Dark Waters
                    put("cantina", "1_290"); // Tatooine: Cantina
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LetsKeepALittleOptimismHereStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Let's Keep A Little Optimism Here", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Tatooine is the Renegade planet, and Light Side occupies Marketplace or not, with the shield on table. */
    private void Setup(VirtualTableScenario scn, boolean occupy) {
        scn.gameState().setRenegadePlanet(Title.Tatooine);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        if (occupy) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
    }

    @Test
    public void LetsKeepALittleOptimismHereMakesEveryOperativeForfeitZeroWhileYouOccupyRenegadePlanetLocation() {
        var scn = GetScenario();
        scn.StartGame();
        Setup(scn, true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("operative"), scn.GetDSCard("dsoperative"), scn.GetLSCard("guard"));
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("operative")));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("dsoperative")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("guard")));
    }

    @Test
    public void LetsKeepALittleOptimismHereDoesNotChangeForfeitWhileYouDoNotOccupyRenegadePlanetLocation() {
        var scn = GetScenario();
        scn.StartGame();
        Setup(scn, false);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("operative"), scn.GetDSCard("dsoperative"));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("operative")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("dsoperative")));
    }

    /** Total of a Dark Side Force drain at a swamp on Nal Hutta, with Vader and the operative that adds 1 there. */
    private int OperativeDrainTotal(boolean occupy) {
        var scn = GetScenario();
        scn.StartGame();
        Setup(scn, occupy);
        scn.MoveLocationToTable(scn.GetDSCard("nalhutta"));
        scn.MoveLocationToTable(scn.GetDSCard("swamp"));
        scn.MoveCardsToLocation(scn.GetDSCard("swamp"), scn.GetDSCard("vader"), scn.GetDSCard("dsoperative"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("swamp"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void LetsKeepALittleOptimismHereKeepsOperativesFromAddingToForceDrainsWhileYouOccupyRenegadePlanetLocation() {
        assertEquals(1, OperativeDrainTotal(true));
        assertEquals(1 + 1, OperativeDrainTotal(false));
    }

    /** Total of a Light Side Force drain at the Cantina, where Dark Waters reduces it by 1. */
    private int ReducedDrainTotal(String renegadePlanet) {
        var scn = GetScenario();
        scn.StartGame();
        scn.gameState().setRenegadePlanet(renegadePlanet);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("cantina"), scn.GetDSCard("waters"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("cantina"));
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void LetsKeepALittleOptimismHereKeepsYourForceDrainsFromBeingReducedWhileYouOccupyRenegadePlanetLocation() {
        assertEquals(2, ReducedDrainTotal(Title.Tatooine));
        assertEquals(1, ReducedDrainTotal(Title.Bespin));
    }
}
