package com.gempukku.swccgo.cards.set225.light;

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
public class Card_225_051_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "225_51"); // Let's Keep A Little Optimism Here
                    put("luke", "1_19"); // Luke Skywalker
                    put("operative", "7_1"); // Alderaan Operative
                    put("guard", "1_14"); // Kabe
                }},
                new HashMap<>() {{
                    put("clearance", "12_131"); // Do They Have A Code Clearance?
                    put("jerjerrod", "9_117"); // Moff Jerjerrod
                    put("dsoperative", "7_190"); // Nal Hutta Operative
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
    public void LetsKeepALittleOptimismHereVStatsAndKeywordsAreCorrect() {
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
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LetsKeepALittleOptimismHereVKeepsDoTheyHaveACodeClearanceFromModifyingForfeit() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("jerjerrod"));
        int forfeit = scn.GetForfeit(scn.GetDSCard("jerjerrod"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("clearance"));
        assertEquals(forfeit + 3, scn.GetForfeit(scn.GetDSCard("jerjerrod")));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        assertEquals(forfeit, scn.GetForfeit(scn.GetDSCard("jerjerrod")));
    }

    @Test
    public void LetsKeepALittleOptimismHereVMakesEveryOperativeForfeitZeroOnlyWhileYouOccupyRenegadePlanetLocation() {
        var scn = GetScenario();
        scn.StartGame();
        scn.gameState().setRenegadePlanet(Title.Tatooine);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("operative"), scn.GetDSCard("dsoperative"), scn.GetLSCard("guard"));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("operative")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("operative")));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("dsoperative")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("guard")));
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
    public void LetsKeepALittleOptimismHereVKeepsYourForceDrainsFromBeingReducedWhileYouOccupyRenegadePlanetLocation() {
        assertEquals(2, ReducedDrainTotal(Title.Tatooine));
        assertEquals(1, ReducedDrainTotal(Title.Bespin));
    }
}
