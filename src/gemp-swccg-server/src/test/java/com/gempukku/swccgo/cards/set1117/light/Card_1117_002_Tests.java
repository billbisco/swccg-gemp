package com.gempukku.swccgo.cards.set1117.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;

public class Card_1117_002_Tests {
    private static final String DEPLOY = "Deploy Jedi Archives or a battleground planet location";

    private VirtualTableScenario scenario(String pairId) {
        return new VirtualTableScenario(new HashMap<>() {{
            put("plans", "1117_2"); put("nightfall", "1210_132"); put("ordinary", "1_60");
            put("archives", "1117_4"); put("system", "12_78"); put("forest", "8_74"); put("onTableForest", "8_74");
            put("council", "12_76"); put("sector", "5_85"); put("otherSite", "8_72");
            put("copy1", pairId); put("copy2", pairId); put("clone1", "1116_8"); put("clone2", "1116_8");
            put("interrupt1", "1_70"); put("interrupt2", "1_70");
        }}, new HashMap<>() {{
            put("monnok", "2_135"); put("alter", "1_234"); put("vader", "1_168");
        }}, 35, 35, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario scenario() { return scenario("1_28"); }

    @Test
    public void AJedisPlansStatsAndIconsAreCorrect() {
        var scn = scenario(); var bp = scn.GetLSCard("plans").getBlueprint();
        assertEquals("A Jedi's Plans", bp.getTitle()); assertTrue(bp.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness()); assertEquals(3, bp.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_17, bp.getExpansionSet());
        assertEquals("The guidance of experienced Jedi allowed Luke to confront Vader.", bp.getLore());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>(List.of(CardType.EFFECT)));
        scn.BlueprintIconCheck(bp, new ArrayList<>(List.of(Icon.EFFECT, Icon.SPECIAL_EDITION)));
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    private void attach(VirtualTableScenario scn) {
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard("plans"));
    }

    private void deployPlans(VirtualTableScenario scn) {
        var plans = scn.GetLSCard("plans"); var site = scn.GetLSStartingLocation();
        var system = scn.GetLSCard("system"); scn.MoveLocationToTable(system);
        scn.MoveCardsToHand(plans); scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(plans)); scn.LSDeployCard(plans);
        assertTrue(scn.LSHasCardChoiceAvailable(site)); assertFalse(scn.LSHasCardChoiceAvailable(system));
        scn.LSChooseCard(site); scn.PassAllResponses(); assertEquals(site, plans.getAttachedTo());
    }

    @Test
    public void AJedisPlansDeploysOnASiteAndCancelsNightfallOnTable() {
        var scn = scenario(); scn.StartGame();
        var nightfall = scn.GetLSCard("nightfall"); scn.MoveCardsToLSSideOfTable(nightfall);
        deployPlans(scn);
        assertTrue(scn.GetLSLostPile().contains(nightfall));
    }

    @Test
    public void AJedisPlansCancelsNightfallBeingPlayed() {
        var scn = scenario(); scn.StartGame(); attach(scn); var nightfall = scn.GetLSCard("nightfall");
        scn.MoveCardsToHand(nightfall); scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(nightfall)); scn.LSDeployCard(nightfall); scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(nightfall));
        assertEquals(scn.GetLSStartingLocation(), scn.GetLSCard("plans").getAttachedTo());
    }

    private void startMonnok(VirtualTableScenario scn, int hand, boolean withOtherPairs, boolean active) {
        scn.StartGame();
        if (active) attach(scn);
        var monnok = scn.GetDSCard("monnok"); scn.MoveCardsToHand(monnok);
        scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.DSActivateForceCheat(4);
        for (var card : List.copyOf(scn.GetLSHand())) scn.MoveCardsToTopOfLSReserveDeck((PhysicalCardImpl) card);
        scn.MoveCardsToHand(scn.GetLSCard("copy1"), scn.GetLSCard("copy2"));
        if (withOtherPairs) {
            scn.MoveCardsToHand(scn.GetLSCard("clone1"), scn.GetLSCard("clone2"),
                    scn.GetLSCard("interrupt1"), scn.GetLSCard("interrupt2"));
        }
        for (int i = 1; scn.GetLSHandCount() < hand; i++) scn.MoveCardsToHand(scn.GetLSFiller(i));
        assertEquals(hand, scn.GetLSHandCount());
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSPlayLostInterruptAvailable(monnok)); scn.DSPlayLostInterrupt(monnok);
        scn.PassAllResponses();
        scn.DSExpectDecision("Opponent's hand"); scn.DSPass();
        scn.PassAllResponses();
        while (!scn.GetDSLostPile().contains(monnok)) {
            scn.LSExpectDecision("Choose card to put on Lost Pile");
            scn.LSDecided(scn.LSGetCardChoices().getFirst());
            scn.PassAllResponses();
        }
        assertTrue(scn.GetDSLostPile().contains(monnok));
    }

    private void checkMonnok(String pair, int hand, boolean protectedPair) {
        var scn = scenario(pair);
        startMonnok(scn, hand, false, true);
        for (String key : List.of("copy1", "copy2")) {
            assertEquals(protectedPair, scn.GetLSHand().contains(scn.GetLSCard(key)));
            assertEquals(!protectedPair, scn.GetLSLostPile().contains(scn.GetLSCard(key)));
        }
    }

    @Test
    public void AJedisPlansProtectsNonuniqueCharacterAtSevenCards() { checkMonnok("1_28", 7, true); }

    @Test
    public void AJedisPlansAtEightProtectsNoncloneCharactersButNotClonesOrInterrupts() {
        var scn = scenario(); startMonnok(scn, 8, true, true);
        for (String key : List.of("copy1", "copy2")) assertTrue(scn.GetLSHand().contains(scn.GetLSCard(key)));
        for (String key : List.of("clone1", "clone2", "interrupt1", "interrupt2"))
            assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard(key)));
    }

    @Test
    public void AJedisPlansDoesNotProtectAtNineCards() { checkMonnok("1_28", 9, false); }

    @Test
    public void AJedisPlansProtectsNonuniqueVehiclesFromMonnok() { checkMonnok("3_69", 8, true); }

    @Test
    public void AJedisPlansProtectsNonuniqueStarshipsFromMonnok() { checkMonnok("1_140", 8, true); }

    @Test
    public void AJedisPlansProtectsNonuniqueWeaponsFromMonnok() { checkMonnok("1_153", 8, true); }

    @Test
    public void AJedisPlansProtectsNonuniqueDevicesFromMonnok() { checkMonnok("1_35", 8, true); }

    @Test
    public void AJedisPlansDoesNotProtectUniqueCharacter() { checkMonnok("1_19", 8, false); }

    @Test
    public void AJedisPlansMustBeOnTableToProtectFromMonnok() {
        var scn = scenario(); startMonnok(scn, 8, false, false);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("copy1")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("copy2")));
    }

    private boolean canDownload(VirtualTableScenario scn) {
        return scn.LSCardActionAvailable(scn.GetLSCard("plans"), DEPLOY);
    }

    private VirtualTableScenario downloadSetup(int force) {
        var scn = scenario(); scn.StartGame(); attach(scn);
        scn.MoveLocationToTable(scn.GetLSCard("onTableForest"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(canDownload(scn));
        scn.DrainLSForcePileTo(0);
        scn.EnsureLSForcePile(force);
        scn.MoveCardsToHand(scn.GetLSCard("archives"), scn.GetLSCard("system"), scn.GetLSCard("forest"),
                scn.GetLSCard("council"), scn.GetLSCard("sector"), scn.GetLSCard("otherSite"));
        scn.EnsureLSForcePile(force);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("archives"), scn.GetLSCard("system"), scn.GetLSCard("forest"),
                scn.GetLSCard("council"), scn.GetLSCard("sector"), scn.GetLSCard("otherSite"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    private void checkChoice(VirtualTableScenario scn, String card, boolean expected) {
        int index = scn.LSGetADParamAsList("blueprintId").indexOf(scn.GetLSCard(card).getBlueprintId(true));
        assertTrue(index >= 0);
        assertEquals(Boolean.toString(expected), scn.LSGetADParam("selectable")[index]);
    }

    private void download(VirtualTableScenario scn, String target, boolean audit) {
        var card = scn.GetLSCard(target); int force = scn.GetLSForcePileCount();
        assertTrue(canDownload(scn)); scn.LSUseCardAction(scn.GetLSCard("plans"), DEPLOY); scn.PassAllResponses();
        if (audit) {
            checkChoice(scn, "archives", true); checkChoice(scn, "system", true); checkChoice(scn, "otherSite", true);
            checkChoice(scn, "forest", false); checkChoice(scn, "council", false); checkChoice(scn, "sector", false);
        }
        scn.LSChooseCard(card);
        scn.PassAllResponses(); assertEquals(Zone.LOCATIONS, card.getZone());
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void AJedisPlansDownloadsNonBattlegroundJediArchivesForTwoForceAndReshuffles() {
        var scn = downloadSetup(2); var marker = scn.GetLSCard("sector");
        scn.gameState().markCardsRevealedFromPile(List.of(marker)); assertTrue(scn.gameState().isCardRevealedFromPile(marker));
        download(scn, "archives", true);
        assertFalse(scn.gameState().isCardRevealedFromPile(marker));
    }

    @Test
    public void AJedisPlansCanDownloadBattlegroundPlanetSystem() { download(downloadSetup(2), "system", true); }

    @Test
    public void AJedisPlansCannotDownloadWithOneForce() { assertFalse(canDownload(downloadSetup(1))); }

    @Test
    public void AJedisPlansDeploysALocationOncePerTurn() {
        var scn = downloadSetup(4);
        download(scn, "archives", false);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertTrue(scn.GetLSForcePileCount() >= 2);
        assertFalse(canDownload(scn));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(canDownload(scn));
        scn.SkipToLSTurn(Phase.DEPLOY);
        download(scn, "system", false);
    }

    @Test
    public void AJedisPlansIsImmuneToAlter() {
        var scn = scenario(); scn.StartGame(); attach(scn);
        var ordinary = scn.GetLSCard("ordinary");
        var alter = scn.GetDSCard("alter");
        scn.AttachCardsTo(scn.GetLSStartingLocation(), ordinary);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToHand(alter); scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter, "cancel Effect");
        assertTrue(scn.DSHasCardChoiceAvailable(ordinary));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("plans")));
    }
}
