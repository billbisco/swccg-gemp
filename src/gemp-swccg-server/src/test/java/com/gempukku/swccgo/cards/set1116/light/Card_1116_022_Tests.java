package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;
import java.util.ArrayList;
import java.util.HashMap;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.*;

public class Card_1116_022_Tests {
    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("patience", "1116_22"); put("second", "1116_22"); put("obi", "1_21"); put("leia", "1_17"); put("han", "1_11");
        }}, new HashMap<>() {{ put("vader", "1_168"); put("trooper", "1_194"); put("prison", "1_284"); }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AJedisPatienceStatsIconsKeywordsAndHostLoreAreCorrect() {
        var s = scenario(); var c = s.GetLSCard("patience").getBlueprint();
        assertEquals("A Jedi's Patience", c.getTitle()); assertTrue(c.hasVirtualSuffix());
        assertEquals(Side.LIGHT, c.getSide()); assertEquals(Uniqueness.UNIQUE, c.getUniqueness());
        assertEquals(5, c.getDestiny(), s.epsilon); assertEquals(CardSubtype.USED_OR_LOST, c.getCardSubtype());
        assertEquals("Early on in his duel with Vader, Luke took his time in trying to sense his opponent's weaknesses.", c.getLore());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, c.getExpansionSet()); assertEquals(Rarity.V, c.getRarity());
        s.BlueprintCardTypeCheck(c, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        s.BlueprintIconCheck(c, new ArrayList<>() {{ add(Icon.INTERRUPT); add(Icon.TATOOINE); }});
        s.BlueprintKeywordCheck(c, new ArrayList<Keyword>());
    }

    private VirtualTableScenario ready(boolean captive, boolean frozen) {
        var s = scenario(); s.StartGame();
        s.MoveCardsToLSHand(s.GetLSCard("patience"), s.GetLSCard("second"));
        s.MoveCardsToLocation(s.GetLSStartingLocation(), s.GetLSCard("obi"), s.GetDSCard("vader"));
        if (captive) s.CaptureCardWith(s.GetDSCard("vader"), s.GetLSCard("obi"));
        if (frozen) s.FreezeCard(s.GetLSCard("obi"));
        s.SkipToLSTurn(Phase.CONTROL);
        return s;
    }

    @Test
    public void AJedisPatienceUsedRequiresACaptive() {
        var s = ready(false, false);
        assertFalse(s.LSCardPlayAvailable(s.GetLSCard("patience"), "Activate 3 Force"));
        assertTrue(s.LSCardPlayAvailable(s.GetLSCard("patience"), "Initiate duel"));
    }

    @Test
    public void AJedisPatienceUsedActivatesExactlyThreeAndGoesToUsedPile() {
        var s = ready(true, false); int force = s.GetLSForcePileCount(); int reserve = s.GetLSReserveDeckCount();
        s.LSPlayCard(s.GetLSCard("patience"), "Activate 3 Force"); s.PassAllResponses();
        assertEquals(force + 3, s.GetLSForcePileCount()); assertEquals(reserve - 3, s.GetLSReserveDeckCount());
        assertInZone(Zone.USED_PILE, s.GetLSCard("patience"));
    }

    @Test
    public void AJedisPatienceFrozenCaptiveAllowsUsedButNotLost() {
        var s = ready(true, true);
        assertTrue(s.LSCardPlayAvailable(s.GetLSCard("patience"), "Activate 3 Force"));
        assertFalse(s.LSCardPlayAvailable(s.GetLSCard("patience"), "Initiate duel"));
    }

    private void duel(VirtualTableScenario s, int light1, int light2, int dark1, int dark2) {
        s.PrepareLSDestiny(light2); s.PrepareLSDestiny(light1);
        s.PrepareDSDestiny(dark2); s.PrepareDSDestiny(dark1);
        assertTrue(s.LSCardPlayAvailable(s.GetLSCard("patience"), "Initiate duel"));
        s.LSPlayCard(s.GetLSCard("patience"), "Initiate duel");
        for (int i = 0; i < 32 && s.GetLSCard("patience").getZone() != Zone.LOST_PILE; i++) {
            if (s.LSHasCardChoiceAvailable(s.GetLSCard("obi"))) s.LSChooseCard(s.GetLSCard("obi"));
            else if (s.LSHasCardChoiceAvailable(s.GetDSCard("vader"))) s.LSChooseCard(s.GetDSCard("vader"));
            else s.PassAllResponses();
        }
        assertInZone(Zone.LOST_PILE, s.GetLSCard("patience"));
        for (int value : new int[]{light1, light2}) assertInZone(Zone.USED_PILE, s.GetLSDestiny(value));
        for (int value : new int[]{dark1, dark2}) assertInZone(Zone.USED_PILE, s.GetDSDestiny(value));
    }

    @Test
    public void AJedisPatienceDuelRequiresADarkJediPresentWithTheJedi() {
        for (boolean separated : new boolean[]{false, true}) {
            var s = scenario(); s.StartGame(); s.MoveCardsToLSHand(s.GetLSCard("patience"));
            s.MoveCardsToLocation(s.GetLSStartingLocation(), s.GetLSCard("obi"));
            if (separated) s.MoveCardsToLocation(s.GetDSStartingLocation(), s.GetDSCard("vader"));
            else {
                s.MoveOutOfPlay(s.GetDSCard("vader"));
                s.MoveCardsToLocation(s.GetLSStartingLocation(), s.GetDSCard("trooper"));
            }
            s.SkipToLSTurn(Phase.CONTROL);
            assertFalse(s.LSCardPlayAvailable(s.GetLSCard("patience"), "Initiate duel"));
        }
    }

    @Test
    public void AJedisPatienceImprisonedCaptiveAllowsUsedButIsNotPresentWithADarkJedi() {
        var s = scenario(); s.StartGame(); s.MoveCardsToLSHand(s.GetLSCard("patience"));
        s.MoveLocationToTable(s.GetDSCard("prison"));
        s.MoveCardsToLocation(s.GetDSCard("prison"), s.GetLSCard("obi"), s.GetDSCard("vader"));
        s.CaptureCardWith(s.GetDSCard("vader"), s.GetLSCard("obi"));
        s.gameState().imprisonCharacter(s.game(), s.GetLSCard("obi"), s.GetDSCard("prison"));
        s.SkipToLSTurn(Phase.CONTROL);
        assertTrue(s.LSCardPlayAvailable(s.GetLSCard("patience"), "Activate 3 Force"));
        assertFalse(s.LSCardPlayAvailable(s.GetLSCard("patience"), "Initiate duel"));
    }

    @Test
    public void AJedisPatienceLostIsOncePerGameAcrossCopiesButUsedRemainsAvailable() {
        var s = ready(true, false); duel(s, 6, 5, 1, 2);
        advanceToDarkControl(s); if (s.DSAnyDecisionsAvailable()) s.DSPass();
        assertFalse(s.LSCardPlayAvailable(s.GetLSCard("second"), "Initiate duel"));
        assertTrue(s.LSCardPlayAvailable(s.GetLSCard("second"), "Activate 3 Force"));
    }

    @Test
    public void AJedisPatienceUsedDoesNotConsumeTheOncePerGameDuel() {
        var s = ready(true, false);
        s.LSPlayCard(s.GetLSCard("second"), "Activate 3 Force"); s.PassAllResponses();
        advanceToDarkControl(s);
        if (s.DSAnyDecisionsAvailable()) s.DSPass();
        duel(s, 6, 5, 1, 2);
        assertPenalized(s, s.GetDSCard("vader"), s.GetLSCard("obi"));
    }

    private void advanceToDarkControl(VirtualTableScenario s) {
        for (int i = 0; i < 40 && s.gameState().getCurrentPlayerId().equals(s.LS); i++) {
            if (s.LSAnyDecisionsAvailable()) s.LSPass(); else s.DSPass();
        }
        s.SkipToPhase(Phase.CONTROL);
        assertEquals(s.DS, s.gameState().getCurrentPlayerId());
    }

    private boolean restricted(VirtualTableScenario s, PhysicalCardImpl card) {
        var querying = s.game().getModifiersQuerying();
        boolean noBattle = querying.isProhibitedFromParticipatingInBattle(s.gameState(), card, card.getOwner());
        assertEquals(noBattle, querying.mayNotMove(s.gameState(), card));
        return noBattle;
    }

    private void assertPenalized(VirtualTableScenario s, PhysicalCardImpl loser, PhysicalCardImpl winner) {
        assertTrue(restricted(s, loser));
        assertFalse(restricted(s, winner));
    }

    @Test
    public void AJedisPatienceDarkLoserMayNotParticipateInBattleOrMove() {
        var s = ready(false, false); duel(s, 6, 5, 1, 2);
        assertPenalized(s, s.GetDSCard("vader"), s.GetLSCard("obi"));
    }

    @Test
    public void AJedisPatienceLightLoserMayNotParticipateInBattleOrMove() {
        var s = ready(false, false); duel(s, 1, 2, 6, 5);
        assertPenalized(s, s.GetLSCard("obi"), s.GetDSCard("vader"));
    }

    @Test
    public void AJedisPatienceTiedTotalsPenalizeNobody() {
        // Obi-Wan ability 6 + 6 + 1 against Vader ability 6 + 5 + 2
        var s = ready(false, false); duel(s, 6, 1, 5, 2);
        assertFalse(restricted(s, s.GetLSCard("obi")));
        assertFalse(restricted(s, s.GetDSCard("vader")));
    }

    @Test
    public void AJedisPatiencePenaltyEndsWithTheTurn() {
        var s = ready(false, false); duel(s, 6, 5, 1, 2);
        advanceToDarkControl(s);
        assertFalse(restricted(s, s.GetDSCard("vader")));
    }

    @Test
    public void AJedisPatienceNonFrozenCaptiveJediCanDuel() {
        var s = ready(true, false); duel(s, 6, 5, 1, 2);
        assertTrue(s.GetLSCard("obi").isCaptive());
        assertTrue(restricted(s, s.GetDSCard("vader")));
    }

    @Test
    public void AJedisPatienceDuelsWithLeiaButNotWithAnotherNonJedi() {
        for (String key : new String[]{"leia", "han"}) {
            var s = scenario(); s.StartGame(); s.MoveCardsToLSHand(s.GetLSCard("patience"));
            s.MoveCardsToLocation(s.GetLSStartingLocation(), s.GetLSCard(key), s.GetDSCard("vader"));
            s.SkipToLSTurn(Phase.CONTROL);
            assertEquals(key.equals("leia"), s.LSCardPlayAvailable(s.GetLSCard("patience"), "Initiate duel"));
        }
    }

    @Test
    public void AJedisPatienceLoserIsLeftOutOfABattleHereThisTurn() {
        var s = scenario(); s.StartGame(); s.MoveCardsToLSHand(s.GetLSCard("patience"));
        var site = s.GetLSStartingLocation();
        s.MoveCardsToLocation(site, s.GetLSCard("obi"), s.GetDSCard("vader"), s.GetDSCard("trooper"));
        s.SkipToDSTurn(Phase.BATTLE); s.DSPass();
        duel(s, 6, 5, 1, 2);
        s.PassAllResponses(); if (s.LSAnyDecisionsAvailable()) s.LSPass();
        s.DSInitiateBattle(site);
        assertTrue(s.IsParticipatingInBattle(s.GetDSCard("trooper")));
        assertFalse(s.IsParticipatingInBattle(s.GetDSCard("vader")));
    }
}
