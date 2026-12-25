package com.gempukku.swccgo.cards.set13.dark;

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

/** Leave Them To Me */
public class Card_13_072_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("operative", "7_1"); // Alderaan Operative
                    put("alderaan", "1_121"); // Alderaan
                    put("forest", "7_121"); // Forest
                    put("jawa", "12_9"); // Jawa
                    put("jawa2", "12_9"); // Jawa
                }},
                new HashMap<>() {{
                    put("card", "13_72"); // Leave Them To Me
                    put("vader", "1_168"); // Darth Vader
                    put("guard", "1_194"); // Stormtrooper
                    put("dsoperative", "7_190"); // Nal Hutta Operative
                    put("cantina", "1_290"); // Tatooine: Cantina
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LeaveThemToMeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Leave Them To Me", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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

    /** Tatooine is the Subjugated planet, and Dark Side occupies Marketplace or not, with the shield on table. */
    private void Setup(VirtualTableScenario scn, boolean occupy) {
        scn.gameState().setSubjugatedPlanet(Title.Tatooine);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        if (occupy) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
    }

    @Test
    public void LeaveThemToMeMakesEveryOperativeForfeitZeroWhileYouOccupySubjugatedPlanetLocation() {
        var scn = GetScenario();
        scn.StartGame();
        Setup(scn, true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("operative"), scn.GetDSCard("dsoperative"), scn.GetDSCard("guard"));
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("operative")));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("dsoperative")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("guard")));
    }

    @Test
    public void LeaveThemToMeDoesNotChangeForfeitWhileYouDoNotOccupySubjugatedPlanetLocation() {
        var scn = GetScenario();
        scn.StartGame();
        Setup(scn, false);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("operative"), scn.GetDSCard("dsoperative"));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("operative")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("dsoperative")));
    }

    /** Total of a Light Side Force drain at a forest on Alderaan, with Luke and the operative that adds 1 there. */
    private int OperativeDrainTotal(boolean occupy) {
        var scn = GetScenario();
        scn.StartGame();
        Setup(scn, occupy);
        scn.MoveLocationToTable(scn.GetLSCard("alderaan"));
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("luke"), scn.GetLSCard("operative"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("forest"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void LeaveThemToMeKeepsOperativesFromAddingToForceDrainsWhileYouOccupySubjugatedPlanetLocation() {
        assertEquals(1, OperativeDrainTotal(true));
        assertEquals(1 + 1, OperativeDrainTotal(false));
    }

    /** Dark Side Force drains at the Cantina, next to the two Jawas at Marketplace that may reduce it. */
    private VirtualTableScenario DrainNextToJawas(String subjugatedPlanet) {
        var scn = GetScenario();
        scn.StartGame();
        scn.gameState().setSubjugatedPlanet(subjugatedPlanet);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jawa"), scn.GetLSCard("jawa2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.DSForceDrainAt(scn.GetDSCard("cantina"));
        return scn;
    }

    @Test
    public void LeaveThemToMeKeepsYourForceDrainsFromBeingReducedWhileYouOccupySubjugatedPlanetLocation() {
        var scn = DrainNextToJawas(Title.Tatooine);
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("jawa"), "Reduce Force drain");
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void LeaveThemToMeDoesNotKeepForceDrainsFromBeingReducedWithoutOccupyingSubjugatedPlanetLocation() {
        var scn = DrainNextToJawas(Title.Bespin);
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("jawa"), "Reduce Force drain");
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1, scn.GetForceDrainTotal());
    }
}
