package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Played tests of the versions in FoundVersionsTable that play differently from the bare card. */
public class FoundVersionsGameplayTests {
    static VirtualTableScenario scenario(Map<String, String> light, Map<String, String> dark) {
        return new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.DeclineLSStartingInterrupt, StartingSetup.DeclineDSStartingInterrupt,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    static float power(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getPower(scn.gameState(), card);
    }

    /** Is the action offered now? False (not an error) while that player has no action to choose. */
    static boolean offered(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        try {
            return scn.ActionAvailable(card.getOwner(), card, text);
        } catch (IllegalStateException noActionDecision) {
            return false;
        }
    }

    /** Both players pass until the card offers the action (at most 30 decisions). */
    static boolean passUntilOffered(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 30; ++i) {
            if (offered(scn, card, text))
                return true;
            if (scn.DSAnyDecisionsAvailable()) {
                if (scn.DSDecisionAvailable("Do you want to draw")) scn.DSChooseYes(); else scn.DSPass();
            }
            else if (scn.LSAnyDecisionsAvailable()) {
                if (scn.LSDecisionAvailable("Do you want to draw")) scn.LSChooseYes(); else scn.LSPass();
            }
            else
                return false;
        }
        return false;
    }

    // ---- Electrobinoculars (1_35o)

    @Test
    public void ElectrobinocularsPrintedCostsTwoToDeployAndOneToPeek() {
        for (String id : new String[]{"1_35", "1_35o"}) {
            var scn = scenario(Map.of("device", id, "luke", "1_19"), Map.of());
            var device = scn.GetLSCard("device");
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
            scn.MoveCardsToLSHand(device);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.DrainLSForcePileTo(1);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, id.equals("1_35"), scn.LSDeployAvailable(device));

            scn.AttachCardsTo(luke, device);
            scn.SkipToDSTurn(Phase.DEPLOY);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.DrainLSForcePileTo(1);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, id.equals("1_35o"), scn.LSCardActionAvailable(device, "Peek"));
        }
    }

    // ---- Tatooine: Lars' Moisture Farm (1_132o)

    @Test
    public void LarsMoistureFarmPrintedMakesOwenDeployForOneLess() {
        for (String id : new String[]{"1_132", "1_132o"}) {
            var scn = scenario(Map.of("farm", id, "owen", "1115_21"), Map.of());
            var farm = scn.GetLSCard("farm");
            var owen = scn.GetLSCard("owen");
            scn.StartGame();
            scn.MoveLocationToTable(farm);
            scn.MoveCardsToLSHand(owen);
            float cost = scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), owen, owen, farm, false, null, false, 0, null, true);
            assertEquals(id, owen.getBlueprint().getDeployCost() - (id.equals("1_132") ? 0 : 1), cost, 0);
        }
    }

    // ---- Death Star: Level 6 Core Shaft Corridor (101_1o)

    @Test
    public void LevelSixCoreShaftCorridorPrintedHelpsOnlyOnDeathStar() {
        for (String id : new String[]{"101_1", "101_1o"}) {
            var scn = scenario(Map.of("shaft", id, "luke", "1_19", "obiwan", "1_21"), Map.of());
            var shaft = scn.GetLSCard("shaft");
            var luke = scn.GetLSCard("luke");
            var obiwan = scn.GetLSCard("obiwan");
            scn.StartGame();
            scn.MoveLocationToTable(shaft);
            scn.MoveCardsToLocation(shaft, luke);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), obiwan);
            assertEquals(id, luke.getBlueprint().getPower() + 2, power(scn, luke), 0);
            assertEquals(id, obiwan.getBlueprint().getPower() + (id.equals("101_1") ? 2 : 0), power(scn, obiwan), 0);
        }
    }

    // ---- Knowledge And Defense (4_125o1)

    @Test
    public void KnowledgeAndDefenseRevisedLeavesNoBattlegrounds() {
        for (String id : new String[]{"4_125", "4_125o1"}) {
            var scn = scenario(Map.of(), Map.of("effect", id));
            var effect = scn.GetDSCard("effect");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.SkipToLSTurn();
            assertTrue(Filters.battleground.accepts(scn.game(), site));
            scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToTopOfReserveDeck(VirtualTableScenario.LS, effect);
            effect.setInserted(true);
            scn.SkipToPhase(Phase.DEPLOY);
            if (scn.GetDSLostPile().contains(effect))
                assertEquals(id, id.equals("4_125"), Filters.battleground.accepts(scn.game(), site));
            else
                throw new AssertionError(id + " was not revealed: " + scn.DescribeDecision(VirtualTableScenario.LS));
        }
    }

    // ---- Astromech Translator (4_8o1)

    @Test
    public void AstromechTranslatorRevisedDeploysOnlyOnYourStarfighter() {
        for (String id : new String[]{"4_8", "4_8o1"}) {
            var scn = scenario(Map.of("device", id, "system", "1_127"), Map.of("tie", "4_172"));
            var device = scn.GetLSCard("device");
            var system = scn.GetLSCard("system");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLocation(system, scn.GetDSCard("tie"));
            scn.MoveCardsToLSHand(device);
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(id, id.equals("4_8"), scn.LSDeployAvailable(device));
        }
    }

    // ---- TIE Avenger (4_172o1)

    @Test
    public void TieAvengerRevisedDeploysForLessAtASectorWithYourStarDestroyer() {
        for (String id : new String[]{"4_172", "4_172o1"}) {
            var scn = scenario(Map.of(), Map.of("tie", id, "field", "4_155", "hoth", "3_143", "isd", "1_302"));
            var tie = scn.GetDSCard("tie");
            var field = scn.GetDSCard("field");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("hoth"));
            scn.MoveLocationToTable(field);
            scn.MoveCardsToLocation(field, scn.GetDSCard("isd"));
            scn.MoveCardsToDSHand(tie);
            scn.SkipToDSTurn(Phase.DEPLOY);
            scn.DrainDSForcePileTo(0);
            scn.DSActivateForceCheat(2);
            float cost = scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), tie, tie, field, false, null, false, 0, null, true);
            assertEquals(id, id.equals("4_172") ? 3 : 2, cost, 0);
        }
    }

    // ---- Thrown Back / Drop! (V), Virtual Set 3 (702_203016, 702_203016o, 702_203030o)

    @Test
    public void ThrownBackOriginalIgnoresYourProtocolDroid() {
        for (String id : new String[]{"702_203016", "702_203016o"}) {
            var scn = scenario(Map.of("effect", id, "threepio", "1_5", "card", "1_19"), Map.of("alter", "1_239"));
            var effect = scn.GetLSCard("effect");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(effect);
            scn.MoveCardsToLSHand(scn.GetLSCard("card"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertTrue(id, scn.LSCardActionAvailable(effect, "bottom of Used Pile"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("threepio"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id, id.endsWith("o"), scn.LSCardActionAvailable(effect, "bottom of Used Pile"));
        }
    }

    // ---- Virtual Defensive Shields: Thrown Back (V) 220_10o, Drop! (V) 220_2o

    @Test
    public void DropPrintedCostsTwoForceAtTheEndOfATurn() {
        for (String id : new String[]{"220_2", "220_2o"}) {
            var scn = scenario(Map.of(), Map.of("shield", id));
            var shield = scn.GetDSCard("shield");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(shield);
            scn.SkipToDSTurn(Phase.DRAW);
            scn.MoveCardsToLSHand(scn.GetLSFillerRange(16));
            scn.DrainDSForcePileTo(2);
            assertTrue(scn.GetLSHandCount() >= 15);
            boolean removes = false;
            for (int i = 0; i < 12 && !removes && scn.GetCurrentPlayer().equals(VirtualTableScenario.DS); ++i) {
                removes = offered(scn, shield, "Remove cards");
                if (!removes) {
                    if (scn.DSAnyDecisionsAvailable()) scn.DSPass(); else scn.LSPass();
                }
            }
            assertEquals(id, id.equals("220_2o"), removes);
            if (id.equals("220_2o")) {
                scn.DSUseCardAction(shield);
                scn.PassAllResponses();
                assertEquals(9, scn.GetLSHandCount());
                assertEquals(0, scn.GetDSForcePileCount());
            }
        }
    }

    // ---- Macroscan (V) (702_210037)

    @Test
    public void MacroscanVirtualRevealsTopCardsAndPlacesOneInUsedPile() {
        var scn = scenario(Map.of(), Map.of("scan", "702_210037"));
        var scan = scn.GetDSCard("scan");
        scn.StartGame();
        scn.MoveCardsToDSHand(scan);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scan);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scan));
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(scan, "re-circulate"));
        scn.DSActivateForceCheat(2);
        int used = scn.GetDSUsedPileCount();
        var top = scn.GetTopOfDSReserveDeck();
        scn.DSUseCardAction(scan, "Reveal");
        scn.DSDecided(2);
        for (int i = 0; i < 10 && !scn.DSDecisionAvailable("Choose card to place in used pile"); ++i) {
            if (scn.LSAnyDecisionsAvailable()) scn.LSPass(); else scn.DSPass();
        }
        scn.DSChooseCard(top);
        scn.PassAllResponses();
        assertEquals(used + 3, scn.GetDSUsedPileCount()); // 2 Force used and the chosen card
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scan, "Reveal"));
    }

    // ---- Twilight Is Upon Me (V), Virtual Set 13 (702_213048)

    @Test
    public void TwilightIsUponMeOfSetThirteenNeedsHeIsTheChosenOne() {
        var scn = scenario(Map.of("effect", "702_213048", "objective", "208_25", "prophecy", "208_14", "luke", "1_19"), Map.of());
        var effect = scn.GetLSCard("effect");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToTopOfReserveDeck(VirtualTableScenario.LS, scn.GetLSCard("objective"));
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(effect));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        scn.LSPass();
        scn.DSPass();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(effect));
        scn.LSDeployCard(effect);
        scn.PassAllResponses();
        float before = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), VirtualTableScenario.DS);
        scn.AttachCardsTo(site, scn.GetLSCard("prophecy"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        float after = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), VirtualTableScenario.DS);
        assertTrue(before + " " + after, after < before + 1);
    }

    // ---- Help Me Obi-Wan Kenobi & Quite A Mercenary (702_213052)

    @Test
    public void HelpMeObiWanKenobiAndQuiteAMercenaryExcludesALowAbilityCharacter() {
        var scn = scenario(Map.of("interrupt", "702_213052", "obiwan", "1_21"), Map.of("trooper", "1_194", "vader", "1_168", "chamber", "6_162"));
        var interrupt = scn.GetLSCard("interrupt");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSCard("trooper"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(interrupt);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        int lost = scn.GetDSLostPileCount();
        assertTrue(scn.LSCardPlayAvailable(interrupt, "Exclude"));
        scn.LSPlayCard(interrupt, "Exclude");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        for (int i = 0; i < 10 && !scn.AwaitingDSForceLossPayment(); ++i) {
            if (scn.DSAnyDecisionsAvailable()) scn.DSPass(); else scn.LSPass();
        }
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("weapons segment");
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("trooper")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
    }

    // ---- A Good Blaster At Your Side & Restricted Deployment (702_218014)

    @Test
    public void GoodBlasterAndRestrictedDeploymentMakesOpponentLoseOneForceOnly() {
        var scn = scenario(Map.of("effect", "702_218014", "luke", "1_19", "blaster", "1_152"), Map.of());
        var effect = scn.GetLSCard("effect");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(effect));
        int life = scn.GetDSLifeForceRemaining();
        scn.LSUseCardAction(effect);
        scn.PassAllResponsesUntil("lose");
        if (scn.AwaitingDSForceLossPayment()) scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 1, scn.GetDSLifeForceRemaining());
        if (scn.DSAnyDecisionsAvailable()) scn.DSPass();
        assertFalse(offered(scn, effect, null));
    }

    // ---- No Bargain (V) (702_225004)

    @Test
    public void NoBargainVirtualPlacesACardOnForcePileWhenOpponentDeploysToTheAudienceChamber() {
        var scn = scenario(Map.of("luke", "1_19"), Map.of("effect", "702_225004", "chamber", "6_162"));
        var effect = scn.GetDSCard("effect");
        var chamber = scn.GetDSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToDSHand(effect);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(effect);
        if (scn.DSHasCardChoiceAvailable(chamber)) scn.DSChooseCard(chamber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(chamber, effect));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(chamber);
        assertTrue(passUntilOffered(scn, effect, null));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(effect);
        for (int i = 0; i < 6 && !scn.DSHasCardChoiceAvailable(scn.GetDSFiller(1)) && scn.GetDSForcePileCount() == force; ++i) {
            if (scn.LSAnyDecisionsAvailable()) scn.LSPass(); else if (scn.DSAnyDecisionsAvailable()) scn.DSPass();
        }
        if (scn.DSHasCardChoiceAvailable(scn.GetDSFiller(1))) scn.DSChooseCard(scn.GetDSFiller(1));
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
    }

    // ---- Strategic Reserves (V), Virtual Set 4 (702_204048, 702_204048o)

    @Test
    public void StrategicReservesOfSetFourTakesAUniqueStormtrooperOnlyAsFirstPublished() {
        for (String id : new String[]{"702_204048", "702_204048o"}) {
            var scn = scenario(Map.of("luke", "1_19"), Map.of("effect", id, "fn2003", "204_39", "trooper", "204_40"));
            var effect = scn.GetDSCard("effect");
            var fn2003 = scn.GetDSCard("fn2003");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(effect);
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
            scn.MoveCardsToDSHand(fn2003);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(site);
            for (int i = 0; i < 6 && scn.LSDecisionAvailable("responses"); ++i) scn.LSPass();
            assertEquals(id, id.endsWith("o"), scn.DSCardActionAvailable(effect));
            if (id.endsWith("o")) {
                scn.DSUseCardAction(effect);
                if (scn.DSHasCardChoiceAvailable(fn2003)) scn.DSChooseCard(fn2003);
                scn.PassAllResponses();
                assertTrue(scn.IsStackedOn(effect, fn2003));
                assertFalse(scn.IsActiveForceDrain());
                scn.SkipToDSTurn(Phase.DEPLOY);
                scn.DSActivateForceCheat(5);
                assertTrue(scn.DSCardPlayAvailable(fn2003));
            }
        }
    }

    // ---- Imperial Domination (V), Virtual Set 1 (702_201043)

    @Test
    public void ImperialDominationOfSetOneTakesAnImperialDrawnForDestinyIntoHand() {
        var scn = scenario(Map.of("luke", "1_19"), Map.of("effect", "702_201043", "vader", "1_168", "tarkin", "1_179"));
        var effect = scn.GetDSCard("effect");
        var tarkin = scn.GetDSCard("tarkin");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(3);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfDSReserveDeck(tarkin);
        assertTrue(passUntilOffered(scn, effect, null));
        scn.DSUseCardAction(effect);
        scn.PassResponses();
        assertInZone(Zone.HAND, tarkin);
    }

    // ---- Young Skywalker, Virtual Set 8 (702_208012)

    @Test
    public void YoungSkywalkerOfSetEightGainsPowerForDarkJediAndRetrievesOnlyWithoutOne() {
        var scn = scenario(Map.of("luke", "702_208012"), Map.of("vader", "1_168"));
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        assertEquals(6, power(scn, luke), 0);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(luke, "Retrieve"));
        scn.LSUseCardAction(luke, "Retrieve");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(2));
        scn.MoveCardsToLocation(site, vader);
        assertEquals(7, power(scn, luke), 0);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(luke, "Retrieve"));
    }

    // ---- Theron Nett (V) (204_12o)

    @Test
    public void TheronNettFirstReleaseSlipPaysOneForceAboardRedTen() {
        for (String id : new String[]{"204_12", "204_12o"}) {
            var scn = scenario(Map.of("theron", id, "red10", "7_145", "system", "1_127"), Map.of("isd", "1_302", "turbo", "1_323"));
            var theron = scn.GetLSCard("theron");
            var red10 = scn.GetLSCard("red10");
            var isd = scn.GetDSCard("isd");
            var system = scn.GetLSCard("system");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLocation(system, red10, isd);
            scn.BoardAsPilot(red10, theron);
            scn.AttachCardsTo(isd, scn.GetDSCard("turbo"));
            scn.DSActivateForceCheat(5);
            scn.DSStartBattleAndSkipToWeaponsSegment(system);
            scn.DSUseCardAction(scn.GetDSCard("turbo"), "Fire");
            if (scn.DSHasCardChoiceAvailable(red10)) scn.DSChooseCard(red10);
            assertTrue(id, passUntilOffered(scn, theron, "Cancel weapon destiny"));
            int life = scn.GetLSLifeForceRemaining();
            scn.LSUseCardAction(theron, "Cancel weapon destiny");
            for (int i = 0; i < 6 && !scn.AwaitingLSForceLossPayment() && id.endsWith("o"); ++i) {
                if (scn.DSAnyDecisionsAvailable()) scn.DSPass(); else if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
            }
            if (scn.AwaitingLSForceLossPayment()) scn.LSPayForceLossFromReserveDeck();
            assertEquals(id, id.equals("204_12") ? 0 : 1, life - scn.GetLSLifeForceRemaining());
        }
    }

    // ---- Imperial Detention (702_200098o)

    @Test
    public void ImperialDetentionFirstPublishedLeavesIMustBeAllowedToSpeakAlone() {
        for (String id : new String[]{"702_200098", "702_200098o"}) {
            var scn = scenario(Map.of("speak", "6_55"), Map.of("shield", id));
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
            scn.MoveCardsToLSHand(scn.GetLSCard("speak"));
            assertEquals("I Must Be Allowed To Speak", scn.GetLSCard("speak").getTitle());
            assertEquals(id, id.equals("702_200098"), scn.game().getModifiersQuerying().hasGameTextModification(scn.gameState(), scn.GetLSCard("speak"),
                    com.gempukku.swccgo.logic.modifiers.ModifyGameTextType.I_MUST_BE_ALLOWED_TO_SPEAK__DOES_NOT_TARGET_LOCATIONS_EXCEPT_LARS_MOISTURE_FARM_AND_JABBAS_PALACE_SITES));
        }
    }

    // ---- Quantum Storm (223_44): the card says "your [Hoth] cannon"

    @Test
    public void QuantumStormNeedsYourOwnHothCannon() {
        for (boolean own : new boolean[]{true, false}) {
            var scn = scenario(Map.of("storm", "223_44", "hoth", "3_55", "site", "3_62", "gun", "3_72"),
                    Map.of("isd", "1_302", "piett", "3_85", "gun", "3_161"));
            var storm = scn.GetLSCard("storm");
            var hoth = scn.GetLSCard("hoth");
            var isd = scn.GetDSCard("isd");
            var gun = own ? scn.GetLSCard("gun") : scn.GetDSCard("gun");
            scn.StartGame();
            scn.MoveLocationToTable(hoth);
            scn.MoveLocationToTable(scn.GetLSCard("site"));
            scn.MoveCardsToLocation(hoth, storm, isd);
            scn.BoardAsPilot(isd, scn.GetDSCard("piett"));
            scn.MoveCardsToLocation(scn.GetLSCard("site"), gun);
            assertTrue(Filters.and(com.gempukku.swccgo.common.Icon.HOTH, Filters.cannon).accepts(scn.game(), gun));
            scn.LSActivateForceCheat(5);
            scn.LSStartBattleAndSkipToWeaponsSegment(hoth);
            assertEquals(own, scn.LSCardActionAvailable(storm, "Cancel game text"));
        }
    }
}
