package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Bib Fortuna */
public class Card_6_098_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("chamber", "6_81"); // Jabba's Palace: Audience Chamber
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("ante", "112_2"); // Jabba's Palace: Antechamber
                }},
                new HashMap<>() {{
                    put("guard", "6_105"); // Gamorrean Guard
                    put("nikto", "6_115"); // Nikto
                    put("boba", "5_91"); // Boba Fett
                    put("vader", "1_168"); // Darth Vader
                    put("card", "6_98"); // Bib Fortuna
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BibFortunaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Bib Fortuna", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void BibFortunaGamorreansAndNiktosMayDeployAsAReactToAJabbasPalaceSite() {
        for (boolean atPalace : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var chamber = scn.GetLSCard("chamber");
            scn.MoveLocationToTable(chamber);
            scn.MoveCardsToLocation(atPalace ? chamber : scn.GetDSStartingLocation(), scn.GetDSCard("card"));
            scn.MoveCardsToLocation(chamber, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            scn.MoveCardsToDSHand(scn.GetDSCard("guard"), scn.GetDSCard("nikto"), scn.GetDSCard("boba"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(8);
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSInitiateBattle(chamber);
            if (!atPalace) {
                assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetDSCard("card")));
                continue;
            }
            ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
            scn.DSUseCardAction(scn.GetDSCard("card"));
            assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("guard"), scn.GetDSCard("nikto")));
            assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("boba")));
            scn.DSChooseCard(scn.GetDSCard("guard"));
            scn.PassAllResponses();
            assertAtLocation(chamber, scn.GetDSCard("guard"));
            assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("guard")));
        }
    }

    /** Leia (ability 3) may not walk from Bib's site to the Audience Chamber, Obi-Wan may. */
    @Test
    public void BibFortunaKeepsOpponentsCharactersOfAbilityLessThanFourOutOfThePalace() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveLocationToTable(scn.GetLSCard("ante"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("chamber"), scn.GetLSCard("ante")));
        scn.MoveCardsToLocation(scn.GetLSCard("ante"), scn.GetDSCard("card"), scn.GetLSCard("leia"), scn.GetLSCard("obi"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("leia")));
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("obi")));
    }
}
