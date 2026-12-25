package com.gempukku.swccgo.cards.set14.dark;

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
import static org.junit.Assert.assertTrue;

/** Battle Droid Officer */
public class Card_14_073_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("cantina", "1_128"); // Tatooine: Cantina
                }},
                new HashMap<>() {{
                    put("inf", "14_80"); // Infantry Battle Droid
                    put("inf2", "14_80"); // Infantry Battle Droid
                    put("sec", "14_74"); // Battle Droid Pilot
                    put("vader", "1_168"); // Darth Vader
                    put("card", "14_73"); // Battle Droid Officer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BattleDroidOfficerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Battle Droid Officer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getArmor(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.EPISODE_I);
            add(Icon.PRESENCE);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.OFFICER_BATTLE_DROID);
        }});
    }

    @Test
    public void BattleDroidOfficerMakesYourInfantryBattleDroidsDeployForOneLessHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("inf"), scn.GetDSCard("sec"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("inf"), scn.GetDSStartingLocation());
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("sec"), scn.GetDSStartingLocation());
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    private int GetTotalBattleDestiny(boolean withAnotherBattleDroid) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetLSCard("luke"));
        if (withAnotherBattleDroid)
            scn.MoveCardsToLocation(site, scn.GetDSCard("sec"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        return Math.round(scn.GetDSTotalDestiny());
    }

    @Test
    public void BattleDroidOfficerAddsOneToTotalBattleDestinyWithAnotherBattleDroid() {
        assertEquals(3, GetTotalBattleDestiny(false));
        assertEquals(4, GetTotalBattleDestiny(true));
    }

    @Test
    public void BattleDroidOfficerLetsYourBattleDroidsMoveHereForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("cantina"), scn.GetDSStartingLocation()));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetDSCard("sec"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard("sec"), scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sec"));
        assertEquals(force, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSMoveCard(scn.GetDSCard("vader"), scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
