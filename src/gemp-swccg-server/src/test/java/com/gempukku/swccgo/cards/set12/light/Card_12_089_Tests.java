package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** The Hyperdrive Generator's Gone / We'll Need A New One */
public class Card_12_089_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "12_89"); // The Hyperdrive Generator's Gone
                put("junkyard", "12_87"); // Tatooine: Watto's Junkyard
                put("outskirts", "11_42"); // Tatooine: City Outskirts
                put("credits", "12_42"); // Credits Will Do Fine
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            while (scn.LSDecisionAvailable("On which side") || scn.LSDecisionAvailable("Choose")) {
                if (scn.LSDecisionAvailable("On which side"))
                    scn.LSChoose("Left");
                else
                    scn.LSChooseCard(scn.GetDSStartingLocation());
            }
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("boshek", "1_4"); // BoShek
                    put("saurin", "2_20"); // Saurin
                    put("liana", "12_11"); // Liana Merian
                    put("tendau", "12_32"); // Tendau Bendon
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("royal", "12_91"); // Queen's Royal Starship
                    put("xwing", "1_146"); // X-wing
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                    put("kessel", "1_126"); // Kessel
                    put("coruscant", "12_73"); // Coruscant
                    put("tatooine", "1_127"); // Tatooine
                    put("goo", "7_62"); // Goo Nee Tay
                    put("lost1", "1_19"); // Luke Skywalker
                    put("lost2", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("bhbm", "9_151"); // Bring Him Before Me
                    put("destiny", "9_134"); // Your Destiny
                    put("boba", "5_91"); // Boba Fett
                    put("lott", "12_110"); // Lott Dod
                    put("vader", "1_168"); // Darth Vader
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                }},
                20, 20,
                OBJECTIVE, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheHyperdriveGeneratorsGoneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("The Hyperdrive Generator's Gone", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Light Side choice from a card pile, and may it be chosen? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    /** Four cards beneath Credits Will Do Fine; Dark's first control phase. */
    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.StackCardsFaceDownOn(scn.GetLSCard("credits"), scn.GetLSFillerRange(17, 20));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    private VirtualTableScenario GetScenarioWithSide(boolean flipped) {
        if (flipped)
            return GetFlippedScenario();
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void TheHyperdriveGeneratorsGoneDeploysItsCards() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("junkyard"), scn.GetLSCard("outskirts"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("credits"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void TheHyperdriveGeneratorsGoneRestrictsCardsWithAbilityOnBothSidesAndSystemsUntilItFlips() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLSHand(scn.GetLSCard("boshek"), scn.GetLSCard("saurin"), scn.GetLSCard("liana"), scn.GetLSCard("quigon"),
                    scn.GetLSCard("obi"), scn.GetLSCard("royal"), scn.GetLSCard("xwing"), scn.GetLSCard("droid"),
                    scn.GetLSCard("kessel"), scn.GetLSFiller(1));
            scn.SkipToLSTurn();
            scn.LSActivateForceCheat(6);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(flipped, scn.GetLSCard("objective").isFlipped());

            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("boshek"))); // unique alien
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("liana"))); // Republic character
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("quigon"))); // [Episode I] Jedi
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("royal")));
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("droid"))); // no ability
            assertFalse(scn.LSDeployAvailable(scn.GetLSCard("saurin"))); // alien, not unique
            assertFalse(scn.LSDeployAvailable(scn.GetLSCard("obi"))); // Jedi without [Episode I]
            assertFalse(scn.LSDeployAvailable(scn.GetLSCard("xwing"))); // permanent pilot
            assertFalse(scn.LSDeployAvailable(scn.GetLSFiller(1)));
            assertEquals(flipped, scn.LSDeployAvailable(scn.GetLSCard("kessel")));
        }
    }

    @Test
    public void TheHyperdriveGeneratorsGoneSuspendsYourDestiny() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bhbm"));
            scn.AttachCardsTo(scn.GetDSCard("bhbm"), scn.GetDSCard("destiny"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(scn.GetDSCard("destiny").isSuspended());
        }
    }

    @Test
    public void TheHyperdriveGeneratorsGoneTakesCoruscantAndTatooineIntoHandOncePerGame() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var coruscant = scn.GetLSCard("coruscant");
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveCardsToBottomOfLSReserveDeck(coruscant, tatooine);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(objective, "Take Coruscant");
        assertTrue(LSMayChoose(scn, coruscant));
        assertTrue(LSMayChoose(scn, tatooine));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("kessel")));
        scn.LSChooseCards(coruscant, tatooine);
        scn.PassAllResponses();
        assertInHand(coruscant, tatooine);

        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective));
    }

    @Test
    public void TheHyperdriveGeneratorsGoneMakesMaulImmuneToAttritionUntilItFlips() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            scn.MoveCardsToLocation(scn.GetLSCard("junkyard"), scn.GetDSCard("maul"), scn.GetDSCard("vader"));
            assertEquals(!flipped, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("maul")) > 100
                    || scn.IsImmuneToAttrition(scn.GetDSCard("maul")));
            assertFalse(scn.IsImmuneToAttrition(scn.GetDSCard("vader")));
        }
    }

    @Test
    public void TheHyperdriveGeneratorsGoneFlipsWithFourCardsBeneathCreditsWillDoFine() {
        var scn = GetScenario();
        scn.StartGame();
        scn.StackCardsFaceDownOn(scn.GetLSCard("credits"), scn.GetLSFillerRange(1, 3));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetLSCard("objective").isFlipped());
        scn.StackCardsFaceDownOn(scn.GetLSCard("credits"), scn.GetLSFiller(4));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void WellNeedANewOneImprovesYourUniqueRepublicCharacters() {
        var scn = GetFlippedScenario();
        var liana = scn.GetLSCard("liana");
        var boshek = scn.GetLSCard("boshek");
        var lott = scn.GetDSCard("lott");
        scn.MoveCardsToLocation(scn.GetLSCard("outskirts"), liana, boshek, lott);
        assertEquals(1 + 1, scn.GetPower(liana));
        assertEquals(5 + 2, scn.GetForfeit(liana));
        assertEquals(2, scn.GetPower(boshek));
        assertEquals(3, scn.GetForfeit(boshek));
        // the opponent's Republic character
        assertEquals(1, scn.GetPower(lott));
        assertEquals(5, scn.GetForfeit(lott));
    }

    /** What Dark pays to deploy the character to the site, with Goo Nee Tay (characters of ability > 2 deploy +2) on table. */
    private int GetPaidDeployCost(boolean flipped, String name) {
        var scn = GetScenario();
        scn.StartGame();
        if (flipped)
            scn.StackCardsFaceDownOn(scn.GetLSCard("credits"), scn.GetLSFillerRange(17, 20));
        scn.MoveCardsToDSSideOfTable(scn.GetLSCard("goo"));
        scn.MoveCardsToDSHand(scn.GetDSCard(name));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(flipped, scn.GetLSCard("objective").isFlipped());
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(name), scn.GetLSCard("outskirts"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void WellNeedANewOneStopsModificationOfAliensDeployCostAndRaisesImperialsToTatooineSites() {
        // Boba Fett is an alien of ability 3 and prints deploy 5
        assertEquals(5 + 2, GetPaidDeployCost(false, "boba"));
        assertEquals(5, GetPaidDeployCost(true, "boba"));
        // Stormtrooper prints deploy 1
        assertEquals(1, GetPaidDeployCost(false, "filler-01"));
        assertEquals(1 + 1, GetPaidDeployCost(true, "filler-01"));
    }

    @Test
    public void WellNeedANewOneMayRetrieveOneForceForEachCompletedBattleDestinyDraw() {
        //test1: retrieved into hand
        //test2: declined
        for (boolean retrieve : new boolean[]{true, false}) {
            var scn = GetFlippedScenario();
            var objective = scn.GetLSCard("objective");
            var site = scn.GetLSCard("outskirts");
            scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetDSFiller(1));
            scn.MoveCardsToTopOfOwnLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(1);
            scn.LSInitiateBattle(site);
            scn.PassAllResponses();
            scn.PrepareLSDestiny(3);
            int lost = scn.GetLSLostPileCount();
            int hand = scn.GetLSHandCount();
            scn.PassWeaponsSegmentActions();
            while (!scn.LSDecisionAvailable("battle destiny?"))
                scn.PassResponses();
            scn.LSChooseYes();
            while (!(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(objective, "Retrieve 1 Force")))
                scn.PlayerPass(scn.GetDecidingPlayer());
            if (retrieve) {
                scn.LSUseCardAction(objective, "Retrieve 1 Force");
                scn.PassAllResponses();
                scn.LSExpectDecision("Choose where to retrieve");
                scn.LSChoose("Hand");
                // only once for this draw
                while (scn.GetCurrentDecision().getText().contains("Optional response")) {
                    assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(objective, "Retrieve 1 Force"));
                    scn.PlayerPass(scn.GetDecidingPlayer());
                }
            }
            scn.PassAllResponses();
            assertEquals(retrieve ? lost - 1 : lost, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void WellNeedANewOneActivatesUpToTwoForceInOpponentsControlPhaseWithQueensRoyalStarshipAtPlanetSystem() {
        for (boolean atSystem : new boolean[]{false, true}) {
            var scn = GetFlippedScenario();
            var objective = scn.GetLSCard("objective");
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            if (atSystem)
                scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("royal"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertFalse(scn.LSCardActionAvailable(objective, "Activate"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSPass();
            assertTrue(scn.AwaitingLSControlPhaseActions());
            assertEquals(atSystem, scn.LSCardActionAvailable(objective, "Activate up to 2 Force"));
            if (atSystem) {
                int force = scn.GetLSForcePileCount();
                scn.LSUseCardAction(objective, "Activate up to 2 Force");
                assertEquals(2, scn.LSGetChoiceMax());
                scn.LSDecided(2);
                scn.PassAllResponses();
                assertEquals(force + 2, scn.GetLSForcePileCount());
                scn.DSPass();
                assertFalse(scn.LSCardActionAvailable(objective, "Activate"));
            }
        }
    }

    private VirtualTableScenario GetSenatorScenario() {
        var scn = GetFlippedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("outskirts"), scn.GetLSCard("liana"));
        // occupied together with an opponent's character
        scn.MoveCardsToLocation(scn.GetLSCard("junkyard"), scn.GetLSCard("tendau"), scn.GetDSFiller(1));
        // occupied without a senator
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetLSCard("boshek"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void WellNeedANewOneMakesOpponentLoseForceForEachBattlegroundSiteOccupiedWithSenator() {
        var scn = GetSenatorScenario();
        var objective = scn.GetLSCard("objective");
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(objective, "lose 2 Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost + 2, scn.GetDSLostPileCount());
    }

    @Test
    public void WellNeedANewOneForceLossHappensAtEndOfControlPhaseIfNotUsed() {
        var scn = GetSenatorScenario();
        int lost = scn.GetDSLostPileCount();
        scn.PassControlActions();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
    }
}
