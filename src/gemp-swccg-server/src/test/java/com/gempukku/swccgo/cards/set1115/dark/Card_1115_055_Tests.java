package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class Card_1115_055_Tests {
    private static final String CANCEL = "Maul disembarks to cancel Jedi attrition immunity";

    private VirtualTableScenario scenario() {
        return scenario(StartingSetup.DefaultLSGroundLocation);
    }

    private VirtualTableScenario scenario(StartingSetup lightStart) {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("obi", "1_21", "rebel", "1_28", "luke", "1_19")),
                new HashMap<>(Map.of("speeder", "1115_55", "maul", "11_54", "trooper", "1_194",
                        "site", "5_169")), 22, 22, lightStart,
                StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts, StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("site"));
        return scn;
    }

    @Test public void MaulsSithSpeederStatsIconsAndLoreAreCorrect() {
        var scn = scenario();
        var b = scn.GetDSCard("speeder").getBlueprint();
        assertEquals("Maul's Sith Speeder", b.getTitle());
        assertEquals(Side.DARK, b.getSide());
        assertEquals(Uniqueness.UNIQUE, b.getUniqueness());
        assertEquals(CardSubtype.TRANSPORT, b.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, b.getExpansionSet());
        assertEquals(Rarity.V, b.getRarity());
        assertTrue(b.hasVirtualSuffix());
        assertEquals(5, b.getDestiny(), scn.epsilon);
        assertEquals(1, b.getDeployCost(), scn.epsilon);
        assertEquals(1, b.getPower(), scn.epsilon);
        assertEquals(6, b.getManeuver(), scn.epsilon);
        assertNull(b.getArmor());
        assertEquals(6, b.getLandspeed(), scn.epsilon);
        assertEquals(2, b.getForfeit(), scn.epsilon);
        assertEquals(1, b.getPilotCapacity());
        assertEquals(0, b.getPassengerCapacity());
        assertEquals("Attain speeds of up to 600 kph. 3 meters long. Extremely difficult to control at high speeds. Dengar rode a similar swoop when injured in a race with Han at Agrilat.", b.getLore());
        scn.BlueprintCardTypeCheck(b, new ArrayList<>(List.of(CardType.VEHICLE)));
        scn.BlueprintIconCheck(b, new ArrayList<>(List.of(Icon.VEHICLE, Icon.SPECIAL_EDITION)));
        scn.BlueprintKeywordCheck(b, new ArrayList<>(List.of(Keyword.SWOOP)));
    }

    @Test public void MaulsSithSpeederAdmitsMaulAsDriverAndNoTrooper() {
        var scn = scenario();
        var site = scn.GetDSCard("site");
        var speeder = scn.GetDSCard("speeder");
        var maul = scn.GetDSCard("maul");
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(site, speeder, maul, trooper);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(trooper, "Embark"));
        assertTrue(scn.DSCardActionAvailable(maul, "Embark"));
        scn.DSUseCardAction(maul, "Embark");
        scn.PassAllResponses();
        assertTrue(Filters.driving(speeder).accepts(scn.game(), maul));
        if (scn.LSGetDecision() instanceof CardActionSelectionDecision) scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(speeder, CANCEL));
    }

    private VirtualTableScenario reactScenario(boolean withMaul, int availableForce) {
        var scn = scenario();
        var site = scn.GetDSCard("site");
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("speeder"), scn.GetDSCard("trooper"));
        if (withMaul) scn.MoveCardsToDSHand(scn.GetDSCard("maul"));
        else scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("maul"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(availableForce);
        scn.LSForceDrainAt(site);
        return scn;
    }

    @Test public void MaulsSithSpeederReactsWithMaulAndPaysForBothCards() {
        var scn = reactScenario(true, 9);
        var speeder = scn.GetDSCard("speeder");
        var maul = scn.GetDSCard("maul");
        var site = scn.GetDSCard("site");
        int forceBefore = scn.GetDSForcePileCount();
        assertTrue(scn.DSCardPlayAvailable(speeder));
        scn.DSPlayCard(speeder);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose a driver from hand");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(maul);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertSame(site, speeder.getAtLocation());
        assertTrue(Filters.driving(speeder).accepts(scn.game(), maul));
        assertEquals(forceBefore - 9, scn.GetDSForcePileCount());
    }

    @Test public void MaulsSithSpeederCannotReactWithoutMaulOrWithOneForceTooLittle() {
        for (var scn : List.of(reactScenario(false, 9), reactScenario(true, 8))) {
            assertFalse(scn.DSGetDecision() instanceof CardActionSelectionDecision
                    && scn.DSCardPlayAvailable(scn.GetDSCard("speeder")));
            assertInZone(Zone.HAND, scn.GetDSCard("speeder"));
        }
    }

    private VirtualTableScenario battle(boolean driver, boolean jediHere) {
        var scn = scenario();
        var site = scn.GetDSCard("site");
        var speeder = scn.GetDSCard("speeder");
        var maul = scn.GetDSCard("maul");
        scn.MoveCardsToLocation(site, speeder, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(jediHere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
        if (!jediHere) scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        if (driver) scn.BoardAsPilot(speeder, maul);
        else scn.MoveCardsToLocation(site, maul);
        scn.EnsureDSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(1);
        scn.PrepareLSDestiny(6);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test public void MaulsSithSpeederDisembarksDuringBattleAndCancelsOnlyHereForThisBattle() {
        var scn = battle(true, true);
        var speeder = scn.GetDSCard("speeder");
        var maul = scn.GetDSCard("maul");
        var obi = scn.GetLSCard("obi");
        var querying = scn.game().getModifiersQuerying();
        assertTrue(querying.hasAnyImmunityToAttrition(scn.gameState(), obi));
        assertTrue(querying.getImmunityToAttritionLessThan(scn.gameState(), speeder) > 99);
        reachDarkBattleActions(scn);
        assertTrue(scn.DSCardActionAvailable(speeder, CANCEL));
        scn.DSUseCardAction(speeder, CANCEL);
        scn.DSChooseCard(obi);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, speeder);
        assertInZone(Zone.AT_LOCATION, maul);
        assertSame(scn.GetDSCard("site"), maul.getAtLocation());
        assertFalse(querying.hasAnyImmunityToAttrition(scn.gameState(), obi));
        assertFalse(scn.DSGetDecision() instanceof CardActionSelectionDecision
                && scn.DSCardActionAvailable(speeder, CANCEL));
        finishBattle(scn);
        assertTrue(querying.hasAnyImmunityToAttrition(scn.gameState(), obi));
    }

    @Test public void MaulsSithSpeederCannotCancelIfMaulIsNotDrivingOrJediIsElsewhere() {
        for (var scn : List.of(battle(false, true), battle(true, false))) {
            reachDarkBattleActions(scn);
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("speeder"), CANCEL));
        }
    }

    @Test public void MaulsSithSpeederCanRemainInPlayThroughAttrition() {
        // The Hyperdrive Generator's Gone grants immunity to Maul, not to the Speeder.
        var scn = scenario(new StartingSetup() {
            @Override public HashMap<String, String> Cards() {
                return new HashMap<>(Map.of("hyperdrive", "12_89", "junkyard", "12_87",
                        "outskirts", "11_42", "credits", "12_42"));
            }

            @Override public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 10 && scn.LSGetDecision() != null; i++) {
                    if (scn.LSDecisionAvailable("On which side")) scn.LSChoose("Left");
                    else if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("junkyard"))) scn.LSChooseCard(scn.GetLSCard("junkyard"));
                    else if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("outskirts"))) scn.LSChooseCard(scn.GetLSCard("outskirts"));
                    else if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("credits"))) scn.LSChooseCard(scn.GetLSCard("credits"));
                    else return;
                }
            }
        });
        var site = scn.GetDSCard("site");
        var speeder = scn.GetDSCard("speeder");
        var maul = scn.GetDSCard("maul");
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("hyperdrive"));
        scn.MoveCardsToLocation(site, speeder, maul, scn.GetLSCard("obi"));
        scn.BoardAsPilot(speeder, maul);
        scn.EnsureDSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(7);
        scn.PrepareLSDestiny(4);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        scn.PassDamageSegmentActions();
        while (scn.AwaitingLSBattleDamagePayment()) scn.LSPayBattleDamageFromReserveDeck();
        assertEquals(4, scn.GetUnpaidDSAttrition());
        assertEquals(0, scn.GetUnpaidDSBattleDamage());
        scn.DSExpectDecision("Choose a card from battle to forfeit (if desired)");
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.AT_LOCATION, speeder);
        assertSame(speeder, maul.getAttachedTo());
    }

    private void reachDarkBattleActions(VirtualTableScenario scn) {
        for (int i = 0; i < 18; i++) {
            if (scn.AwaitingDSWeaponsSegmentActions()) return;
            if (scn.LSGetDecision() instanceof CardActionSelectionDecision) scn.LSPass();
            else if (scn.DSGetDecision() instanceof CardActionSelectionDecision) scn.DSPass();
            else fail();
        }
        fail();
    }

    private void finishBattle(VirtualTableScenario scn) {
        for (int i = 0; i < 100 && scn.gameState().getBattleState() != null; i++) {
            if (scn.DSDecisionAvailable("battle destiny?")) scn.DSChooseYes();
            else if (scn.LSDecisionAvailable("battle destiny?")) scn.LSChooseNo();
            else if (scn.AwaitingDSForceLossPayment()) scn.DSPayRemainingForceLossFromReserveDeck();
            else if (scn.AwaitingLSForceLossPayment()) scn.LSPayRemainingForceLossFromReserveDeck();
            else if (scn.AwaitingLSAttritionPayment()) {
                assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("obi")));
                scn.LSChooseCard(scn.GetLSCard("rebel"));
            } else if (scn.AwaitingDSBattleDamagePayment()) scn.DSPayBattleDamageFromReserveDeck();
            else if (scn.AwaitingLSBattleDamagePayment()) scn.LSPayBattleDamageFromReserveDeck();
            else if (scn.LSGetDecision() instanceof CardActionSelectionDecision) scn.LSPass();
            else if (scn.DSGetDecision() instanceof CardActionSelectionDecision) scn.DSPass();
            else fail();
        }
        assertNull(scn.gameState().getBattleState());
    }
}
