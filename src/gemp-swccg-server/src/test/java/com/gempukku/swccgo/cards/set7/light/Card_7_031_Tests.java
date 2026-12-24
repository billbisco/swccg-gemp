package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("torshan", "7_31");
                    put("warroom", "1_139");
                    put("attackrun", "2_42");
                    put("agent", "2_48");
                    put("sabotage", "2_56");
                    put("luke", "1_19");
                    put("ruins", "1_137");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MajorPaloTorshanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("torshan").getBlueprint();

        assertEquals("Major Palo Torshan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Force used to deploy him to the site. */
    private int DeployTo(VirtualTableScenario scn, PhysicalCardImpl site) {
        var torshan = scn.GetLSCard("torshan");
        scn.MoveCardsToLSHand(torshan);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(torshan, site);
        assertAtLocation(site, torshan);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MajorPaloTorshanDeploysForTwoLessOnRebelBase() {
        var scn = GetScenario();
        var warroom = scn.GetLSCard("warroom");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        assertEquals(3 - 2, DeployTo(scn, warroom));
    }

    @Test
    public void MajorPaloTorshanDeploysAtNormalCostElsewhere() {
        var scn = GetScenario();
        var warroom = scn.GetLSCard("warroom");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        assertEquals(3, DeployTo(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void MajorPaloTorshanAddsOneToAttackRunTotalOnlyWhileAtWarRoom() {
        var scn = GetScenario();
        var torshan = scn.GetLSCard("torshan");
        var warroom = scn.GetLSCard("warroom");
        var attackrun = scn.GetLSCard("attackrun");
        var ruins = scn.GetLSCard("ruins");
        //test1: at the war room
        //test2: at another Yavin 4 site
        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveLocationToTable(ruins);
        scn.MoveCardsToLSSideOfTable(attackrun);
        scn.MoveCardsToLocation(warroom, torshan);
        assertEquals(1, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), attackrun, 0), scn.epsilon); //test1
        scn.MoveCardsToLocation(ruins, torshan);
        assertEquals(0, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), attackrun, 0), scn.epsilon); //test2
    }

    @Test
    public void MajorPaloTorshanTakesDoubleAgentOrSabotageIntoHandForOneForceOncePerControlPhase() {
        var scn = GetScenario();
        var torshan = scn.GetLSCard("torshan");
        var agent = scn.GetLSCard("agent");
        var sabotage = scn.GetLSCard("sabotage");
        var luke = scn.GetLSCard("luke");
        //test1: only those two
        //test2: 1 Force
        //test3: once per phase
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), torshan);
        scn.MoveCardsToBottomOfLSReserveDeck(agent, sabotage, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(torshan, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, agent));
        assertEquals(2, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(sabotage);
        scn.PassAllResponses();
        assertInHand(sabotage);
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(torshan)); //test3
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
