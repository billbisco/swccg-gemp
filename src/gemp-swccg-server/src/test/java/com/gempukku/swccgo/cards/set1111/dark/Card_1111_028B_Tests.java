package com.gempukku.swccgo.cards.set1111.dark;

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
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.DeploysFreeModifier;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1111_028B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("kal", "1_15");
                    put("biggs", "1_3");
                    put("vapor", "6_2");
                }},
                new HashMap<>() {{
                    put("access", "1111_28");
                    put("wookiee", "3_127");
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
    public void RestrictedAccessStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("access").getBlueprint();
        assertEquals("Restricted Access", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void RestrictedAccessIdJustAsSoonKissAWookieeMayNotBePlayed() {
        var scn = GetScenario();
        var access = scn.GetDSCard("access");
        var wookiee = scn.GetDSCard("wookiee");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(access);
        scn.MoveCardsToLSHand(luke);
        scn.MoveCardsToDSHand(wookiee);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(luke));
        scn.LSDeployCard(luke);
        scn.LSChooseCard(site);
        scn.PassAllResponses();

        assertFalse(scn.DSPlayLostInterruptAvailable(wookiee));
        assertAtLocation(site, luke);
    }

    @Test
    public void RestrictedAccessRequiresNothingForAPrintedZeroCostCharacter() {
        var scn = GetScenario();
        var access = scn.GetDSCard("access");
        var kal = scn.GetLSCard("kal");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(access);
        scn.MoveCardsToLSHand(kal);
        scn.SkipToLSTurn(Phase.DEPLOY);
                assertTrue(scn.LSDeployAvailable(kal));
        int forceBefore = scn.GetLSForcePileCount();
        scn.LSDeployCard(kal);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, kal);
        // Half of printed cost 0
        assertEquals(forceBefore, scn.GetLSForcePileCount());
    }

    /**
     * Puts Restricted Access on table (or not) and Biggs Darklighter (printed deploy cost 2, ability 2) in Light's hand.
     */
    private void setUpLightDeployOfBiggs(VirtualTableScenario scn, boolean accessOnTable) {
        var access = scn.GetDSCard("access");
        var biggs = scn.GetLSCard("biggs");

        scn.StartGame();
        if (accessOnTable) {
            scn.MoveCardsToDSSideOfTable(access);
        }
        scn.MoveCardsToLSHand(biggs);
        assertEquals(2, biggs.getBlueprint().getDeployCost(), scn.epsilon);
    }

    /**
     * Light deploys Biggs to the Light starting site, asserting that the given amount of Force is used in total.
     */
    private void lightDeploysBiggsUsing(VirtualTableScenario scn, int forceUsed) {
        var biggs = scn.GetLSCard("biggs");
        var site = scn.GetLSStartingLocation();

        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertTrue(scn.LSDeployAvailable(biggs));
        int forceBefore = scn.GetLSForcePileCount();
        scn.LSDeployCard(biggs);
        assertTrue(scn.LSDecisionAvailable("Choose where to deploy"));
        scn.LSChooseCard(site);
        if (forceUsed > 0) {
            assertTrue(scn.DSDecisionAvailable("Use " + forceUsed + " Force - Optional responses"));
        }
        scn.PassAllResponses();
        assertAtLocation(site, biggs);
        assertEquals(forceBefore - forceUsed, scn.GetLSForcePileCount());
    }

    @Test
    public void RestrictedAccessRequiresHalfPrintedCostWhenCharacterDeployCostIsReducedToZero() {
        var scn = GetScenario();
        var access = scn.GetDSCard("access");
        var biggs = scn.GetLSCard("biggs");

        setUpLightDeployOfBiggs(scn, true);
        scn.ApplyAdHocModifier(new DeployCostModifier(access, Filters.sameCardId(biggs), -2));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(0, scn.GetDeployCost(biggs));

        // Half of printed cost 2
        lightDeploysBiggsUsing(scn, 1);
    }

    @Test
    public void WithoutRestrictedAccessCharacterDeployCostReducedToZeroCostsNothing() {
        var scn = GetScenario();
        var biggs = scn.GetLSCard("biggs");
        var site = scn.GetLSStartingLocation();

        setUpLightDeployOfBiggs(scn, false);
        // The modifier's source must be in play, so the site stands in for Restricted Access here
        scn.ApplyAdHocModifier(new DeployCostModifier(site, Filters.sameCardId(biggs), -2));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(0, scn.GetDeployCost(biggs));

        lightDeploysBiggsUsing(scn, 0);
    }

    @Test
    public void RestrictedAccessDoesNotAddForceWhenCharacterDeploysForItsNormalCost() {
        var scn = GetScenario();
        var biggs = scn.GetLSCard("biggs");

        setUpLightDeployOfBiggs(scn, true);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(2, scn.GetDeployCost(biggs));

        // Printed cost 2, not reduced and not free: just the normal 2 Force
        lightDeploysBiggsUsing(scn, 2);
    }

    @Test
    public void RestrictedAccessChargesOnlyHalfPrintedCostWhenCharacterDeploysForFree() {
        var scn = GetScenario();
        var access = scn.GetDSCard("access");
        var biggs = scn.GetLSCard("biggs");

        setUpLightDeployOfBiggs(scn, true);
        scn.ApplyAdHocModifier(new DeploysFreeModifier(access, Filters.sameCardId(biggs)));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(0, scn.GetDeployCost(biggs));

        // Deploying for free: half of printed cost 2 (rounded up) = 1, and the "for 0 Force" clause does not stack
        lightDeploysBiggsUsing(scn, 1);
    }

    @Test
    public void RestrictedAccessRequiresHalfPrintedCostWhenCharacterDeploysFreeByItsOwnGameText() {
        var scn = GetScenario();
        var vapor = scn.GetLSCard("vapor");
        // Tatooine: Marketplace
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("access"));
        scn.MoveCardsToLSHand(vapor);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(vapor);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, vapor);
        // printed deploy cost 2
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void RestrictedAccessDeploysOnTable() {
        var scn = GetScenario();
        var access = scn.GetDSCard("access");
        scn.StartGame();
        scn.MoveCardsToDSHand(access);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(access);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, access);
    }
    @Test
    public void RestrictedAccessIsImmuneToAlter() {
        var scn = GetScenario();
        var access = scn.GetDSCard("access");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(access);
        assertInZone(Zone.SIDE_OF_TABLE, access);
        assertTrue(access.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }
}
