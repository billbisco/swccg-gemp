package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_017_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("restore", "208_17"); // Restore Freedom To The Galaxy
                    put("yavin", "1_135"); // Yavin 4
                    put("red8", "200_66"); // Red 8, a piloted unique snub fighter
                    put("red1", "1_144"); // Red 1, a unique snub fighter without pilot
                    put("xwing", "1_146"); // X-wing, not unique
                }},
                new HashMap<>() {{
                    put("sullust", "9_150"); // Sullust
                    put("tie", "1_304"); // TIE Fighter
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("fett", "15_157"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RestoreFreedomToTheGalaxyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("restore").getBlueprint();
        assertEquals("Restore Freedom To The Galaxy", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RestoreFreedomToTheGalaxyNeedsYavin4OnTable() {
        for (boolean yavin : new boolean[] {true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            if (yavin)
                scn.MoveLocationToTable(scn.GetLSCard("yavin"));
            scn.MoveCardsToLSHand(scn.GetLSCard("restore"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(yavin, scn.LSCardPlayAvailable(scn.GetLSCard("restore")));
        }
    }

    private VirtualTableScenario GetPreparedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("sullust"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("restore"));
        return scn;
    }

    /** Light Side Force drains at Sullust and draws this destiny for the Epic Event; up to Dark Side's Force loss, if any. */
    private void DrainAtSullust(VirtualTableScenario scn, int destiny, String... starships) {
        var sullust = scn.GetDSCard("sullust");
        for (String starship : starships)
            scn.MoveCardsToLocation(sullust, scn.GetLSCard(starship));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(sullust);
        for (int i = 0; i < 6 && !scn.LSDecisionAvailable("initiated"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("restore"), "Draw destiny");
        scn.PassAllResponsesUntil("Choose Force to lose");
    }

    private boolean IsLiberated(VirtualTableScenario scn) {
        return Filters.liberated_system.accepts(scn.game(), scn.GetDSCard("sullust"));
    }

    @Test
    public void RestoreFreedomToTheGalaxyLiberatesSystemWithTotalDestinyOverFive() {
        var scn = GetPreparedScenario();
        //test1: 5 + 1 for the piloted unique snub fighter; not for the unpiloted or the non-unique one
        //test2: opponent loses 1 Force, which is stacked face down on the system
        DrainAtSullust(scn, 5, "red8");
        var sullust = scn.GetDSCard("sullust");
        var lost = scn.GetTopOfDSReserveDeck();
        scn.DSPayForceLossFromReserveDeck();
        assertTrue(IsLiberated(scn)); //test1
        assertTrue(scn.IsStackedOn(sullust, lost)); //test2
        assertInZone(Zone.STACKED_FACE_DOWN, lost); //test2
    }

    @Test
    public void RestoreFreedomToTheGalaxyFailsWithTotalDestinyOfFive() {
        var scn = GetPreparedScenario();
        DrainAtSullust(scn, 5, "red1", "xwing");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(IsLiberated(scn));
        assertEquals(0, scn.GetStackedCards(scn.GetDSCard("sullust")).size());
    }

    private void Liberate(VirtualTableScenario scn) {
        scn.StackCardsFaceDownOn(scn.GetDSCard("sullust"), scn.GetDSCard("fett"));
        scn.GetDSCard("fett").setLiberationCard(true);
        assertTrue(IsLiberated(scn));
    }

    @Test
    public void RestoreFreedomToTheGalaxyDoesNotDrawAtLiberatedSystem() {
        var scn = GetPreparedScenario();
        var sullust = scn.GetDSCard("sullust");
        Liberate(scn);
        scn.MoveCardsToLocation(sullust, scn.GetLSCard("red8"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(sullust);
        for (int i = 0; i < 4 && !scn.LSDecisionAvailable("initiated"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("restore")));
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(2 + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void RestoreFreedomToTheGalaxyAddsOneOnlyToOpponentsStarshipCostAtLiberatedSystem() {
        for (boolean liberated : new boolean[] {true, false}) {
            var scn = GetPreparedScenario();
            var sullust = scn.GetDSCard("sullust");
            if (liberated)
                Liberate(scn);
            scn.MoveCardsToDSHand(scn.GetDSCard("tie"));
            scn.MoveCardsToLSHand(scn.GetLSCard("xwing"));
            var query = scn.game().getModifiersQuerying();
            assertEquals(liberated ? 2 : 1, DeployCost(scn, scn.GetDSCard("tie"), sullust), scn.epsilon);
            assertEquals(2, DeployCost(scn, scn.GetLSCard("xwing"), sullust), scn.epsilon);
        }
    }

    private float DeployCost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl location) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), null, card, location, false, null, false, 0, null, false);
    }

    @Test
    public void RestoreFreedomToTheGalaxyEndsLiberationWhenOpponentForceDrainsThere() {
        var scn = GetPreparedScenario();
        var sullust = scn.GetDSCard("sullust");
        Liberate(scn);
        scn.MoveCardsToLocation(sullust, scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(sullust);
        for (int i = 0; i < 4 && !scn.LSDecisionAvailable("Choose Force to lose"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(2, scn.GetForceDrainTotal()); // no bonus for opponent
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("fett"));
        assertFalse(IsLiberated(scn));
    }
}
