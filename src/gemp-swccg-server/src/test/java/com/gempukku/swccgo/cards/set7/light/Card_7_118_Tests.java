package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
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

/** Death Star: Detention Block Corridor (Special Edition) */
public class Card_7_118_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("rescue", "2_52"); // I'm Here To Rescue You
                    put("spy", "1_20"); // Momaw Nadon
                    put("strangle", "6_76"); // Strangle
                }},
                new HashMap<>() {{
                    put("ito", "2_93"); // IT-O (Eyetee-Oh)
                    put("hypo", "2_112"); // Hypo
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.LSStartingLocation("7_118"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarDetentionBlockCorridorSpecialEditionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("starting-location").getBlueprint();

        assertEquals("Death Star: Detention Block Corridor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PRISON);
        }});
    }

    @Test
    public void DeathStarDetentionBlockCorridorSpecialEditionHasTheseForceIcons() {
        var scn = GetScenario();
        var location = scn.GetLSCard("starting-location");
        scn.StartGame();
        assertEquals(0, scn.GetLSIconsOnLocation(location));
        assertEquals(1, scn.GetDSIconsOnLocation(location));
    }

    /** Is the card offered in the pending Dark Side choice from a card pile, and may it be chosen? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void DetentionBlockCorridorLightSideForceDrainPlusOneHere() {
        var scn = GetScenario();
        var corridor = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(corridor, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(corridor);
        scn.PassForceDrainStartResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }

    /** Your spy releases this captive at the Detention Block Corridor with I'm Here To Rescue You. */
    private int GetForceRetrievedByReleasing(String captive) {
        var scn = GetScenario();
        var corridor = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(corridor, scn.GetLSCard("spy"), scn.GetDSFiller(1));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSCard(captive));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(8));
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(6);
        scn.LSPlayCard(scn.GetLSCard("rescue"), "Attempt to release captive");
        scn.LSChooseCard(scn.GetLSCard("spy"));
        scn.LSChooseCard(scn.GetLSCard(captive));
        scn.PassAllResponses();
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertAtLocation(corridor, scn.GetLSCard(captive));
        return 8 - scn.GetLSLostPileCount();
    }

    @Test
    public void DetentionBlockCorridorReleasingACaptiveHereRetrievesOneForceOrFourIfLeia() {
        assertEquals(1, GetForceRetrievedByReleasing("luke"));
        assertEquals(4, GetForceRetrievedByReleasing("leia"));
    }

    /** Dark Side forfeits the escort in a battle, which sets Leia free: Light Side did not release her. */
    @Test
    public void DetentionBlockCorridorRetrievesNothingWhenDarkSideForfeitsTheEscort() {
        var scn = GetScenario();
        var corridor = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(corridor, scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSCard("leia"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(8));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(corridor);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(scn.GetDSFiller(1));
        scn.PassAllResponses();
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertAtLocation(corridor, scn.GetLSCard("leia"));
        assertEquals(8, scn.GetLSLostPileCount());
    }

    @Test
    public void DetentionBlockCorridorReleasingACaptiveElsewhereRetrievesNothing() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSCard("leia"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(8));
        scn.MoveCardsToLSHand(scn.GetLSCard("strangle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(6);
        scn.LSPlayCard(scn.GetLSCard("strangle"), "Target an escort alone");
        scn.LSChooseCard(scn.GetDSFiller(1));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetLSCard("leia"));
        assertEquals(8 + 1, scn.GetLSLostPileCount()); // only Strangle was added
    }

    @Test
    public void DetentionBlockCorridorDeploysITOAndHypoFromReserveDeckDuringYourDeployPhase() {
        var scn = GetScenario();
        var corridor = scn.GetLSStartingLocation();
        var ito = scn.GetDSCard("ito");
        var hypo = scn.GetDSCard("hypo");
        scn.StartGame();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        assertFalse(scn.DSCardActionAvailable(corridor));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(ito, hypo, scn.GetDSCard("vader"));
        scn.DSUseCardAction(corridor);
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, ito));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("vader")));
        scn.DSChooseCard(ito);
        scn.PassAllResponses();
        assertAtLocation(corridor, ito);
        scn.LSPass();
        scn.DSUseCardAction(corridor); // not limited to once
        scn.PassAllResponses();
        scn.DSChooseCard(hypo);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ito, hypo));
    }
}
