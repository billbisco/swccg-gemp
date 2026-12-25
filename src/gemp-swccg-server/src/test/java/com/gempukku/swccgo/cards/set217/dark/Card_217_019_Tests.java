package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Variable;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Qi'ra, Top Lieutenant */
public class Card_217_019_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("chewie", "2_3"); // Chewbacca
                    put("worse", "1_90"); // It Could Be Worse
                }},
                new HashMap<>() {{
                    put("card", "217_19"); // Qi'ra, Top Lieutenant
                    put("plans", "7_240"); // Secret Plans
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void QiraTopLieutenantStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Qi'ra, Top Lieutenant", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
            add(Keyword.GANGSTER);
            add(Keyword.CRIMSON_DAWN);
        }});
        assertEquals(Species.CORELLIAN, card.getSpecies());
        assertEquals(5, card.getSpecialDefenseValue(), scn.epsilon);
    }

    private VirtualTableScenario GetLostBattle(String friend) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard(friend), scn.GetLSCard("chewie"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        assertTrue(scn.GetUnpaidDSBattleDamage() > 4);
        return scn;
    }

    @Test
    public void QiraTopLieutenantSatisfiesAllBattleDamageWhenForfeitedWithHan() {
        var scn = GetLostBattle("han");
        scn.DSUseCardAction(scn.GetDSCard("card"), "Forfeit");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        assertFalse(scn.AwaitingDSBattleDamagePayment());
    }

    @Test
    public void QiraTopLieutenantMayNotSatisfyAllBattleDamageWithoutHan() {
        var scn = GetLostBattle("leia");
        assertTrue(scn.AwaitingDSBattleDamagePayment());
    }

    private int GetForceNeededToRetrieve(boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("plans"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        if (occupied) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        return (int) scn.game().getModifiersQuerying().getVariableValue(scn.gameState(), scn.GetDSCard("plans"), Variable.X, 1);
    }

    @Test
    public void QiraTopLieutenantDoublesXOnSecretPlansUnlessOpponentOccupiesBattlegroundSite() {
        assertEquals(2, GetForceNeededToRetrieve(false));
        assertEquals(1, GetForceNeededToRetrieve(true));
    }

    private boolean IsItCouldBeWorseCanceled(boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        if (occupied) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("worse"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("Optional responses") && scn.LSCardPlayAvailable(scn.GetLSCard("worse"))); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("worse"));
        scn.LSDecided(1);
        scn.PassAllResponses();
        return scn.GetLSCard("worse").getZone() == Zone.TOP_OF_LOST_PILE;
    }

    @Test
    public void QiraTopLieutenantCancelsItCouldBeWorseUnlessOpponentOccupiesBattlegroundSite() {
        assertTrue(IsItCouldBeWorseCanceled(false));
        assertFalse(IsItCouldBeWorseCanceled(true));
    }
}
