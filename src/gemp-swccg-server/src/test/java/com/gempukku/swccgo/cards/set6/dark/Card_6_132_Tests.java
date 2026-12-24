package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_132_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("marksman", "6_132");
                    put("rifle", "1_317");
                    put("cantina", "1_290");
                    put("stormtrooper", "1_194");
                    put("rifle2", "1_317");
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
    public void WeequayMarksmanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("marksman").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ASSASSIN);
        }});
    }

    @Test
    public void WeequayMarksmanDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var marksman = scn.GetDSCard("marksman");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToDSHand(marksman);
        scn.MoveLocationToTable(cantina);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(marksman);
        assertTrue(scn.DSHasCardChoicesAvailable(site, cantina));
        assertFalse(scn.DSHasCardChoiceAvailable(chasm));
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    /** The marksman, with 6 Force left, fires an Imperial blaster (1 Force) at Luke in the control phase and draws this destiny. */
    private void MarksmanFiresInControlPhase(VirtualTableScenario scn, int destiny) {
        var luke = scn.GetLSCard("luke");
        var marksman = scn.GetDSCard("marksman");
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, marksman, luke);
        scn.AttachCardsTo(marksman, rifle);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(6);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(marksman);
        scn.DSChooseCard(rifle);
    }

    @Test
    public void WeequayMarksmanFiresWeaponDuringYourControlPhaseAtDoubleForce() {
        var scn = GetScenario();
        //test1: 2 Force instead of 1
        //test2: only one weapon in the phase
        //test3: a character hit outside a battle is lost anyway
        var luke = scn.GetLSCard("luke");
        var marksman = scn.GetDSCard("marksman");

        scn.StartGame();
        MarksmanFiresInControlPhase(scn, 7);
        scn.PassAllResponses();
        assertEquals(6 - 2, scn.GetDSForcePileCount()); //test1
        assertInZone(Zone.LOST_PILE, luke); //test3
        scn.LSExpectDecision("Choose Control action");
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(marksman)); //test2
    }

    @Test
    public void WeequayMarksmanFiresAtNormalForceInBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var marksman = scn.GetDSCard("marksman");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, marksman, luke);
        scn.AttachCardsTo(marksman, rifle);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.EnsureDSForcePile(3);
        scn.PrepareDSDestiny(1);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void WeequayMarksmanCannotFireInDeployPhaseOrOpponentsControlPhase() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var marksman = scn.GetDSCard("marksman");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, marksman, luke);
        scn.AttachCardsTo(marksman, rifle);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(marksman));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardActionAvailable(marksman));
    }

    /** The shooter's blaster 'hits' Luke in battle; Dark Side is left with this much Force. */
    private void DSHitsLukeInBattle(VirtualTableScenario scn, PhysicalCardImpl shooter, PhysicalCardImpl weapon, int force) {
        var luke = scn.GetLSCard("luke");
        var marksman = scn.GetDSCard("marksman");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, marksman, shooter, luke);
        scn.AttachCardsTo(shooter, weapon);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.EnsureDSForcePile(force + 1);
        scn.DrainDSForcePileTo(force + 1);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(weapon);
        scn.DSChooseCard(luke);
    }

    private void PassUntilDarkSideMayUseMarksman(VirtualTableScenario scn) {
        var marksman = scn.GetDSCard("marksman");
        for (int i = 0; i < 40 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(marksman)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void WeequayMarksmanAssassinatesCharacterJustHitByHimForTwoForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var marksman = scn.GetDSCard("marksman");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        DSHitsLukeInBattle(scn, marksman, rifle, 2);
        PassUntilDarkSideMayUseMarksman(scn);
        scn.DSUseCardAction(marksman);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, luke);
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void WeequayMarksmanMayLeaveHitCharacterInPlay() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var marksman = scn.GetDSCard("marksman");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSHitsLukeInBattle(scn, marksman, rifle, 2);
        scn.PassAllResponsesUntil("weapons segment");
        assertAtLocation(site, luke);
        assertTrue(luke.isHit());
        assertEquals(2, scn.GetDSForcePileCount());
    }

    private void FinishFiringWithoutMarksmanBeingAvailable(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var marksman = scn.GetDSCard("marksman");
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(marksman));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(luke.isHit());
    }

    @Test
    public void WeequayMarksmanCannotAssassinateWithOnlyOneForce() {
        var scn = GetScenario();
        var marksman = scn.GetDSCard("marksman");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        DSHitsLukeInBattle(scn, marksman, rifle, 1);
        FinishFiringWithoutMarksmanBeingAvailable(scn);
    }

    @Test
    public void WeequayMarksmanCannotAssassinateCharacterHitByAnotherCharacter() {
        var scn = GetScenario();
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle2 = scn.GetDSCard("rifle2");

        scn.StartGame();
        DSHitsLukeInBattle(scn, stormtrooper, rifle2, 2);
        FinishFiringWithoutMarksmanBeingAvailable(scn);
    }
}
