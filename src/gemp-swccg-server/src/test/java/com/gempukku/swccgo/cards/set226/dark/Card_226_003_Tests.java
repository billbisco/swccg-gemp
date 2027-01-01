package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Endless Legions */
public class Card_226_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corridor", "3_58"); // Hoth: Echo Corridor
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "226_3"); // Endless Legions
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("trooper3", "1_194"); // Stormtrooper
                    put("trooper4", "1_194"); // Stormtrooper
                    put("camp", "1_292"); // Jawa Camp
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EndlessLegionsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Endless Legions", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetSetUp(boolean rebelBase, boolean third) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper2"));
        var site = rebelBase ? scn.GetLSCard("corridor") : scn.GetDSCard("camp");
        scn.MoveLocationToTable(site);
        if (third)
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper3"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        return scn;
    }

    private void DrawThreeAndPlaceTwo(VirtualTableScenario scn) {
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("trooper4"));
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1 + 3, scn.GetDSHandCount());
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("trooper4"));
        scn.PassAllResponses();
        assertEquals(1 + 3 - 2, scn.GetDSHandCount());
        assertEquals(force - 3 + 2, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void EndlessLegionsDrawsThreeCardsThenPlacesTwoOnForcePileWithStormtroopersOccupyingThreeBattlegrounds() {
        DrawThreeAndPlaceTwo(GetSetUp(false, true));
    }

    @Test
    public void EndlessLegionsCountsRebelBaseLocationThatIsNotBattleground() {
        DrawThreeAndPlaceTwo(GetSetUp(true, true));
    }

    @Test
    public void EndlessLegionsRequiresThreeOccupiedLocations() {
        var scn = GetSetUp(false, false);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void EndlessLegionsTakesJustLostStormtrooperIntoHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetDSCard("trooper3"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper4"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(scn.GetDSCard("trooper4"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card"))) && scn.GetCurrentDecision().getText().toLowerCase().contains("response"); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("trooper4"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }
}
