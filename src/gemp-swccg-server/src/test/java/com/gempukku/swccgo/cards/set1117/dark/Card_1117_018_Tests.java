package com.gempukku.swccgo.cards.set1117.dark;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.ArrayList;
import java.util.HashMap;
import org.junit.Test;

public class Card_1117_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel1", "1_28");
                    put("rebel2", "1_28");
                    put("rebel3", "1_28");
                    put("awayRebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trace", "1117_18");
                    put("galen", "1117_13");
                    put("saber", "1117_15");
                    put("fighter", "1117_14");
                    put("otherShip", "1_305");
                    put("pilot", "1_180");
                    put("trooper", "1_194");
                    put("tatooine", "1_289");
                    put("moseisley", "1_295");
                    put("jundland", "1_293");
                    put("cantina", "1_290");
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

    private static final String THROW = "'Throw' Galen's Lightsaber";
    private static final String RELOCATE = "Relocate Galen's Fighter";
    private static final String TAKE_TOP = "Take top card of Used Pile into hand";
    private static final String TAKE_ANY = "Take card from Used Pile into hand";

    @Test
    public void IfTheTraceWasCorrectStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("trace").getBlueprint();
        assertEquals("If The Trace Was Correct", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EPIC_EVENT, card.getCardCategory());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void IfTheTraceWasCorrectDeploysOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("trace"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("trace"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("trace"));
    }

    /** Galen (with his lightsaber) in battle at Mos Eisley against Luke and three Rebel Troopers. */
    private VirtualTableScenario GalenInBattleWeaponsSegment(boolean traceOnTable) {
        var scn = GetScenario();
        var site = scn.GetDSCard("moseisley");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        if (traceOnTable) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("trace"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("galen"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"),
                scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("rebel3"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("awayRebel"));
        scn.AttachCardsTo(scn.GetDSCard("galen"), scn.GetDSCard("saber"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    private void ThrowLightsaber(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("trace"), THROW);
        scn.PassAllResponses();
    }

    @Test
    public void IfTheTraceWasCorrectThrownLightsaberHitsUpToHalfDestinyRoundedUp() {
        //test1: lightsaber goes to Used Pile
        //test2: only opponent's characters of ability < 3 present may be chosen
        //test3: destiny 3 allows two characters
        //test4: chosen characters are hit, others are not
        var scn = GalenInBattleWeaponsSegment(true);
        ThrowLightsaber(scn, 3);
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("saber"))); //test1
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("rebel3"))); //test2
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("luke"), scn.GetDSCard("trooper"), scn.GetLSCard("awayRebel"))); //test2
        assertEquals(0, scn.DSGetChoiceMin());
        assertEquals(2, scn.DSGetChoiceMax()); //test3
        scn.DSChooseCards(scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("rebel1").isHit()); //test4
        assertTrue(scn.GetLSCard("rebel2").isHit()); //test4
        assertFalse(scn.GetLSCard("rebel3").isHit()); //test4
    }

    @Test
    public void IfTheTraceWasCorrectThrownLightsaberDestinyTwoAllowsOneCharacter() {
        var scn = GalenInBattleWeaponsSegment(true);
        ThrowLightsaber(scn, 2);
        assertEquals(1, scn.DSGetChoiceMax());
    }

    @Test
    public void IfTheTraceWasCorrectThrownLightsaberDestinyZeroHitsNobody() {
        var scn = GalenInBattleWeaponsSegment(true);
        ThrowLightsaber(scn, 0);
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("saber")));
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        for (String rebel : new String[]{"rebel1", "rebel2", "rebel3"}) assertFalse(scn.GetLSCard(rebel).isHit());
    }

    @Test
    public void IfTheTraceWasCorrectMayFireTheLightsaberInsteadOfThrowingIt() {
        var scn = GalenInBattleWeaponsSegment(true);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("trace"), THROW));
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("galen"), scn.GetDSCard("saber")));
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("trace"), THROW));
    }

    @Test
    public void IfTheTraceWasCorrectMustBeOnTableToThrowTheLightsaber() {
        var scn = GalenInBattleWeaponsSegment(false);
        assertFalse(scn.DSActionAvailable(THROW));
    }

    @Test
    public void IfTheTraceWasCorrectGalensFighterIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var querying = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fighter"), scn.GetDSCard("otherShip"));
        assertEquals(0, querying.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("fighter")), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("trace"));
        assertEquals(4, querying.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("fighter")), scn.epsilon);
        assertEquals(0, querying.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("otherShip")), scn.epsilon);
    }

    private VirtualTableScenario DeployPhaseWithShipsInHand(boolean traceOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToDSHand(scn.GetDSCard("fighter"), scn.GetDSCard("otherShip"));
        if (traceOnTable) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("trace"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void IfTheTraceWasCorrectGalensFighterMayDeployToSites() {
        //test1: interior and exterior sites
        //test2: deploys landed for its deploy cost
        var scn = DeployPhaseWithShipsInHand(true);
        var fighter = scn.GetDSCard("fighter");
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(fighter);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("jundland"), scn.GetDSCard("cantina"))); //test1
        scn.DSChooseCard(scn.GetDSCard("jundland"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("jundland"), fighter); //test2
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void IfTheTraceWasCorrectOtherStarshipsMayNotDeployToSites() {
        var scn = DeployPhaseWithShipsInHand(true);
        scn.DSDeployCard(scn.GetDSCard("otherShip"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tatooine")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("jundland"), scn.GetDSCard("cantina")));
    }

    /** Galen's Fighter at Jundland Wastes in Dark's move phase; Luke at Mos Eisley if opponent is to occupy it. */
    private VirtualTableScenario MovePhaseWithFighterAtJundlandWastes(int force, boolean opponentAtMosEisley) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        scn.MoveLocationToTable(scn.GetDSCard("moseisley"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("trace"));
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), scn.GetDSCard("fighter"));
        if (opponentAtMosEisley) scn.MoveCardsToLocation(scn.GetDSCard("moseisley"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void IfTheTraceWasCorrectRelocatesGalensFighterToABattlegroundSiteForThreeForceAsItsRegularMove() {
        //test1: only another battleground site may be chosen
        //test2: 3 Force used although the fighter otherwise moves for free
        //test3: that was its regular move
        var scn = MovePhaseWithFighterAtJundlandWastes(6, false);
        var trace = scn.GetDSCard("trace");
        scn.DSUseCardAction(trace, RELOCATE);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("moseisley"))); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("jundland"))); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tatooine"))); //test1
        scn.DSChooseCard(scn.GetDSCard("moseisley"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("moseisley"), scn.GetDSCard("fighter"));
        assertEquals(3, scn.GetDSForcePileCount()); //test2
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(trace, RELOCATE)); //test3
    }

    @Test
    public void IfTheTraceWasCorrectCannotRelocateWithTwoForce() {
        var scn = MovePhaseWithFighterAtJundlandWastes(2, false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("trace"), RELOCATE));
    }

    @Test
    public void IfTheTraceWasCorrectRelocatesOnlyDuringYourMovePhase() {
        var scn = MovePhaseWithFighterAtJundlandWastes(6, false);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("trace"), RELOCATE));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(3);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("trace"), RELOCATE));
    }

    private void RelocateToMosEisley(VirtualTableScenario scn) {
        scn.DSUseCardAction(scn.GetDSCard("trace"), RELOCATE);
        scn.DSChooseCard(scn.GetDSCard("moseisley"));
    }

    @Test
    public void IfTheTraceWasCorrectMayTakeTopCardOfUsedPileWhenGalensFighterMovesToASiteOpponentOccupies() {
        var scn = MovePhaseWithFighterAtJundlandWastes(3, true);
        RelocateToMosEisley(scn);
        PassResponsesUntil(scn, "Relocated ");
        var top = scn.GetTopOfDSUsedPile();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("trace"), TAKE_TOP));
        scn.DSUseCardAction(scn.GetDSCard("trace"), TAKE_TOP);
        scn.PassAllResponses();
        assertInHand(top);
    }

    @Test
    public void IfTheTraceWasCorrectDoesNotTakeUsedPileCardWhenOpponentDoesNotOccupyTheSite() {
        var scn = MovePhaseWithFighterAtJundlandWastes(3, false);
        RelocateToMosEisley(scn);
        assertFalse(OfferedDuringResponses(scn, "Used Pile into hand"));
        assertAtLocation(scn.GetDSCard("moseisley"), scn.GetDSCard("fighter"));
    }

    private VirtualTableScenario FighterLandsAtMosEisley(boolean opponentThere) {
        var scn = MovePhaseWithFighterAtJundlandWastes(0, opponentThere);
        var fighter = scn.GetDSCard("fighter");
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), fighter);
        scn.BoardAsPilot(fighter, scn.GetDSCard("pilot"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("galen"));
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSFiller(3));
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(0, scn.GetDSForcePileCount());
        scn.DSUseCardAction(fighter, "Land");
        scn.DSChooseCard(scn.GetDSCard("moseisley"));
        return scn;
    }

    @Test
    public void IfTheTraceWasCorrectMayTakeAnyCardFromUsedPileWhenGalensFighterLandsForFreeAtASiteOpponentOccupies() {
        var scn = FighterLandsAtMosEisley(true);
        PassResponsesUntil(scn, "Landed ");
        var buried = scn.GetDSCard("galen");
        assertTrue(scn.GetDSUsedPile().contains(buried));
        assertTrue(scn.GetTopOfDSUsedPile() != buried);
        scn.DSUseCardAction(scn.GetDSCard("trace"), TAKE_ANY);
        scn.PassAllResponses();
        scn.DSChooseCard(buried);
        scn.PassAllResponses();
        assertInHand(buried);
    }

    @Test
    public void IfTheTraceWasCorrectDoesNotTakeUsedPileCardWhenLandingWhereOpponentIsNot() {
        var scn = FighterLandsAtMosEisley(false);
        assertFalse(OfferedDuringResponses(scn, "Used Pile into hand"));
        assertAtLocation(scn.GetDSCard("moseisley"), scn.GetDSCard("fighter"));
    }

    /** Passes every optional response, returning whether the action was offered at any of them. */
    private boolean OfferedDuringResponses(VirtualTableScenario scn, String action) {
        boolean offered = false;
        while (scn.GetCurrentDecision().getText().contains("Optional responses")) {
            offered |= scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable(action);
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return offered;
    }

    /** Passes optional responses up to the one for the named result. */
    private void PassResponsesUntil(VirtualTableScenario scn, String result) {
        while (!scn.GetCurrentDecision().getText().contains(result)) {
            assertTrue(scn.GetCurrentDecision().getText().contains("Optional responses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
