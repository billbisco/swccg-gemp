package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ephant Mon */
public class Card_6_101_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("doallyn", "6_38"); // Sergeant Doallyn
                    put("vader", "4_2"); // Yoda
                    put("plaza", "5_84"); // Cloud City: Upper Plaza Corridor
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("card", "6_101"); // Ephant Mon
                    put("jabba", "6_109"); // Jabba The Hutt
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EphantMonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ephant Mon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.LEADER);
        }});
        assertEquals(Species.CHEVIN, card.getSpecies());
    }

    @Test
    public void EphantMonPreventsOpponentsSpiesGamblersAndThievesFromDeployingToSameSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leia"), scn.GetLSCard("luke"), scn.GetLSCard("doallyn"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (String name : new String[] {"leia", "doallyn"}) {
            scn.LSDeployCard(scn.GetLSCard(name));
            assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
            scn.LSDecline();
        }
        scn.LSDeployCard(scn.GetLSCard("luke"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
    }
    @Test
    public void EphantMonPreventsOpponentsSpiesFromMovingToSameSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLocation(scn.GetLSCard("plaza"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("leia")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.LSMoveCard(scn.GetLSCard("luke"), scn.GetLSCard("plaza"));
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("leia")));
    }

    /** Light Side attacks Ephant Mon, perhaps with Jabba, with much more power. */
    private VirtualTableScenario GetBattle(boolean withJabba) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"), scn.GetLSCard("obiwan"));
        if (withJabba) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }
    @Test
    public void EphantMonPowerPlusTwoWhenInBattleWithJabba() {
        var scn = GetBattle(true);
        assertEquals(2 + 2, scn.GetPower(scn.GetDSCard("card")));
        scn = GetBattle(false);
        assertEquals(2, scn.GetPower(scn.GetDSCard("card")));
    }

    @Test
    public void EphantMonMayBeForfeitedToSatisfyAllBattleDamageAndAttritionWhenWithJabba() {
        var scn = GetBattle(true);
        scn.PrepareLSDestiny(5);
        scn.SkipToDamageSegment(true);
        assertTrue(scn.GetUnpaidDSBattleDamage() > 2);
        assertTrue(scn.GetUnpaidDSAttrition() > 2);
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "satisfy all battle damage and attrition");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void EphantMonMayNotSatisfyAllBattleDamageWithoutJabba() {
        var scn = GetBattle(false);
        scn.PrepareLSDestiny(5);
        scn.SkipToDamageSegment(true);
        int damage = scn.GetUnpaidDSBattleDamage();
        assertTrue(damage > 2);
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("card"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        assertEquals(damage - 2, scn.GetUnpaidDSBattleDamage());
    }
}
