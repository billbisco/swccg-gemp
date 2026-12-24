package com.gempukku.swccgo.cards.set106.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_106_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("recruit", "106_6");
                    put("recruit2", "106_6");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("ltrooper", "5_3");
                    put("panaka", "12_2");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void RebelTrooperRecruitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("recruit").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TROOPER);
            add(Keyword.RECRUIT);
        }});
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** Deploys the recruit to the Marketplace and returns the Force used. */
    private int ForceUsedToDeploy(VirtualTableScenario scn) {
        var recruit = scn.GetLSCard("recruit");
        scn.MoveCardsToLSHand(recruit);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(recruit, scn.GetDSStartingLocation());
        assertAtLocation(scn.GetDSStartingLocation(), recruit);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void RebelTrooperRecruitDeploysFreeToSameSiteAsRebelLeader() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leia);
        assertEquals(0, ForceUsedToDeploy(scn));
    }

    @Test
    public void RebelTrooperRecruitPaysToDeployWithoutARebelLeaderThere() {
        var scn = GetScenario();
        //test1: a Rebel who is no leader, a leader who is no Rebel, and a Rebel leader elsewhere do not help
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var panaka = scn.GetLSCard("panaka");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, panaka);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        assertEquals(1, ForceUsedToDeploy(scn)); //test1
    }

    @Test
    public void RebelTrooperRecruitAddsOneToPowerOfNonUniqueRebelWarriorPresentOncePerTurnForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only the non-unique Rebel warrior may be chosen
        //test2: power +1 this turn, once per turn
        //test3: gone next turn
        var recruit = scn.GetLSCard("recruit");
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var ltrooper = scn.GetLSCard("ltrooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), recruit, trooper, luke, ltrooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(recruit);
        assertTrue(scn.LSHasCardChoicesNotAvailable(luke, ltrooper, recruit)); //test1
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(2, scn.GetPower(trooper)); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(recruit));
        scn.SkipToDSTurn();
        assertEquals(1, scn.GetPower(trooper)); //test3
    }

    /** Vader (battle destiny 6 + 1) and two stormtroopers battle the recruit and the others. */
    private void DSBattlesWithAttritionOf7(VirtualTableScenario scn, boolean lightSideMayDraw, PhysicalCardImpl... rebels) {
        var recruit = scn.GetLSCard("recruit");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader, scn.GetDSFiller(1), scn.GetDSFiller(2), recruit);
        scn.MoveCardsToLocation(site, rebels);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(6);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassAllResponses();
        if (lightSideMayDraw) {
            scn.LSChooseNo();
        }
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("forfeit"));
        assertEquals(7, scn.GetUnpaidLSAttrition());
        int damage = scn.GetUnpaidLSBattleDamage();
        scn.LSChooseCard(recruit);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, recruit);
        assertEquals(damage - 1, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void RebelTrooperRecruitSatisfiesAllRemainingAttritionWhenForfeitedWithRebelLeader() {
        var scn = GetScenario();
        //test1: all attrition, but only 1 battle damage
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        DSBattlesWithAttritionOf7(scn, true, leia);
        assertEquals(0, scn.GetUnpaidLSAttrition()); //test1
    }

    @Test
    public void RebelTrooperRecruitSatisfiesAllRemainingAttritionWhenForfeitedWithNonRecruitTrooper() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        DSBattlesWithAttritionOf7(scn, false, trooper);
        assertEquals(0, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void RebelTrooperRecruitSatisfiesOnlyHisForfeitValueWithoutAVeteran() {
        var scn = GetScenario();
        //test1: another recruit and Luke are no veterans
        var recruit2 = scn.GetLSCard("recruit2");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        DSBattlesWithAttritionOf7(scn, true, recruit2, luke);
        assertEquals(7 - 1, scn.GetUnpaidLSAttrition()); //test1
    }
}
