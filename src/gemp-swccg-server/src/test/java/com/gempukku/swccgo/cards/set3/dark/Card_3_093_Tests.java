package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Wampa */
public class Card_3_093_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "3_93"); // Wampa
                    put("cave", "3_150"); // Hoth: Wampa Cave (7th Marker)
                    put("plains", "3_148"); // Hoth: Ice Plains (5th Marker)
                    put("ridge", "3_149"); // Hoth: North Ridge (4th Marker)
                    put("corridor", "3_146"); // Hoth: Echo Corridor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WampaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Wampa", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CREATURE);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.WAMPA);
        }});
    }

    @Test
    public void WampaDeploysOnlyToWampaCaveOrUnoccupiedMarkerSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveLocationToTable(scn.GetDSCard("cave"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("cave"), scn.GetDSCard("ridge")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("plains"), scn.GetDSCard("corridor"), scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("ridge"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("ridge"), scn.GetDSCard("card"));
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    /** The Wampa attacks Luke (power 3, defense value 4) at Ice Plains, drawing the given ferocity destiny. */
    private VirtualTableScenario GetAttack(boolean caveOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        if (caveOnTable) scn.MoveLocationToTable(scn.GetDSCard("cave"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("luke"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.PrepareLSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 destiny?");
        scn.LSChooseYes();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void WampaLetsOpponentOfVictimRelocateDefeatedCharacterToWampaCave() {
        var scn = GetAttack(true);
        scn.DSExpectDecision("relocated");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("cave"), scn.GetLSCard("luke"));
    }

    @Test
    public void WampaEatsDefeatedCharacterWhenNotRelocated() {
        var scn = GetAttack(true);
        scn.DSExpectDecision("relocated");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
    }
}
