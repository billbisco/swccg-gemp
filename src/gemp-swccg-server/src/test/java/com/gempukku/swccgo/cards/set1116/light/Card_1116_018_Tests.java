package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;
import java.util.ArrayList;
import java.util.HashMap;
import static org.junit.Assert.*;

public class Card_1116_018_Tests {
    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("wookiee", "1116_18"); put("other", "7_50"); put("rebel", "1_28"); put("leia", "1_17");
            put("bowcaster", "2_77"); put("binoculars", "1_35");
            put("forest", "1116_16"); put("cantina", "1_128"); put("db94", "1_129");
        }}, new HashMap<>() {{ put("vader", "1_168"); put("snoova", "10_48"); put("emperor", "9_109"); put("lightning", "9_136"); }}, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WookieeStatsIconsAndKeywordsAreCorrect() {
        var scn = scenario(); var bp = scn.GetLSCard("wookiee").getBlueprint();
        assertEquals("Wookiee", bp.getTitle()); assertTrue(bp.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(2, bp.getDestiny(), scn.epsilon); assertEquals(4, bp.getDeployCost(), scn.epsilon);
        assertEquals(4, bp.getPower(), scn.epsilon); assertEquals(2, bp.getAbility(), scn.epsilon);
        assertEquals(4, bp.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet());
        assertEquals("Wookiees are known to be fierce warriors. Combine high technology with a primitive lifestyle. Escaped Imperial slavery after the Battle of Endor.", bp.getLore());
        assertEquals(Species.WOOKIEE, bp.getSpecies());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{ add(CardType.ALIEN); }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.ALIEN); add(Icon.SPECIAL_EDITION); add(Icon.WARRIOR); add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }


    @Test
    public void WookieeMovesAsReactToBattleAndPaysNormalMoveCost() {
        var scn = scenario(); scn.StartGame();
        var from = scn.GetLSCard("cantina"); var to = scn.GetLSCard("db94");
        var wookiee = scn.GetLSCard("wookiee");
        scn.MoveLocationToTable(from); scn.MoveLocationToTable(to);
        scn.MoveCardsToLocation(from, wookiee);
        scn.MoveCardsToLocation(to, scn.GetLSCard("rebel"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.BATTLE); scn.LSActivateForceCheat(3);
        int force = scn.GetLSForcePileCount(); scn.DSInitiateBattle(to);
        assertTrue(reactOffered(scn, wookiee));
        scn.LSUseCardAction(wookiee, "react"); scn.LSChooseCard(to); scn.PassAllResponses();
        assertEquals(to, wookiee.getAtLocation()); assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void WookieeMovesAsReactToForceDrainAndCancelsItByPresence() {
        var scn = scenario(); scn.StartGame();
        var from = scn.GetLSCard("cantina"); var to = scn.GetLSCard("db94");
        var wookiee = scn.GetLSCard("wookiee");
        scn.MoveLocationToTable(from); scn.MoveLocationToTable(to);
        scn.MoveCardsToLocation(from, wookiee); scn.MoveCardsToLocation(to, scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL); scn.LSActivateForceCheat(3);
        int force = scn.GetLSForcePileCount(); int life = scn.GetLSLifeForceRemaining();
        scn.DSForceDrainAt(to);
        assertTrue(reactOffered(scn, wookiee));
        scn.LSUseCardAction(wookiee, "react"); scn.LSChooseCard(to); scn.PassAllResponses();
        assertEquals(to, wookiee.getAtLocation()); assertEquals(force - 1, scn.GetLSForcePileCount());
        assertFalse(scn.IsActiveForceDrain()); assertEquals(life, scn.GetLSLifeForceRemaining());
    }

    private boolean reactOffered(VirtualTableScenario scn, PhysicalCardImpl wookiee) {
        return scn.GetADParam(scn.LS, "cardId") != null && scn.GetADParam(scn.LS, "actionText") != null
                && scn.LSCardActionAvailable(wookiee, "react");
    }

    @Test
    public void WookieeCanDrawBeforeActualNonForfeitLossFromForceLightning() {
        var scn = scenario(); scn.StartGame();
        var wookiee = scn.GetLSCard("wookiee"); var lightning = scn.GetDSCard("lightning");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wookiee, scn.GetDSCard("emperor"));
        scn.MoveCardsToHand(lightning); scn.SkipToDSTurn(Phase.CONTROL); scn.PrepareDSDestiny(3);
        int hand = scn.GetLSHandCount(); var top = scn.GetTopOfLSReserveDeck();
        scn.DSPlayCard(lightning, "Make target lost");
        if (scn.DSDecisionAvailable("Choose Emperor")) scn.DSChooseCard(scn.GetDSCard("emperor"));
        if (scn.DSDecisionAvailable("Choose character")) scn.DSChooseCard(wookiee);
        scn.PassDestinyDrawResponses();
        assertTrue(passToSaveAction(scn, wookiee));
        scn.LSUseCardAction(wookiee, "Save attached cards");
        assertTrue(scn.LSDecisionAvailable("Draw top card")); scn.LSChooseYes(); scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(wookiee));
        assertEquals(hand + 1, scn.GetLSHandCount()); assertTrue(scn.GetLSHand().contains(top));
        assertTrue(scn.GetDSLostPile().contains(lightning));
    }

    @Test
    public void WookieeAboutToBeForfeitedSavesAllAttachedCardsAndDrawsOne() { checkForfeit(2, true); }
    @Test
    public void WookieeAboutToBeForfeitedMaySaveOnlyOneAttachmentAndDeclineDraw() { checkForfeit(1, false); }
    @Test
    public void WookieeAboutToBeForfeitedMayDrawWithoutSavingAnyAttachment() { checkForfeit(0, true); }

    @Test
    public void WookieeMaySaveAttachmentWithEmptyReserveWithoutOfferingDraw() {
        var scn = scenario(); scn.StartGame();
        var wookiee = scn.GetLSCard("wookiee"); var weapon = scn.GetLSCard("bowcaster");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wookiee, scn.GetDSCard("vader"));
        scn.AttachCardsTo(wookiee, weapon);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.PrepareDSDestiny(3); scn.SkipToDamageSegment(true);
        for (var card : new ArrayList<>(scn.GetLSReserveDeck())) scn.MoveCardsToTopOfLSForcePile((PhysicalCardImpl) card);
        assertEquals(0, scn.GetLSReserveDeckCount());
        scn.LSChooseCard(wookiee); assertTrue(passToSaveAction(scn, wookiee));
        int hand = scn.GetLSHandCount();
        scn.LSUseCardAction(wookiee, "Save attached cards"); scn.LSChooseCard(weapon); scn.PassAllResponses();
        assertFalse(scn.LSDecisionAvailable("Draw top card"));
        assertEquals(hand, scn.GetLSHandCount());
        assertTrue(scn.GetLSUsedPile().contains(weapon)); assertTrue(scn.GetLSLostPile().contains(wookiee));
    }

    private boolean passToSaveAction(VirtualTableScenario scn, PhysicalCardImpl wookiee) {
        for (int i = 0; i < 32; i++) {
            if (scn.GetADParam(scn.LS, "cardId") != null && scn.GetADParam(scn.LS, "actionText") != null
                    && scn.LSCardActionAvailable(wookiee, "Save attached cards")) return true;
            if (scn.DSDecisionAvailable("optional")) scn.DSPass();
            else if (scn.LSDecisionAvailable("optional")) scn.LSPass();
            else return false;
        }
        return false;
    }

    @Test
    public void WookieeMayDrawBeforeForfeitWithoutAttachments() { checkForfeit(0, true, false); }

    @Test
    public void WookieeMayDeclineBothRescueAndDraw() { checkForfeit(0, false); }

    private void checkForfeit(int saved, boolean draw) { checkForfeit(saved, draw, true); }

    private void checkForfeit(int saved, boolean draw, boolean attached) {
        var scn = scenario(); scn.StartGame();
        var wookiee = scn.GetLSCard("wookiee"); var weapon = scn.GetLSCard("bowcaster");
        var device = scn.GetLSCard("binoculars");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wookiee, scn.GetDSCard("vader"));
        if (attached) scn.AttachCardsTo(wookiee, weapon, device);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.PrepareDSDestiny(3); scn.SkipToDamageSegment(true);
        assertTrue(scn.LSDecisionAvailable("card from battle to forfeit"));
        scn.LSChooseCard(wookiee);
        assertTrue(passToSaveAction(scn, wookiee));
        var top = scn.GetTopOfLSReserveDeck(); int hand = scn.GetLSHandCount();
        scn.LSUseCardAction(wookiee, "Save attached cards");
        if (attached) {
            assertTrue(scn.LSDecisionAvailable("Choose cards on Wookiee"));
            if (saved == 0) scn.LSChooseCards();
            else if (saved == 1) scn.LSChooseCard(weapon);
            else scn.LSChooseCards(weapon, device);
            scn.PassAllResponses();
            if (saved == 2 && scn.LSDecisionAvailable("Choose card to place")) {
                scn.LSChooseCard(weapon); scn.PassAllResponses();
            }
        }
        assertTrue(scn.LSDecisionAvailable("Draw top card"));
        if (draw) scn.LSChooseYes(); else scn.LSChooseNo();
        scn.PassAllResponses();
        if (scn.LSDecisionAvailable("Choose card to put on Lost Pile")) {
            scn.LSChooseCard(wookiee); scn.PassAllResponses();
        }
        if (scn.LSDecisionAvailable("Choose card to put on Lost Pile")) {
            scn.LSChooseCard(weapon); scn.PassAllResponses();
        }
        assertTrue(scn.GetLSLostPile().contains(wookiee));
        assertEquals(hand + (draw ? 1 : 0), scn.GetLSHandCount());
        assertEquals(draw, scn.GetLSHand().contains(top));
        if (attached) {
            assertEquals(saved > 0, scn.GetLSUsedPile().contains(weapon));
            assertEquals(saved > 1, scn.GetLSUsedPile().contains(device));
            assertEquals(saved == 0, scn.GetLSLostPile().contains(weapon));
            assertEquals(saved < 2, scn.GetLSLostPile().contains(device));
        }
    }

    private int forceUsedToDeploy(boolean onKashyyyk) {
        var scn = scenario(); scn.StartGame();
        var forest = scn.GetLSCard("forest"); var wookiee = scn.GetLSCard("wookiee");
        var site = onKashyyyk ? forest : scn.GetLSStartingLocation();
        scn.MoveLocationToTable(forest); scn.MoveCardsToHand(wookiee);
        scn.SkipToLSTurn(Phase.ACTIVATE); scn.EnsureLSForcePile(8); scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(wookiee); scn.LSChooseCard(site); scn.PassAllResponses();
        assertEquals(site, wookiee.getAtLocation());
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void WookieeDeploysMinusOneToKashyyykOnly() {
        assertEquals(3, forceUsedToDeploy(true));
        assertEquals(4, forceUsedToDeploy(false));
    }

    /** Battle against Vader in which the given character may fire the bowcaster; returns Light's total power beyond printed power. */
    private int powerDestinyAfterFiring(String shooter, boolean fire) {
        var scn = scenario(); scn.StartGame();
        var site = scn.GetLSStartingLocation(); var bowcaster = scn.GetLSCard("bowcaster");
        scn.MoveCardsToLocation(site, scn.GetLSCard("wookiee"), scn.GetLSCard("other"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(shooter), bowcaster);
        scn.SkipToLSTurn(Phase.BATTLE); scn.EnsureLSForcePile(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        if (fire) {
            scn.PrepareLSDestiny(0);
            scn.LSUseCardAction(bowcaster, "Fire");
            if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.LSChooseCard(scn.GetDSCard("vader"));
            for (int i = 0; i < 6; i++) scn.PassAllResponses();
        }
        scn.PrepareLSDestiny(3); scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.PassDestinyDrawResponses();
        scn.SkipBattleDestinyDraws(false);
        return scn.GetLSTotalPower() - scn.GetPower(scn.GetLSCard("wookiee")) - scn.GetPower(scn.GetLSCard("other"));
    }

    @Test
    public void WookieeFiringABowcasterAddsOneDestinyToTotalPower() {
        assertEquals(3, powerDestinyAfterFiring("wookiee", true));
    }

    @Test
    public void WookieeAddsNoDestinyWithoutFiringTheBowcaster() {
        assertEquals(0, powerDestinyAfterFiring("wookiee", false));
    }

    @Test
    public void WookieeAddsNoDestinyWhenAnotherWookieeFiresTheBowcaster() {
        assertEquals(0, powerDestinyAfterFiring("other", true));
    }
}
