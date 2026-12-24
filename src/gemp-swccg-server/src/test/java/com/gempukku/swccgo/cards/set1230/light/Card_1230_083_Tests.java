package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_083_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wicket", "1230_83");
                    put("endor", "8_68");
                    put("forest", "8_72");
                    put("luke", "1_19");
                    put("momaw", "1_20");
                    put("bow", "8_87");
                    put("kazak", "8_17");
                    put("sentry", "8_11");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("boba", "5_91");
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

    /** Whether the player may choose the card in the current decision; a searched pile also displays cards that may not be chosen. */
    private boolean selectable(VirtualTableScenario scn, String playerId, PhysicalCardImpl card) {
        String[] displayed = scn.GetADParam(playerId, "blueprintId");
        String[] selectable = scn.GetADParam(playerId, "selectable");
        if (displayed == null || selectable == null) {
            return scn.HasCardChoiceAvailable(playerId, card);
        }
        for (int i = 0; i < displayed.length; i++) {
            if (displayed[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void StatsIconsAndKeywordsAreCorrect() {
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
            add(Icon.ENDOR);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wicket");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, card);
        assertTrue(card.getZone() == Zone.AT_LOCATION || card.getZone() == Zone.ATTACHED);
    }

    private VirtualTableScenario withWicketOnEndor(String captive, boolean onEndor, int force, Phase phase) {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("wicket"));
        if (captive != null) {
            scn.MoveCardsToLocation(onEndor ? forest : scn.GetLSStartingLocation(), scn.GetDSCard("boba"), scn.GetLSCard(captive));
            scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard(captive));
        }
        scn.SkipToLSTurn(phase == Phase.DEPLOY ? Phase.CONTROL : Phase.ACTIVATE);
        scn.EnsureLSForcePile(force);
        if (phase == Phase.DEPLOY) {
            scn.DrainLSForcePileTo(force);
        }
        scn.SkipToPhase(phase);
        return scn;
    }

    @Test
    public void WicketDeploysOnlyOnEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLSHand(scn.GetLSCard("wicket"));
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("wicket"));
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("forest")));
        assertFalse(selectable(scn, scn.LS, scn.GetLSStartingLocation()));
    }

    @Test
    public void WicketReleasesARebelCaptiveOnEndorForThreeForceOncePerGame() {
        var scn = withWicketOnEndor("luke", true, 3, Phase.CONTROL);
        var luke = scn.GetLSCard("luke");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("wicket"), "Release a Rebel captive");
        scn.LSChooseCard(luke);
        while (!scn.LSReleaseDecisionAvailable()) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertFalse(luke.isCaptive());
        assertAtLocation(scn.GetLSCard("forest"), luke);
        assertEquals(force - 3, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("wicket"), "Release a Rebel captive"));
    }

    @Test
    public void WicketCannotReleaseACaptiveElsewhereOrAnAlien() {
        var scn = withWicketOnEndor("luke", false, 3, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("wicket"), "Release a Rebel captive"));
        scn = withWicketOnEndor("momaw", true, 3, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("wicket"), "Release a Rebel captive"));
    }

    @Test
    public void WicketDeploysAnEwokWeaponOrUniqueEwokForOneForceOncePerDeployPhase() {
        var scn = withWicketOnEndor(null, true, 4, Phase.DEPLOY);
        var wicket = scn.GetLSCard("wicket");
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("bow"), scn.GetLSCard("kazak"), scn.GetLSCard("sentry"), scn.GetLSCard("blaster"));
        scn.LSUseCardAction(wicket, "Deploy Ewok weapon or unique Ewok");
        scn.PassForceUseResponses();
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("bow")));
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("kazak")));
        //a non-unique Ewok and a weapon that is no Ewok weapon
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("sentry")));
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("blaster")));
        scn.LSChooseCard(scn.GetLSCard("bow"));
        scn.LSChooseCard(wicket);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(wicket, scn.GetLSCard("bow")));
        assertEquals(2, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(wicket, "Deploy Ewok weapon or unique Ewok"));
    }
}
