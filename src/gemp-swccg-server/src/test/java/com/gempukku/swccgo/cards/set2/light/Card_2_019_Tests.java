package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_019_Tests {
    /**
     * Rebel Tech says Cumulatively adds 1 to total of Attack Run when at your war room.
     * Three copies should add 3.
     */
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tech1", "2_19");
                    put("tech2", "2_19");
                    put("tech3", "2_19");
                    put("warRoom", "1_139");
                    put("attackRun", "2_42");
                    put("trench", "2_62");
                    put("red1", "1_144");
                    put("leader", "1_29");
                    put("torpedoes", "1_158");
                    put("deathStar", "7_117");
                    put("massassi", "1_138");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("dsWarRoom", "1_287");
                }},
                10,
                10,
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
    public void RebelTechStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tech1").getBlueprint();
        
        assertEquals("Rebel Tech", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /**
     * Three Rebel Techs at your war room each add 1 to Attack Run because the text says Cumulatively.
     */
    @Test
    public void RebelTechAttackRunBonusStacksCumulativelyFromMultipleCopies() {
        var scn = GetScenario();

        var tech1 = scn.GetLSCard("tech1");
        var tech2 = scn.GetLSCard("tech2");
        var tech3 = scn.GetLSCard("tech3");
        var warRoom = scn.GetLSCard("warRoom");
        var attackRun = scn.GetLSCard("attackRun");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, tech1, tech2, tech3);
        scn.MoveCardsToLSSideOfTable(attackRun);

        float total = scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), attackRun, 0);
        assertEquals(3, total, scn.epsilon);
    }

    /** Red Leader (ability 2) makes an Attack Run with destiny 10 and one Yavin 4 site: 13 without Rebel Techs. */
    private boolean AttackRunBlowsAwayDeathStar(VirtualTableScenario scn, PhysicalCardImpl...techs) {
        var warRoom = scn.GetLSCard("warRoom");
        var deathStar = scn.GetLSCard("deathStar");
        var trench = scn.GetLSCard("trench");
        var red1 = scn.GetLSCard("red1");
        var attackRun = scn.GetLSCard("attackRun");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, attackRun);
        scn.MoveCardsToLocation(warRoom, techs);
        scn.MoveCardsToLocation(deathStar, red1);
        scn.BoardAsPilot(red1, scn.GetLSCard("leader"));
        scn.AttachCardsTo(red1, scn.GetLSCard("torpedoes"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(attackRun);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose provide cover action");
        scn.PassResponses("Choose provide cover action");
        scn.PassAllResponses();
        return scn.game().getModifiersQuerying().isBlownAway(scn.gameState(), Filters.title(Title.Death_Star, true));
    }

    @Test
    public void RebelTechsAtYourWarRoomAddCumulativelyToAnAttackRun() {
        //test1: 13 + 2 is not more than 15
        //test2: 13 + 3 is
        var scn = GetScenario();
        assertFalse(AttackRunBlowsAwayDeathStar(scn, scn.GetLSCard("tech1"), scn.GetLSCard("tech2"))); //test1

        scn = GetScenario();
        assertTrue(AttackRunBlowsAwayDeathStar(scn, scn.GetLSCard("tech1"), scn.GetLSCard("tech2"), scn.GetLSCard("tech3"))); //test2
    }

    @Test
    public void RebelTechSendsItselfToUsedPileToTakeDeathStarTrenchIntoHand() {
        var scn = GetScenario();

        var tech1 = scn.GetLSCard("tech1");
        var warRoom = scn.GetLSCard("warRoom");
        var trench = scn.GetLSCard("trench");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, tech1);

        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(tech1);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, tech1);
        assertTrue(scn.LSHasCardChoiceAvailable(trench));
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(trench);
        scn.PassAllResponses();

        assertInHand(trench);
        assertInZone(Zone.TOP_OF_USED_PILE, tech1);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void RebelTechSearchIsOnlyAtYourWarRoomInYourControlPhase() {
        var scn = GetScenario();
        //test1: not at opponent's war room
        //test2: at your war room, not in opponent's control phase
        //test3: at your war room, in your control phase
        //test4: not in your deploy phase

        var tech1 = scn.GetLSCard("tech1");
        var tech2 = scn.GetLSCard("tech2");
        var warRoom = scn.GetLSCard("warRoom");
        var dsWarRoom = scn.GetDSCard("dsWarRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(dsWarRoom);
        scn.MoveCardsToLocation(warRoom, tech1);
        scn.MoveCardsToLocation(dsWarRoom, tech2);

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(tech1)); //test2

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(tech1)); //test3
        assertFalse(scn.LSCardActionAvailable(tech2)); //test1

        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(tech1)); //test4
    }
}
