package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Move Along... */
public class Card_1_096_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "1_96"); // Move Along...
                }},
                new HashMap<>() {{
                    put("t1", "1_194"); // Stormtrooper
                    put("t2", "1_194"); // Stormtrooper
                    put("t3", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MoveAlongStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Move Along...", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** The draw is two: two of the three stormtroopers, chosen by Light Side, have nowhere to go and are lost. */
    @Test
    public void MoveAlongMakesThatNumberOfAbilityOneCharactersMoveAwayOrBeLost() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("t1"), scn.GetDSCard("t2"), scn.GetDSCard("t3"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.DSInitiateBattle(site);
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(2, scn.LSGetChoiceMin());
        assertEquals(2, scn.LSGetChoiceMax());
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.LSChooseCards(scn.GetDSCard("t1"), scn.GetDSCard("t3"));
        scn.LSChooseCard(scn.GetDSCard("t1"));
        scn.PassAllResponses();
        assertNotAtLocation(site, scn.GetDSCard("t1"));
        assertNotAtLocation(site, scn.GetDSCard("t3"));
        assertAtLocation(site, scn.GetDSCard("t2"));
    }

    @Test
    public void MoveAlongNeedsYourJediPresent() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("t1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.DSInitiateBattle(site);
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetLSCard("card")));
    }
}
