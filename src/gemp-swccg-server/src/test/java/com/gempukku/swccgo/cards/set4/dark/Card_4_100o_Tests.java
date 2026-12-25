package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Dengar (printed) */
public class Card_4_100o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "4_100o"); // ?
                    put("scout", "1_305"); // TIE Scout
                    put("blizzard", "3_157"); // Blizzard Walker
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DengarPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dengar", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.DAGOBAH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.ASSASSIN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.DENGAR);
        }});
    }

    @Test
    public void DengarPrintedAddsTwoToPowerOfStarshipOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("scout"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("blizzard"));
        scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("scout")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("blizzard"), scn.GetDSCard("card"));
        assertEquals(6, scn.GetPower(scn.GetDSCard("blizzard")));
    }

    @Test
    public void DengarPrintedAddsOneToPowerForEachOpponentsCharacterPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(2, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("luke"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("card")));
    }

    @Test
    public void DengarPrintedMayReduceHansForfeitToZeroWhilePresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("han"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"), "forfeit to 0");
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("han")));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("han")));
    }

    @Test
    public void DengarPrintedMayNotReduceForfeitOfHanElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
