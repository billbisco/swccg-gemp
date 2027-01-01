package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_066_Tests {
    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{ put("obiwan", "1_21"); put("luke", "1_19"); put("cantina", "1_128"); put("db94", "1_129"); }},
                new HashMap<>() {{ put("mandalorian", "1115_66"); put("jetpack", "6_140"); put("jetpack2", "6_140"); put("avenger", "1263_19"); put("system", "1_282"); }},
                10, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TheMandalorianStatsIconsAndLoreAreCorrect() {
        var scn = scenario();
        var bp = scn.GetDSCard("mandalorian").getBlueprint();
        assertEquals("The Mandalorian", bp.getTitle());
        assertFalse(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(2, bp.getDestiny(), scn.epsilon);
        assertEquals(4, bp.getDeployCost(), scn.epsilon);
        assertEquals(3, bp.getPower(), scn.epsilon);
        assertEquals(3, bp.getAbility(), scn.epsilon);
        assertEquals(4, bp.getForfeit(), scn.epsilon);
        assertEquals(5, bp.getArmor(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{ add(CardType.ALIEN); }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{ add(Icon.ALIEN); add(Icon.PREMIUM); add(Icon.EPISODE_I); add(Icon.PILOT);
            add(Icon.WARRIOR); add(Icon.PERMANENT_WEAPON); }});
        scn.BlueprintPersonaCheck(bp, new ArrayList<>() {{ }});
        assertEquals("Trade Federation.", bp.getLore());
    }

    @Test
    public void TheMandalorianAddsTwoToPowerOfStarshipHePilots() {
        var scn = scenario();
        scn.StartGame();
        var avenger = scn.GetDSCard("avenger");
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), avenger);
        scn.BoardAsPilot(avenger, scn.GetDSCard("mandalorian"));
        assertEquals(5, scn.GetPower(avenger));
    }

    @Test
    public void TheMandalorianDeploysJetPackOnHimForFreeFromReserveDeck() {
        var scn = scenario();
        var mandalorian = scn.GetDSCard("mandalorian");
        var jetpack = scn.GetDSCard("jetpack");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mandalorian);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        scn.MoveCardsToTopOfDSReserveDeck(jetpack);
        int force = scn.GetDSForcePileCount();
        assertTrue(scn.DSCardActionAvailable(mandalorian, "Deploy Jet Pack"));
        scn.DSUseCardAction(mandalorian, "Deploy Jet Pack");
        scn.DSChooseCard(jetpack);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(mandalorian, jetpack));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    /** "May [download] Jet Pack on him for free" names no time frame: no once-per-turn limit (the One Rule). */
    @Test
    public void TheMandalorianJetPackDeployHasNoOncePerTurnLimit() {
        var scn = scenario();
        var mandalorian = scn.GetDSCard("mandalorian");
        var jetpack = scn.GetDSCard("jetpack");
        var jetpack2 = scn.GetDSCard("jetpack2");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mandalorian);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        scn.MoveCardsToTopOfDSReserveDeck(jetpack);
        scn.DSUseCardAction(mandalorian, "Deploy Jet Pack");
        scn.DSChooseCard(jetpack);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(mandalorian, jetpack));
        scn.LSPass();
        // The first Jet Pack leaves; he may deploy another one in the same turn.
        scn.MoveCardsToTopOfDSLostPile(jetpack);
        scn.MoveCardsToTopOfDSReserveDeck(jetpack2);
        assertTrue(scn.DSCardActionAvailable(mandalorian, "Deploy Jet Pack"));
        scn.DSUseCardAction(mandalorian, "Deploy Jet Pack");
        scn.DSChooseCard(jetpack2);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(mandalorian, jetpack2));
    }

    @Test
    public void TheMandalorianJetPackDeployIsLimitedToYourDeployPhase() {
        var scn = scenario();
        var mandalorian = scn.GetDSCard("mandalorian");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mandalorian);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("jetpack"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        assertFalse(scn.DSCardActionAvailable(mandalorian, "Deploy Jet Pack"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(mandalorian, "Deploy Jet Pack"));
    }

    private int moveCost(boolean withJetPack) {
        var scn = scenario();
        var mandalorian = scn.GetDSCard("mandalorian");
        var cantina = scn.GetLSCard("cantina");
        var db94 = scn.GetLSCard("db94");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(db94);
        assertTrue(scn.IsAdjacentTo(cantina, db94));
        scn.MoveCardsToLocation(cantina, mandalorian);
        if (withJetPack) scn.AttachCardsTo(mandalorian, scn.GetDSCard("jetpack"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSActivateForceCheat(3);
        int force = scn.GetDSForcePileCount();
        assertTrue(scn.DSMoveAvailable(mandalorian));
        scn.DSMoveCard(mandalorian, db94);
        scn.PassAllResponses();
        assertEquals(db94, scn.game().getModifiersQuerying().getLocationThatCardIsAt(scn.gameState(), mandalorian));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void TheMandalorianMovesUsingJetPackForOneLessForce() {
        assertEquals(1, moveCost(false));
        assertEquals(0, moveCost(true));
    }

    private VirtualTableScenario battle(String target) {
        var scn = scenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("mandalorian"), scn.GetLSCard(target));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(3);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn;
    }

    private void fireDualBlasters(VirtualTableScenario scn, String option) {
        var mandalorian = scn.GetDSCard("mandalorian");
        var obiwan = scn.GetLSCard("obiwan");
        int life = scn.GetDSLifeForceRemaining();
        assertTrue(scn.DSCardActionAvailable(mandalorian, "Fire"));
        scn.DSUseCardAction(mandalorian, "Fire");
        scn.DSChooseCard(obiwan);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayForceLossFromForcePile();
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose effect on");
        scn.DSChooseOption(option);
        scn.PassAllResponses();
        assertEquals(life - 1, scn.GetDSLifeForceRemaining());
    }

    @Test
    public void TheMandalorianDualBlastersLoseOneForceTargetJediMayNotFireWeapons() {
        var scn = battle("obiwan");
        var obiwan = scn.GetLSCard("obiwan");
        assertTrue(scn.game().getModifiersQuerying().notProhibitedFromFiringWeapons(scn.gameState(), obiwan));
        fireDualBlasters(scn, "may not fire weapons");
        assertFalse(scn.game().getModifiersQuerying().notProhibitedFromFiringWeapons(scn.gameState(), obiwan));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), obiwan), scn.epsilon);
    }

    @Test
    public void TheMandalorianDualBlastersTargetJediLosesImmunityToAttrition() {
        var scn = battle("obiwan");
        var obiwan = scn.GetLSCard("obiwan");
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), obiwan), scn.epsilon);
        fireDualBlasters(scn, "loses immunity");
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), obiwan), scn.epsilon);
        assertTrue(scn.game().getModifiersQuerying().notProhibitedFromFiringWeapons(scn.gameState(), obiwan));
    }

    @Test
    public void TheMandalorianDualBlastersMayNotTargetNonJedi() {
        var scn = battle("luke");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("mandalorian"), "Fire"));
    }
}
