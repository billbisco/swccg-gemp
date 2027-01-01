package com.gempukku.swccgo.cards.set6.light;

import java.util.HashSet;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("droid", "6_1");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("spy", "7_5");
                    put("threepio", "1_5");
                }},
                new HashMap<>() {{
                    put("dungeon", "6_164");
                    put("workshop", "6_163");
                    put("vader", "1_168");
                    put("aiiii", "5_130");
                    put("sonic", "5_155");
                    put("torture", "6_158");
                    put("tarkin", "1_179");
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
    public void EightDEightStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("droid").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MAINTENANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** The captive is imprisoned in the Dungeon; 8D8 is at the given site. */
    private void ImprisonedInDungeon(VirtualTableScenario scn, PhysicalCardImpl captive, PhysicalCardImpl droidSite) {
        var droid = scn.GetLSCard("droid");
        var dungeon = scn.GetDSCard("dungeon");
        scn.gameState().imprisonCharacter(scn.game(), captive, dungeon);
        scn.MoveCardsToLocation(droidSite, droid);
    }

    /** Light Side uses 8D8 and draws the destiny. */
    private void LSUses8D8(VirtualTableScenario scn, int destiny) {
        var droid = scn.GetLSCard("droid");
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(droid, "Release a random captive");
    }

    @Test
    public void EightDEightMayReleaseImprisonedCaptiveIfDestinyMoreThanThree() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var dungeon = scn.GetDSCard("dungeon");
        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        ImprisonedInDungeon(scn, leia, dungeon);
        scn.SkipToLSTurn(Phase.CONTROL);
        LSUses8D8(scn, 4);
        PassResponsesUntil(scn, () -> !leia.isCaptive() || !scn.GetCurrentDecision().getText().contains("esponses"));
        assertFalse(leia.isCaptive());
    }

    @Test
    public void EightDEightReleasesNobodyOnDestinyThree() {
        var scn = GetScenario();
        //test1: Leia stays imprisoned
        //test2: once per turn
        //test3: not on opponent's turn, but again on your next turn
        var leia = scn.GetLSCard("leia");
        var droid = scn.GetLSCard("droid");
        var dungeon = scn.GetDSCard("dungeon");
        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        ImprisonedInDungeon(scn, leia, dungeon);
        scn.SkipToLSTurn(Phase.CONTROL);
        LSUses8D8(scn, 3);
        scn.PassAllResponses();
        assertTrue(leia.isCaptive()); //test1
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(droid, "Release")); //test2
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(droid, "Release"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(droid, "Release")); //test3
    }

    @Test
    public void EightDEightCannotReleaseCaptiveWithoutAnImprisonedCaptivePresent() {
        var scn = GetScenario();
        //test1: a captive that is only escorted
        var leia = scn.GetLSCard("leia");
        var droid = scn.GetLSCard("droid");
        var dungeon = scn.GetDSCard("dungeon");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        scn.MoveCardsToLocation(dungeon, vader, leia, droid);
        scn.CaptureCardWith(vader, leia);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(droid, "Release")); //test1
    }

    @Test
    public void EightDEightCannotReleaseCaptiveImprisonedElsewhere() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var droid = scn.GetLSCard("droid");
        var dungeon = scn.GetDSCard("dungeon");
        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        ImprisonedInDungeon(scn, leia, scn.GetDSStartingLocation());
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(droid, "Release"));
    }

    /** Dark Side plays the Interrupt, which targets the captive. */
    private void DSTargetsCaptiveWith(VirtualTableScenario scn, PhysicalCardImpl interrupt, String text, PhysicalCardImpl captive) {
        var tarkin = scn.GetDSCard("tarkin");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), tarkin);
        scn.MoveCardsToDSHand(interrupt);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(interrupt, text);
        scn.DSChooseCard(captive);
    }

    private void LSCancelsWith8D8(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
        var droid = scn.GetLSCard("droid");
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(droid, "Cancel"));
        scn.LSUseCardAction(droid, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, interrupt);
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void EightDEightMayCancelAiiiiTargetingCharacterAtSameSite() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var dungeon = scn.GetDSCard("dungeon");
        var vader = scn.GetDSCard("vader");
        var aiiii = scn.GetDSCard("aiiii");
        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        scn.MoveCardsToLocation(dungeon, vader);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        ImprisonedInDungeon(scn, leia, dungeon);
        DSTargetsCaptiveWith(scn, aiiii, "", leia);
        LSCancelsWith8D8(scn, aiiii);
    }

    @Test
    public void EightDEightMayCancelSonicBombardmentTargetingCharacterAtSameSite() {
        var scn = GetScenario();
        var spy = scn.GetLSCard("spy");
        var dungeon = scn.GetDSCard("dungeon");
        var sonic = scn.GetDSCard("sonic");
        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        ImprisonedInDungeon(scn, spy, dungeon);
        DSTargetsCaptiveWith(scn, sonic, "lose", spy);
        LSCancelsWith8D8(scn, sonic);
    }

    @Test
    public void EightDEightCannotCancelSonicBombardmentTargetingCharacterAtAnotherSite() {
        var scn = GetScenario();
        var spy = scn.GetLSCard("spy");
        var droid = scn.GetLSCard("droid");
        var dungeon = scn.GetDSCard("dungeon");
        var sonic = scn.GetDSCard("sonic");
        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        ImprisonedInDungeon(scn, spy, scn.GetDSStartingLocation());
        DSTargetsCaptiveWith(scn, sonic, "lose", spy);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardActionAvailable(droid));
            return scn.LSDecisionAvailable("Choose Force to lose");
        });
    }

    @Test
    public void EightDEightMayCancelTortureTargetingDroidAtSameSite() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");
        var droid = scn.GetLSCard("droid");
        var workshop = scn.GetDSCard("workshop");
        var vader = scn.GetDSCard("vader");
        var torture = scn.GetDSCard("torture");
        scn.StartGame();
        scn.MoveLocationToTable(workshop);
        scn.MoveCardsToLocation(workshop, vader, threepio, droid);
        scn.CaptureCardWith(vader, threepio);
        DSTargetsCaptiveWith(scn, torture, "", threepio);
        LSCancelsWith8D8(scn, torture);
        assertTrue(threepio.isCaptive());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /**
     * 8D8 draws destiny 4 with Leia imprisoned and Luke escorted at the Dungeon; returns the captive released. The shuffles
     * move a fixed random seed along.
     */
    private PhysicalCardImpl ReleasedOfTwoCaptives(int shuffles) {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var dungeon = scn.GetDSCard("dungeon");
        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        ImprisonedInDungeon(scn, leia, dungeon);
        scn.MoveCardsToLocation(dungeon, vader, luke);
        scn.CaptureCardWith(vader, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        for (int i = 0; i < shuffles; i++) scn.ShuffleLSReserveDeck();
        LSUses8D8(scn, 4);
        //an escorted captive may escape or rally; an imprisoned one rallies
        PassResponsesUntil(scn, () -> !leia.isCaptive() || scn.LSDecisionAvailable("Choose release option"));
        if (!leia.isCaptive()) {
            assertTrue(luke.isCaptive());
            return leia;
        }
        scn.LSChooseEscape();
        scn.PassAllResponses();
        assertFalse(luke.isCaptive());
        assertTrue(leia.isCaptive());
        return luke;
    }

    @Test
    public void EightDEightReleasesOneOfAnImprisonedAndAnEscortedCaptiveAtRandom() {
        var released = new HashSet<String>();
        for (int i = 0; i < 40 && released.size() < 2; i++) {
            released.add(ReleasedOfTwoCaptives(i).getTitle());
        }
        assertEquals(2, released.size());
    }
}
