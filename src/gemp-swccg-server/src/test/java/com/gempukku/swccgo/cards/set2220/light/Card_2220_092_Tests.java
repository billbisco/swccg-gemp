package com.gempukku.swccgo.cards.set2220.light;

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
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1220_92 (Anything Goes only). */
public class Card_2220_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("webb", "2220_92");
                }},
                new HashMap<>() {{
                    put("bay", "1_285");
                    put("deathstar", "2_143");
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
    public void JeroenWebbStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("webb").getBlueprint();

        assertEquals(Title.Jeroen_Webb, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.PILOT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void JeroenWebbDeploysMinusTwoToAnOpponentsMobileSiteAndLowersInfluence() {
        var scn = GetScenario();
        var webb = scn.GetLSCard("webb");
        var bay = scn.GetDSCard("bay");
        var deathstar = scn.GetDSCard("deathstar");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLSHand(webb);
        float mobile = scn.game().getModifiersQuerying().getDeployCost(
                scn.gameState(), webb, webb, bay, false, null, false, 0, null, false);
        float ground = scn.game().getModifiersQuerying().getDeployCost(
                scn.gameState(), webb, webb, site, false, null, false, 0, null, false);
        assertEquals(0, mobile, scn.epsilon);
        assertEquals(2, ground, scn.epsilon);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        scn.LSPlayCard(webb);
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        assertEquals(bay, webb.getAtLocation());
        assertTrue(webb.isUndercover());
        scn.MoveCardsToLocation(site, webb);
        if (webb.isUndercover()) {
            scn.gameState().breakCover(webb);
        }
        assertEquals(site, webb.getAtLocation());
        assertFalse(webb.isUndercover());
        float influenceChange = 0;
        for (var modifier : scn.game().getModifiersQuerying().getModifiersAffectingCard(
                scn.gameState(), com.gempukku.swccgo.logic.modifiers.ModifierType.TOTAL_INFLUENCE_AT_LOCATION, site)) {
            if (modifier instanceof com.gempukku.swccgo.logic.modifiers.TotalInfluenceAtLocationModifier influenceModifier) {
                influenceChange += influenceModifier.getAmount(scn.DS, scn.gameState(), scn.game().getModifiersQuerying(), site);
            }
        }
        assertEquals(-1, influenceChange, scn.epsilon);
    }

    private VirtualTableScenario GetFullScenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("webb", "2220_92"); put("leia", "1_17"); put("r2", "2_14"); put("corvette", "1_140"); put("system", "6_87");
        }}, new HashMap<>() {{
            put("bay", "1_285"); put("deathstar", "2_143"); put("sim", "1230_18"); put("garindan", "1_177"); put("nevar", "1_261");
        }}, 10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JeroenWebbVMustDeployUndercoverForZeroForceAtOpponentsMobileSite() {
        var scn = GetFullScenario(); var webb = scn.GetLSCard("webb"); var bay = scn.GetDSCard("bay");
        scn.StartGame(); scn.MoveLocationToTable(scn.GetDSCard("deathstar")); scn.MoveLocationToTable(bay);
        scn.MoveCardsToLSHand(webb); scn.EnsureLSForcePile(5); scn.SkipToLSTurn(Phase.DEPLOY);
        int before = scn.GetLSForcePileCount(); scn.LSDeployCard(webb); scn.LSChooseCard(bay); scn.PassAllResponses();
        assertEquals(bay, webb.getAtLocation()); assertTrue(webb.isUndercover());
        assertEquals(before, scn.GetLSForcePileCount());
        assertEquals(scn.DS, webb.getZoneOwner());
    }

    @Test
    public void JeroenWebbVDeploysNormallyForTwoAtOwnMobileSite() {
        DeployNormallyAt(false);
    }

    @Test
    public void JeroenWebbVDeploysNormallyForTwoAtOpponentsPlanetarySite() {
        DeployNormallyAt(true);
    }

    private void DeployNormallyAt(boolean opponentPlanetary) {
        var scn = GetFullScenario(); var webb = scn.GetLSCard("webb");
        var site = opponentPlanetary ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.StartGame(); scn.MoveCardsToLSHand(webb); scn.EnsureLSForcePile(5); scn.SkipToLSTurn(Phase.DEPLOY);
        int before = scn.GetLSForcePileCount(); scn.LSDeployCard(webb); scn.LSChooseCard(site); scn.PassAllResponses();
        assertEquals(site, webb.getAtLocation()); assertFalse(webb.isUndercover());
        assertEquals(before - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void JeroenWebbVReducesOpponentsInfluenceForOwnSpiesAtSitesOnly() {
        var scn = GetFullScenario(); var site = scn.GetDSStartingLocation(); var other = scn.GetLSStartingLocation();
        var webb = scn.GetLSCard("webb"); var leia = scn.GetLSCard("leia"); var sim = scn.GetDSCard("sim");
        scn.StartGame(); scn.MoveCardsToLocation(site, sim);
        assertEquals(3, Influence(scn, site), scn.epsilon);
        scn.MoveCardsToLocation(site, webb); assertEquals(2, Influence(scn, site), scn.epsilon);
        scn.MoveCardsToLocation(other, leia); assertEquals(1, Influence(scn, site), scn.epsilon);
        scn.MoveCardsToLSHand(leia); assertEquals(2, Influence(scn, site), scn.epsilon);
        scn.MoveLocationToTable(scn.GetLSCard("system")); scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("corvette"));
        scn.BoardAsPassenger(scn.GetLSCard("corvette"), scn.GetLSCard("r2"));
        assertEquals(2, Influence(scn, site), scn.epsilon);
    }

    @Test
    public void JeroenWebbVInfluenceReductionWorksWhileUndercoverAndCountsUndercoverSpies() {
        var scn = GetFullScenario(); var webb = scn.GetLSCard("webb"); var bay = scn.GetDSCard("bay");
        scn.StartGame(); scn.MoveLocationToTable(scn.GetDSCard("deathstar")); scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetDSCard("sim")); scn.MoveCardsToLSHand(webb);
        scn.EnsureLSForcePile(5); scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(3, Influence(scn, bay), scn.epsilon);
        scn.LSDeployCard(webb); scn.LSChooseCard(bay); scn.PassAllResponses(); assertTrue(webb.isUndercover());
        assertEquals(2, Influence(scn, bay), scn.epsilon);
    }

    @Test
    public void JeroenWebbVPreventsNevarYalnalFromTargetingSpiesAtHisSite() {
        var scn = GetFullScenario(); var site = scn.GetDSStartingLocation(); var nevar = scn.GetDSCard("nevar");
        scn.StartGame(); scn.MoveCardsToLocation(site, scn.GetLSCard("webb"), scn.GetLSCard("leia"), scn.GetDSCard("garindan"));
        scn.MoveCardsToDSHand(nevar); scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(nevar));
        assertFalse(Filters.canBeTargetedBy(nevar).accepts(scn.game(), scn.GetLSCard("leia")));
    }

    @Test
    public void JeroenWebbVDoesNotProtectSpiesAtOtherSitesFromNevarYalnal() {
        var scn = GetFullScenario(); var site = scn.GetDSStartingLocation(); var nevar = scn.GetDSCard("nevar");
        scn.StartGame(); scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("webb"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("garindan"));
        scn.MoveCardsToDSHand(nevar); scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(nevar));
        assertTrue(Filters.canBeTargetedBy(nevar).accepts(scn.game(), scn.GetLSCard("leia")));
    }

    @Test
    public void JeroenWebbVProtectsSpiesFromNevarYalnalWhileUndercover() {
        var scn = GetFullScenario(); var webb = scn.GetLSCard("webb"); var bay = scn.GetDSCard("bay");
        var nevar = scn.GetDSCard("nevar");
        scn.StartGame(); scn.MoveLocationToTable(scn.GetDSCard("deathstar")); scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetDSCard("garindan")); scn.MoveCardsToLSHand(webb);
        scn.EnsureLSForcePile(5); scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(webb); scn.LSChooseCard(bay); scn.PassAllResponses();
        assertTrue(webb.isUndercover());
        scn.MoveCardsToDSHand(nevar); scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(nevar));
        assertFalse(Filters.canBeTargetedBy(nevar).accepts(scn.game(), webb));
    }

    private float Influence(VirtualTableScenario scn, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getTotalInfluenceAtLocation(scn.gameState(), scn.DS, site);
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("version", "2220_92");
                    put("current", "1220_92");
                    put("dsite", "1_128");
                }},
                new HashMap<>() {{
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
    public void JeroenWebbVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetLSCard("version").getBlueprint();
        var current = scn.GetLSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(icon.name(), current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("If deploying to opponent's mobile site, deploys -2 as an Undercover spy. Nevar Yalnal may not target spies here. Opponent's total influence here is -1 for each of your spies at sites.",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1220_92", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void JeroenWebbVersionIsTheSameUniqueCardAsTheCurrentPrinting() {
        for (boolean currentOnTable : java.util.List.of(true, false)) {
            for (boolean otherOut : java.util.List.of(false, true)) {
                var scn = GetVersionScenario();
                var onTable = scn.GetLSCard(currentOnTable ? "current" : "version");
                var inHand = scn.GetLSCard(currentOnTable ? "version" : "current");
                scn.StartGame();
                var site = scn.GetLSCard("dsite");
                scn.MoveLocationToTable(site);
                if (otherOut)
                    scn.MoveCardsToLocation(site, onTable);
                scn.MoveCardsToLSHand(inHand);
                scn.SkipToLSTurn(Phase.DEPLOY);
                scn.EnsureLSForcePile(8);
                assertEquals(!otherOut, scn.LSCardPlayAvailable(inHand));
            }
        }
    }
}
