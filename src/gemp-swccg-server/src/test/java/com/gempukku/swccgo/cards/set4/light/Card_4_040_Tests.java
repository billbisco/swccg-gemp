package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("professor", "4_40");
                    put("threepio", "1_5");
                    put("artoo", "2_14");
                    put("speeder", "3_69");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("dantooine", "1_282");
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
    public void TheProfessorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("professor").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TheProfessorCostsThreeForceToDeploy() {
        var scn = GetScenario();
        var professor = scn.GetLSCard("professor");

        scn.StartGame();
        scn.MoveCardsToLSHand(professor);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(professor);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, professor);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void TheProfessorDeploysFreeWithThreepioOnTable() {
        var scn = GetScenario();
        var professor = scn.GetLSCard("professor");
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        scn.MoveCardsToLSHand(professor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), threepio);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(professor);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, professor);
        assertEquals(force, scn.GetLSForcePileCount());
    }

        /** Star Destroyer (8) against Corellian Corvette (5): 3 battle damage or more against Light Side. */
        private void LoseBattleInCorvette(VirtualTableScenario scn) {
            var dantooine = scn.GetDSCard("dantooine");
            scn.MoveLocationToTable(dantooine);
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("professor"));
            scn.MoveCardsToLocation(dantooine, scn.GetDSCard("destroyer"), scn.GetLSCard("corvette"));
            scn.BoardAsPassenger(scn.GetLSCard("corvette"), scn.GetLSCard("threepio"));
        }

        private void ReachDamagePayment(VirtualTableScenario scn) {
            scn.LSActivateForceCheat(4);
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("dantooine"));
            scn.SkipToDamageSegment(false);
            scn.PassDamageSegmentActions();
        }

    @Test
    public void TheProfessorUsesForceToReduceBattleDamageByThatAmount() {
        var scn = GetScenario();
        var professor = scn.GetLSCard("professor");

        scn.StartGame();
        LoseBattleInCorvette(scn);
        ReachDamagePayment(scn);
        int damage = scn.GetUnpaidLSBattleDamage();
        int force = scn.GetLSForcePileCount();

        scn.LSUseCardAction(professor);
        scn.LSDecided(2);
        scn.PassForceUseResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertEquals(damage - 2, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void TheProfessorReducesByOneMoreWithAnAstromechAlsoAboard() {
        var scn = GetScenario();
        var professor = scn.GetLSCard("professor");
        var corvette = scn.GetLSCard("corvette");
        var artoo = scn.GetLSCard("artoo");

        scn.StartGame();
        LoseBattleInCorvette(scn);
        scn.BoardAsPassenger(corvette, artoo);
        ReachDamagePayment(scn);
        int damage = scn.GetUnpaidLSBattleDamage();
        int force = scn.GetLSForcePileCount();

        scn.LSUseCardAction(professor);
        scn.LSDecided(1);
        scn.PassForceUseResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(damage - 2, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void TheProfessorCannotReduceBattleDamageWithoutProtocolDroidAboard() {
        var scn = GetScenario();
        //test1: Threepio is in the battle at a site but not aboard a starship or vehicle
        var professor = scn.GetLSCard("professor");
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(professor);
        scn.MoveCardsToLocation(site, threepio, scn.GetLSFiller(1), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetDSFiller(5));
        scn.LSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();

        assertTrue(scn.AwaitingLSBattleDamagePayment()); //test1
    }

    @Test
    public void TheProfessorWorksWithProtocolDroidAboardAVehicleAndMayBeDeclined() {
        var scn = GetScenario();
        var professor = scn.GetLSCard("professor");
        var threepio = scn.GetLSCard("threepio");
        var speeder = scn.GetLSCard("speeder");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(professor);
        scn.MoveCardsToLocation(site, speeder);
        scn.BoardAsPassenger(speeder, threepio);
        for (int i = 1; i <= 6; ++i)
            scn.MoveCardsToLocation(site, scn.GetDSFiller(i));
        scn.LSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        int damage = scn.GetUnpaidLSBattleDamage();
        assertTrue(damage > 0);
        assertTrue(scn.LSCardActionAvailable(professor));
        scn.LSPass();

        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void TheProfessorCannotReduceBattleDamageWithoutForceToUse() {
        var scn = GetScenario();
        var professor = scn.GetLSCard("professor");

        scn.StartGame();
        LoseBattleInCorvette(scn);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("dantooine"));
        scn.DrainLSForcePileTo(0);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();

        assertTrue(scn.AwaitingLSBattleDamagePayment());
    }
}
