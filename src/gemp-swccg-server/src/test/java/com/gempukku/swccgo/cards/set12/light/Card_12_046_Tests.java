package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Secure Route */
public class Card_12_046_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_46"); // Secure Route
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("atst", "8_171"); // Tempest Scout
                    put("trample", "3_138"); // Trample
                    put("east", "5_169"); // Cloud City: East Platform (Docking Bay)
                    put("otherBay", "8_166"); // Endor: Landing Platform (Docking Bay)
                    put("edge", "8_160"); // Endor: Bunker
                }},
                20, 20,
                StartingSetup.LSStartingLocation("5_83"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SecureRouteStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Secure Route", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    /** Docking Bay 94, Mos Eisley and Marketplace are next to each other in this order. */
    private VirtualTableScenario GetStartedScenario() {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("eisley"), bay));
        assertFalse(scn.IsAdjacentTo(scn.GetDSStartingLocation(), bay));
        return scn;
    }

    /** The Force drain you make with your second character at the site, while your first character (and the Effect, if wanted) is at the docking bay. */
    private int GetForceDrainAt(VirtualTableScenario scn, PhysicalCardImpl dockingBay, PhysicalCardImpl site, boolean withEffect) {
        scn.MoveCardsToLocation(dockingBay, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"));
        if (withEffect)
            scn.AttachCardsTo(dockingBay, scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    private int GetForceDrainAtMosEisley(boolean withEffect) {
        var scn = GetStartedScenario();
        return GetForceDrainAt(scn, scn.GetLSCard("bay"), scn.GetLSCard("eisley"), withEffect);
    }

    @Test
    public void SecureRouteDeploysForFreeOnDockingBayYouControl() {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("bay")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("eisley")));
        scn.LSChooseCard(scn.GetLSCard("bay"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bay"), scn.GetLSCard("card")));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void SecureRouteMayNotDeployOnDockingBayYouOccupyWithoutControl() {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    private boolean MayForceDrainAtDockingBay(boolean withEffect) {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"));
        if (withEffect)
            scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.LSForceDrainAvailable(scn.GetLSCard("bay"));
    }

    @Test
    public void SecureRouteStopsForceDrainAtSameDockingBay() {
        assertTrue(MayForceDrainAtDockingBay(false));
        assertFalse(MayForceDrainAtDockingBay(true));
    }

    @Test
    public void SecureRouteAddsTwoToYourForceDrainAtAdjacentBattlegroundSite() {
        assertEquals(1, GetForceDrainAtMosEisley(false));
        assertEquals(1 + 2, GetForceDrainAtMosEisley(true));
    }

    /** The Force drain you make at a site that is not a battleground, next to the docking bay you control. */
    private int GetForceDrainAtNonBattlegroundSite(boolean withEffect) {
        var scn = GetStartedScenario();
        var dockingBay = scn.GetDSCard("otherBay");
        var site = scn.GetDSCard("edge");
        scn.MoveLocationToTable(dockingBay);
        scn.MoveLocationToTable(site);
        assertTrue(scn.IsAdjacentTo(site, dockingBay));
        return GetForceDrainAt(scn, dockingBay, site, withEffect);
    }

    @Test
    public void SecureRouteDoesNotAddToYourForceDrainAtAdjacentNonBattlegroundSite() {
        assertEquals(1, GetForceDrainAtNonBattlegroundSite(false));
        assertEquals(1, GetForceDrainAtNonBattlegroundSite(true));
    }

    @Test
    public void SecureRouteDoesNotAddToYourForceDrainAtSiteThatIsNotAdjacent() {
        var scn = GetStartedScenario();
        assertEquals(1, GetForceDrainAt(scn, scn.GetLSCard("bay"), scn.GetDSStartingLocation(), true));
    }

    @Test
    public void SecureRouteDoesNotAddToYourForceDrainAtAdjacentDockingBay() {
        var scn = GetStartedScenario();
        var platform = scn.GetLSStartingLocation();
        var east = scn.GetDSCard("east");
        scn.MoveLocationToTable(east);
        assertTrue(scn.IsAdjacentTo(platform, east));
        assertEquals(1, GetForceDrainAt(scn, platform, east, true));
    }

    @Test
    public void SecureRouteDoesNotAddToOpponentsForceDrainAtAdjacentSite() {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("eisley"));
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    /** Your opponent has a piloted AT-ST with the given Light Side character at the site and holds Trample. */
    private boolean TrampleMayBePlayed(String site, boolean withEffect) {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("luke"), scn.GetDSCard("atst"));
        if (withEffect)
            scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trample"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSCardPlayAvailable(scn.GetDSCard("trample"));
    }

    @Test
    public void SecureRouteStopsTrampleFromTargetingCharacterAtSameSite() {
        assertTrue(TrampleMayBePlayed("bay", false));
        assertFalse(TrampleMayBePlayed("bay", true));
    }

    @Test
    public void SecureRouteDoesNotStopTrampleAtAdjacentSite() {
        assertTrue(TrampleMayBePlayed("eisley", true));
    }

    @Test
    public void SecureRouteIsPlacedInUsedPileWhenOpponentControlsDockingBay() {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void SecureRouteStaysWhenNobodyOrBothPlayersOccupyDockingBay() {
        var scn = GetStartedScenario();
        scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bay"), scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bay"), scn.GetLSCard("card")));
    }
}
