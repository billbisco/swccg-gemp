package com.gempukku.swccgo.cards.set1261.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1261_112_Tests {
    @Test public void generatorsUseTheFinalLocationPrinting() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("generators", "1261_112")), new HashMap<>(),
                40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
        var b = scn.GetLSCard("generators").getBlueprint();
        assertEquals(Title.Main_Power_Generators, b.getTitle());
        assertEquals(Title.Hoth, b.getSystemName());
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_6_1, b.getExpansionSet());
        assertEquals(CardSubtype.SITE, b.getCardSubtype()); assertEquals(Uniqueness.UNIQUE, b.getUniqueness());
        assertEquals(Rarity.V, b.getRarity()); assertEquals(Side.LIGHT, b.getSide()); assertTrue(b.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(b, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(b, new ArrayList<>(List.of(Icon.LIGHT_FORCE, Icon.HOTH, Icon.EXTERIOR_SITE, Icon.PLANET, Icon.LEGACY_BLOCK_6)));
        scn.BlueprintKeywordCheck(b, new ArrayList<>(List.of(Keyword.MARKER_1)));
    }

    private VirtualTableScenario generatorsOnTable() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("generators", "1261_112", "rogue1", "3_66",
                "snowspeeder", "3_69", "leia", "1_17")), new HashMap<>(),
                40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
        scn.StartGame();
        return scn;
    }

    @Test public void uniqueSpeedersCannotBeThrownWhileGeneratorsOnTable() {
        var scn = generatorsOnTable();
        var generators = scn.GetLSCard("generators"); var rogue1 = scn.GetLSCard("rogue1");
        var snowspeeder = scn.GetLSCard("snowspeeder"); var leia = scn.GetLSCard("leia");
        scn.MoveLocationToTable(generators);
        scn.MoveCardsToLocation(generators, rogue1, snowspeeder, leia);
        var query = scn.game().getModifiersQuerying(); var state = scn.gameState();
        assertTrue(query.mayNotBeThrown(state, rogue1));
        assertFalse(Filters.canBeThrown.accepts(scn.game(), rogue1));
        // Inverse: non-unique speeders and unique non-speeders are unaffected
        assertFalse(query.mayNotBeThrown(state, snowspeeder));
        assertTrue(Filters.canBeThrown.accepts(scn.game(), snowspeeder));
        assertFalse(query.mayNotBeThrown(state, leia));
    }

    @Test public void uniqueSpeedersMayBeThrownWithoutGeneratorsOnTable() {
        var scn = generatorsOnTable();
        var rogue1 = scn.GetLSCard("rogue1");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rogue1);
        assertFalse(scn.game().getModifiersQuerying().mayNotBeThrown(scn.gameState(), rogue1));
        assertTrue(Filters.canBeThrown.accepts(scn.game(), rogue1));
    }

    private VirtualTableScenario hothScenario(Map<String, String> extraLightCards) {
        var lightCards = new HashMap<>(Map.of("generators", "1261_112", "echo", "3_57", "trench", "3_63"));
        lightCards.putAll(extraLightCards);
        return new VirtualTableScenario(lightCards,
                new HashMap<>(Map.of("perimeter", "3_144", "northridge", "3_149", "blizzard2", "3_155",
                "cannon", "3_158", "ttmg", "3_115")),
                40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
    }

    private static boolean underShield(VirtualTableScenario scn, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().isLocationUnderHothEnergyShield(scn.gameState(), site);
    }

    @Test public void mainPowerGeneratorsShieldNarrowsToThisSiteAndEchoSitesWhileLiberationIsOnTable() {
        var scn = hothScenario(Map.of("objective", "7_137"));
        var generators = scn.GetLSCard("generators"); var echo = scn.GetLSCard("echo"); var trench = scn.GetLSCard("trench");
        var perimeter = scn.GetDSCard("perimeter"); var northridge = scn.GetDSCard("northridge");
        var objective = scn.GetLSCard("objective");
        scn.StartGame();
        for (var site : List.of(generators, trench, perimeter, northridge, echo)) scn.MoveLocationToTable(site);
        for (var site : List.of(generators, echo, trench, perimeter)) assertTrue(underShield(scn, site));
        assertFalse(underShield(scn, northridge));

        scn.MoveCardsToLSSideOfTable(objective);
        assertTrue(underShield(scn, trench));
        scn.gameState().flipCard(scn.game(), objective, true);
        assertEquals(Title.Liberation, objective.getBlueprint().getTitle());
        for (var site : List.of(generators, echo)) assertTrue(underShield(scn, site));
        for (var site : List.of(trench, perimeter, northridge)) assertFalse(underShield(scn, site));
    }

    @Test public void mainPowerGeneratorsPowersArtilleryOnHothOnly() {
        var scn = hothScenario(Map.of("atgar", "3_72"));
        var trench = scn.GetLSCard("trench"); var atgar = scn.GetLSCard("atgar");
        scn.StartGame();
        scn.MoveLocationToTable(trench);
        scn.MoveCardsToLocation(trench, atgar);
        assertFalse(scn.game().getModifiersQuerying().isPowered(scn.gameState(), atgar));
        scn.MoveLocationToTable(scn.GetLSCard("generators"));
        assertTrue(scn.game().getModifiersQuerying().isPowered(scn.gameState(), atgar));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), atgar);
        assertFalse(scn.game().getModifiersQuerying().isPowered(scn.gameState(), atgar));
    }

    private static boolean lossOrControlPhase(VirtualTableScenario scn) {
        return scn.AwaitingLSForceLossPayment() || scn.AwaitingDSControlPhaseActions();
    }

    private static void passUntilLossOrControlPhase(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && !lossOrControlPhase(scn); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(lossOrControlPhase(scn));
    }

    @Test public void mainPowerGeneratorsBlownAwayMakesLightSideLoseEightForce() {
        var scn = hothScenario(Map.of());
        var generators = scn.GetLSCard("generators"); var perimeter = scn.GetDSCard("perimeter");
        var blizzard2 = scn.GetDSCard("blizzard2"); var ttmg = scn.GetDSCard("ttmg");
        scn.StartGame();
        scn.MoveLocationToTable(generators);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, blizzard2);
        scn.AttachCardsTo(blizzard2, scn.GetDSCard("cannon"));
        scn.MoveCardsToHand(ttmg);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.CONTROL);
        // Destiny 7 + 2 (permanent pilot) + 1 (this Defensive Perimeter is controlled) > 8
        scn.PrepareDSDestiny(7);
        int lifeForce = scn.GetLSLifeForceRemaining();
        scn.DSPlayCard(ttmg, "Attempt to 'blow away' Main Power Generators");
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.DSChooseCard(blizzard2);
        passUntilLossOrControlPhase(scn);
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            passUntilLossOrControlPhase(scn);
        }
        assertTrue(generators.isBlownAway());
        assertEquals(lifeForce - 8, scn.GetLSLifeForceRemaining());
    }
}
