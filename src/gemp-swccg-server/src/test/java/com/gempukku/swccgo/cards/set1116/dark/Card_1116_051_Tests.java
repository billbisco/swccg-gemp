package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1116_051_Tests {
    private static final String SHIELD = "Play a Defensive Shield";
    private static final String BREAK_COVER = "'Break cover' of a spy";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("spy", "2_5"), Map.entry("spy2", "3_11"),
                        Map.entry("wookiee", "7_50"),
                        Map.entry("blaster", "6_89"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("droid", "1116_51"),
                        Map.entry("starting", "13_69"),
                        Map.entry("shield", "13_51"),
                        Map.entry("trooper", "1_194"))),
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void Droid3B310StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("droid").getBlueprint();
        assertEquals("3B3-10", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals("Infantry battle droid who assumed command after his regiment's commander fell to Amidala's blaster. Re-routed Droid Control Ship orders to himself in the heat of battle.", card.getLore());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.DROID)));
        scn.BlueprintModelTypeCheck(card, new ArrayList<>(List.of(ModelType.BATTLE)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.DROID, Icon.PRESENCE, Icon.THEED_PALACE, Icon.EPISODE_I)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.HEROIC, Keyword.INFANTRY_BATTLE_DROID)));
    }

    private VirtualTableScenario Deployed(boolean shieldStacked) {
        var scn = GetScenario();
        scn.StartGame();
        var starting = scn.GetDSCard("starting");
        scn.MoveCardsToDSSideOfTable(starting);
        if (shieldStacked) scn.StackCardsFaceDownOn(starting, scn.GetDSCard("shield"));
        scn.MoveCardsToDSHand(scn.GetDSCard("droid"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("droid"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 10 && !(scn.DSDecisionAvailable("optional") && scn.DSCardActionAvailable(scn.GetDSCard("droid"))) && !scn.AwaitingLSDeployPhaseActions(); i++) {
            if (scn.DSAnyDecisionsAvailable()) scn.DSPass();
            else scn.LSPass();
        }
        return scn;
    }

    @Test
    public void Droid3B310WhenDeployedMayPlayShieldFromUnderStartingEffect() {
        var scn = Deployed(true);
        var shield = scn.GetDSCard("shield");
        scn.DSUseCardAction(scn.GetDSCard("droid"), SHIELD);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    @Test
    public void Droid3B310MayDeclineTheShield() {
        var scn = Deployed(true);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("droid"), SHIELD));
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("starting"), scn.GetDSCard("shield")));
    }

    @Test
    public void Droid3B310OffersNothingWithoutAShieldUnderStartingEffect() {
        assertTrue(Deployed(false).AwaitingLSDeployPhaseActions());
    }

    private VirtualTableScenario MovePhase(boolean spyHere, boolean undercover, int force) {
        var scn = GetScenario();
        scn.StartGame();
        var spy = scn.GetLSCard("spy");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"));
        scn.MoveCardsToLocation(spyHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), spy);
        if (undercover) scn.MakeCardGoUndercover(spy);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void Droid3B310UsesOneForceToBreakCoverOfAnUndercoverSpyHere() {
        var scn = MovePhase(true, true, 1);
        var spy = scn.GetLSCard("spy");
        scn.DSUseCardAction(scn.GetDSCard("droid"), BREAK_COVER);
        scn.DSChooseCard(spy);
        scn.PassAllResponses();
        assertFalse(spy.isUndercover());
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void Droid3B310CannotBreakCoverElsewhereOrWithoutForceOrOfASpyWhoIsNotUndercover() {
        assertFalse(MovePhase(false, true, 1).DSActionAvailable(BREAK_COVER));
        assertFalse(MovePhase(true, true, 0).DSActionAvailable(BREAK_COVER));
        assertFalse(MovePhase(true, false, 1).DSActionAvailable(BREAK_COVER));
    }

    @Test
    public void Droid3B310CannotBreakCoverDuringOpponentsMovePhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"), scn.GetLSCard("spy"));
        scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(1);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("droid"), BREAK_COVER));
    }

    /** A Wookiee fires a Mos Eisley Blaster (target is forfeit -2) at the given character and returns that character's forfeit. */
    private int ForfeitAfterMosEisleyBlaster(String target) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var wookiee = scn.GetLSCard("wookiee");
        var card = scn.GetDSCard(target);
        scn.MoveCardsToLocation(site, card, wookiee);
        scn.AttachCardsTo(wookiee, scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(card);
        for (int i = 0; i < 5; i++) scn.PassAllResponses();
        return scn.GetForfeit(card);
    }

    @Test
    public void Droid3B310ForfeitMayNotBeReduced() {
        assertEquals(0, ForfeitAfterMosEisleyBlaster("trooper"));
        assertEquals(3, ForfeitAfterMosEisleyBlaster("droid"));
    }

    @Test
    public void Droid3B310BreaksCoverOfOnlyOneSpyEachMovePhase() {
        var scn = MovePhase(true, true, 3);
        var secondSpy = scn.GetLSCard("spy2");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), secondSpy);
        scn.MakeCardGoUndercover(secondSpy);
        scn.DSUseCardAction(scn.GetDSCard("droid"), BREAK_COVER);
        scn.DSChooseCard(scn.GetLSCard("spy"));
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(secondSpy.isUndercover());
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("droid"), BREAK_COVER));
    }
}
