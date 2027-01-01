package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_099_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("precise", "7_99");
                    put("xwing", "1_146");
                    put("cannon", "7_162");
                    put("luke", "1_19");
                    put("marketplace", "12_85");
                }},
                new HashMap<>() {{
                    put("custom", "1_306");
                    put("vader", "1_168");
                    put("devastator", "1_301");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void PreciseHitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("precise").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** An armed X-wing battles Vader's Custom TIE and the Devastator at Tibrin on Light Side's turn. */
    private void XwingBattles(VirtualTableScenario scn) {
        var precise = scn.GetLSCard("precise");
        var xwing = scn.GetLSCard("xwing");
        var cannon = scn.GetLSCard("cannon");
        var custom = scn.GetDSCard("custom");
        var vader = scn.GetDSCard("vader");
        var devastator = scn.GetDSCard("devastator");
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(precise);
        scn.MoveCardsToLocation(system, xwing, custom, devastator);
        scn.BoardAsPilot(custom, vader);
        scn.AttachCardsTo(xwing, cannon);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
    }

    @Test
    public void PreciseHitReducesPowerOfTargetByFourUntilEndOfTurnInsteadOfFiringYourStarshipWeapon() {
        var scn = GetScenario();
        //test1: the X-wing Laser Cannon may target only starfighters, so the Devastator may not be chosen
        //test2: power -4 until end of turn
        //test3: the cannon counts as fired
        //test4: played as a Used Interrupt
        var precise = scn.GetLSCard("precise");
        var cannon = scn.GetLSCard("cannon");
        var custom = scn.GetDSCard("custom");
        var devastator = scn.GetDSCard("devastator");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tie);
        XwingBattles(scn);
        int power = scn.GetPower(custom);
        assertTrue(scn.LSCardActionAvailable(cannon));
        scn.LSPlayUsedInterrupt(precise);
        scn.LSChooseCard(cannon);
        assertTrue(scn.LSHasCardChoicesNotAvailable(devastator, tie)); //test1
        scn.LSChooseCard(custom);
        scn.PassAllResponses();
        assertEquals(power - 4, scn.GetPower(custom)); //test2
        assertInZone(Zone.USED_PILE, precise); //test4
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(cannon)); //test3
        scn.SkipToDamageSegment(false);
        while (scn.AwaitingLSBattleDamagePayment()) {
            scn.LSPayBattleDamageFromReserveDeck();
        }
        assertFalse(scn.IsActiveBattle());
        assertEquals(power - 4, scn.GetPower(custom));
        scn.SkipToDSTurn();
        assertEquals(power, scn.GetPower(custom));
    }

    @Test
    public void PreciseHitCannotReducePowerAfterTheWeaponWasFired() {
        var scn = GetScenario();
        var precise = scn.GetLSCard("precise");
        var cannon = scn.GetLSCard("cannon");
        var custom = scn.GetDSCard("custom");
        scn.StartGame();
        XwingBattles(scn);
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(cannon);
        scn.LSChooseCard(custom);
        scn.LSDecided(0);
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(precise));
    }

    @Test
    public void PreciseHitNeedsYourStarshipWeaponInTheBattle() {
        var scn = GetScenario();
        var precise = scn.GetLSCard("precise");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(precise);
        scn.MoveCardsToLocation(system, xwing, tie);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        assertFalse(scn.LSCardPlayAvailable(precise));
    }

    @Test
    public void PreciseHitCannotReducePowerOutsideBattle() {
        var scn = GetScenario();
        var precise = scn.GetLSCard("precise");
        var xwing = scn.GetLSCard("xwing");
        var cannon = scn.GetLSCard("cannon");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveCardsToLSHand(precise);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing, tie);
        scn.AttachCardsTo(xwing, cannon);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(precise));
    }

    /** Dark Side draws a battle destiny of 5 (Vader adds 1); Light Side has the Force before responding. */
    private void DSDrawsBattleDestiny(VirtualTableScenario scn, int lightForce) {
        scn.DrainLSForcePileTo(lightForce);
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("battle destiny?"));
        scn.DSChooseYes();
    }

    @Test
    public void PreciseHitUsesThreeForceToCancelOneBattleDestinyJustDrawn() {
        var scn = GetScenario();
        //test1: played as a Lost Interrupt for 3 Force
        //test2: Dark Side's battle destiny does not count
        var precise = scn.GetLSCard("precise");
        scn.StartGame();
        XwingBattles(scn);
        DSDrawsBattleDestiny(scn, 3);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(precise));
        scn.LSPlayLostInterrupt(precise);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount()); //test1
        assertInZone(Zone.LOST_PILE, precise);
        assertEquals(0, scn.GetDSTotalDestiny()); //test2
    }

    @Test
    public void PreciseHitCannotCancelBattleDestinyWithTwoForce() {
        var scn = GetScenario();
        var precise = scn.GetLSCard("precise");
        scn.StartGame();
        XwingBattles(scn);
        DSDrawsBattleDestiny(scn, 2);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardPlayAvailable(precise));
            return scn.LSDecisionAvailable("Choose Force to lose");
        });
        assertEquals(5 + 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void PreciseHitCannotCancelBattleDestinyAtASite() {
        var scn = GetScenario();
        var precise = scn.GetLSCard("precise");
        var luke = scn.GetLSCard("luke");
        var marketplace = scn.GetLSCard("marketplace");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(marketplace);
        scn.MoveCardsToLSHand(precise);
        scn.MoveCardsToLocation(marketplace, luke, vader);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        scn.LSChooseNo();
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("battle destiny?"));
        scn.DSChooseYes();
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardPlayAvailable(precise));
            return scn.LSDecisionAvailable("Choose Force to lose");
        });
        assertEquals(5 + 1, scn.GetDSTotalDestiny());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
