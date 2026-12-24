package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_073_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("better", "5_73");
                    put("han", "102_2");
                    put("leia", "102_3");
                    put("chewie", "2_3");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("fett", "5_91");
                    put("rifle", "5_179");
                    put("precision", "4_129");
                    put("wrong", "5_157");
                }},
                10, 10,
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
    public void ThisIsEvenBetterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("better").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** Vader and three stormtroopers attack; Dark Side draws 5 (+1 from Vader), Light Side draws 0. */
        private void DSWinsBattleAgainst(VirtualTableScenario scn, PhysicalCardImpl... rebels) {
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLSHand(scn.GetLSCard("better"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
            scn.MoveCardsToLocation(site, rebels);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareDSDestiny(5);
            scn.PrepareLSDestiny(0);
            scn.SkipToDamageSegment(true);
            scn.PassDamageSegmentActions();
        }

    @Test
    public void ThisIsEvenBetterForfeitsHanToSatisfyAllBattleDamageAndAttrition() {
        var scn = GetScenario();
        var better = scn.GetLSCard("better");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        DSWinsBattleAgainst(scn, han, leia);
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
        assertEquals(6, scn.GetUnpaidLSAttrition());
        int lifeForce = scn.GetLSLifeForceRemaining();

        assertTrue(scn.LSCardPlayAvailable(better, "Forfeit"));
        scn.LSPlayCard(better, "Forfeit");
        assertTrue(scn.LSHasCardChoicesAvailable(han, leia));
        scn.LSChooseCard(han);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, han);
        assertAtLocation(scn.GetDSStartingLocation(), leia);
        assertEquals(lifeForce, scn.GetLSLifeForceRemaining());
        assertFalse(scn.IsActiveBattle());
        assertInZone(Zone.LOST_PILE, better);
    }

    @Test
    public void ThisIsEvenBetterMayForfeitLeiaInsteadOfHan() {
        var scn = GetScenario();
        var better = scn.GetLSCard("better");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        DSWinsBattleAgainst(scn, han, leia);
        scn.LSPlayCardAndPassResponses(better, "Forfeit", leia);

        assertInZone(Zone.LOST_PILE, leia);
        assertAtLocation(scn.GetDSStartingLocation(), han);
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void ThisIsEvenBetterMayBeDeclinedLeavingDamageToBePaid() {
        var scn = GetScenario();
        var better = scn.GetLSCard("better");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        DSWinsBattleAgainst(scn, han, leia);
        assertTrue(scn.LSCardPlayAvailable(better, "Forfeit"));
        scn.LSPass();

        assertInZone(Zone.HAND, better);
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertAtLocation(scn.GetDSStartingLocation(), han, leia);
    }

    @Test
    public void ThisIsEvenBetterCannotForfeitWhenLeiaIsNotInTheLostBattle() {
        var scn = GetScenario();
        //test1: the payment itself is asked at once, with no response offered before it
        var better = scn.GetLSCard("better");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        DSWinsBattleAgainst(scn, han, luke);

        assertTrue(scn.AwaitingLSBattleDamagePayment()); //test1
    }

    @Test
    public void ThisIsEvenBetterCannotForfeitWhenYouWonTheBattle() {
        var scn = GetScenario();
        var better = scn.GetLSCard("better");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(better);
        scn.MoveCardsToLocation(site, vader, han, leia, luke, chewie);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(0);
        scn.SkipToDamageSegment(true);
        scn.PassDamageSegmentActions();

        assertTrue(scn.LSWonBattle());
        scn.DSPayBattleDamageFromReserveDeck();
        assertEquals(6, scn.GetUnpaidLSAttrition());
        assertTrue(scn.AwaitingLSAttritionPayment());
    }

    @Test
    public void ThisIsEvenBetterDoesNotSatisfyAttritionWithCharacterThatMayNotSatisfyAttrition() {
        var scn = GetScenario();
        //test1: a 'hit' character may not be used to satisfy attrition while Precision Targeting is on table
        //test2: battle damage is still satisfied
        var better = scn.GetLSCard("better");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var fett = scn.GetDSCard("fett");
        var rifle = scn.GetDSCard("rifle");
        var precision = scn.GetDSCard("precision");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(better);
        scn.MoveCardsToDSSideOfTable(precision);
        scn.MoveCardsToLocation(site, vader, fett, han, leia);
        scn.AttachCardsTo(fett, rifle);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertTrue(han.isHit());
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(0);
        scn.SkipToDamageSegment(true);
        scn.PassDamageSegmentActions();
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
        assertEquals(6, scn.GetUnpaidLSAttrition());

        scn.LSPlayCardAndPassResponses(better, "Forfeit", han);

        assertInZone(Zone.LOST_PILE, han);
        assertTrue(scn.IsActiveBattle());
        assertEquals(6, scn.GetUnpaidLSAttrition()); //test1
        assertEquals(0, scn.GetUnpaidLSBattleDamage()); //test2
    }

    @Test
    public void ThisIsEvenBetterAddsOneBattleDestinyWhenHanIsCaptiveAndLeiaIsInBattle() {
        var scn = GetScenario();
        var better = scn.GetLSCard("better");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var fett = scn.GetDSCard("fett");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(better);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), fett);
        scn.CaptureCardWith(fett, han);
        scn.MoveCardsToLocation(site, vader, leia, scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        assertEquals(1, scn.GetLSBattleDestinyCount());

        assertTrue(scn.LSCardPlayAvailable(better));
        scn.LSPlayCard(better, "Add one battle destiny");
        scn.PassAllResponses();

        assertEquals(2, scn.GetLSBattleDestinyCount());
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void ThisIsEvenBetterAddsOneBattleDestinyWhenLeiaIsCaptiveAndHanIsInBattle() {
        var scn = GetScenario();
        var better = scn.GetLSCard("better");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var fett = scn.GetDSCard("fett");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(better);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), fett);
        scn.CaptureCardWith(fett, leia);
        scn.MoveCardsToLocation(site, vader, han, scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        assertEquals(1, scn.GetLSBattleDestinyCount());

        scn.LSPlayCard(better);
        scn.PassAllResponses();

        assertEquals(2, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void ThisIsEvenBetterDoesNotAddBattleDestinyWhenHanIsCaptiveButLeiaIsNotInBattle() {
        var scn = GetScenario();
        var better = scn.GetLSCard("better");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var fett = scn.GetDSCard("fett");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(better);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), fett, leia);
        scn.CaptureCardWith(fett, han);
        scn.MoveCardsToLocation(site, vader, luke);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();

        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSCardPlayAvailable(better));
    }

    @Test
    public void ThisIsEvenBetterDoesNotAddBattleDestinyWhenHanIsFree() {
        var scn = GetScenario();
        var better = scn.GetLSCard("better");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(better);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        scn.MoveCardsToLocation(site, vader, leia);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();

        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSCardPlayAvailable(better));
    }

    @Test
    public void ThisIsEvenBetterCancelsThisIsStillWrong() {
        var scn = GetScenario();
        var better = scn.GetLSCard("better");
        var wrong = scn.GetDSCard("wrong");

        scn.StartGame();
        scn.MoveCardsToLSHand(better);
        scn.MoveCardsToDSHand(wrong);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.LSAnyDecisionsAvailable());
        scn.DSPlayCard(wrong);

        assertTrue(scn.LSCardPlayAvailable(better, "Cancel"));
        scn.LSPlayCard(better, "Cancel");
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, wrong);
        assertInZone(Zone.LOST_PILE, better);
        assertTrue(scn.AwaitingLSDeployPhaseActions() || scn.AwaitingDSDeployPhaseActions());
    }
}
