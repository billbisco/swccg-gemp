package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hut", "8_71");
                    put("leia", "1_17");
                    put("leia2", "1_19");
                    put("graak", "8_16");
                    put("spearman", "8_12");
                    put("catapult", "8_87");
                    put("wicket", "1109_25");
                }},
                new HashMap<>() {{
                    put("boba", "5_91");
                    put("boba2", "1_194");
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
    public void WicketStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wicket").getBlueprint();
        assertEquals("Wicket", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.ENDOR);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void WicketDeploysOnlyOnEndor() {
        var scn = GetScenario();
        var wicket = scn.GetLSCard("wicket");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveCardsToLSHand(wicket);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCard(wicket);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("hut")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
    }

    private VirtualTableScenario withTwoCaptives(int force) {
        var scn = GetScenario();
        var hut = scn.GetLSCard("hut");
        scn.StartGame();
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(hut, scn.GetLSCard("wicket"), scn.GetDSCard("boba"), scn.GetLSCard("leia"));
        scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba2"), scn.GetLSCard("leia2"));
        scn.CaptureCardWith(scn.GetDSCard("boba2"), scn.GetLSCard("leia2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void WicketReleasesARebelCaptiveOnEndorForThreeForceOncePerGame() {
        var scn = withTwoCaptives(6);
        var wicket = scn.GetLSCard("wicket");
        var leia = scn.GetLSCard("leia");
        scn.LSUseCardAction(wicket, "Release a Rebel captive");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("leia2")));
        scn.LSChooseCard(leia);
        scn.PassAllResponsesUntil("Choose release option");
        assertEquals(3, scn.GetLSForcePileCount());
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertFalse(leia.isCaptive());
        assertAtLocation(scn.GetLSCard("hut"), leia);
        scn.CaptureCardWith(scn.GetDSCard("boba"), leia);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(wicket, "Release a Rebel captive"));
    }

    @Test
    public void WicketCannotReleaseWithTwoForce() {
        var scn = withTwoCaptives(2);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("wicket"), "Release a Rebel captive"));
    }

    @Test
    public void WicketDeploysAnEwokWeaponOrUniqueEwokFromReserveDeckForOneForceOncePerDeployPhase() {
        var scn = GetScenario();
        var wicket = scn.GetLSCard("wicket");
        var hut = scn.GetLSCard("hut");
        var graak = scn.GetLSCard("graak");
        scn.StartGame();
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(hut, wicket);
        scn.MoveCardsToBottomOfLSReserveDeck(graak, scn.GetLSCard("spearman"), scn.GetLSCard("catapult"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(wicket));
        scn.EnsureLSForcePile(5);
        scn.DrainLSForcePileTo(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(wicket, "Deploy Ewok weapon or unique Ewok");
        scn.PassAllResponsesUntil("Choose card");
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, graak));
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("catapult")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("spearman")));
        scn.LSChooseCard(graak);
        scn.PassAllResponsesUntil("");
        assertAtLocation(hut, graak);
        // 1 Force for the action, 1 for Graak (deploy 2, -1 at Chief Chirpa's Hut)
        assertEquals(5 - 1 - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(wicket));
    }
}
