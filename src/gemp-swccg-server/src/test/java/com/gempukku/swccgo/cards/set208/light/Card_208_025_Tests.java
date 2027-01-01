package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_025_Tests {
    private static final StartingSetup LS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "208_25");
                put("pyre", "217_34"); // Endor: Anakin's Funeral Pyre
                put("prophecy", "208_14"); // Prophecy Of The Force
                put("village", "8_73"); // Endor: Ewok Village
                put("conflict", "9_34"); // I Feel The Conflict
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChoose("Left");
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("yoda", "4_2");
                    put("obiwanI", "13_33"); // Obi-Wan Kenobi, Jedi Knight ([Episode I])
                    put("kiAdi", "12_10"); // Ki-Adi-Mundi ([Episode I] Jedi)
                    put("poe", "204_8"); // Poe Dameron ([Episode VII])
                    put("threepio", "11_13");
                    put("farm", "205_6"); // Tatooine: Lars' Moisture Farm ([Episode I])
                    put("espa", "11_43"); // Tatooine: Mos Espa ([Episode I])
                    put("jakku", "204_26"); // Jakku ([Episode VII])
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("walkway", "213_56"); // Death Star II: Chasm Walkway
                    put("trooper1", "1_28");
                    put("han", "1_11");
                    put("card1", "1_72");
                    put("card2", "1_143");
                    put("card3", "1_146");
                }},
                new HashMap<>() {{
                    put("core", "1_283"); // Death Star: Central Core
                    put("bay", "9_145"); // Death Star II: Docking Bay
                    put("throne", "9_147"); // Death Star II: Throne Room
                    put("power", "9_123"); // Emperor's Power
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("filler1", "1_308");
                    put("filler2", "1_304");
                }},
                30, 30, LS_START, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private VirtualTableScenario StartFlipped() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void HeIsTheChosenOneStatsAreCorrect() {
        /**
         * Title: He Is The Chosen One / He Will Bring Balance
         * Side: Light
         * Type: Objective
         * Destiny: 0 / 7
         * Icons: Virtual Set 8
         * Set: Virtual Set 8
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();
        assertEquals("He Is The Chosen One", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HeIsTheChosenOneDeploysItsFourCards() {
        var scn = Start();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("pyre"), scn.GetLSCard("village"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("pyre"), scn.GetLSCard("prophecy")));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("conflict"));
    }

    @Test
    public void HeIsTheChosenOneLimitsEpisodeIAndEpisodeVIICharactersAndLocations() {
        //test1: [Episode I] and [Episode VII] characters and locations may not deploy
        //test2: Obi-Wan, Yoda and Lars' Moisture Farm may, and so may cards with neither icon
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLSHand(scn.GetLSCard("kiAdi"), scn.GetLSCard("poe"), scn.GetLSCard("threepio"), scn.GetLSCard("espa"),
                scn.GetLSCard("jakku"), scn.GetLSCard("obiwanI"), scn.GetLSCard("farm"), scn.GetLSCard("han"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(15);
        scn.SkipToPhase(Phase.DEPLOY);
        for (String name : List.of("kiAdi", "poe", "threepio", "espa", "jakku"))
            assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard(name))); //test1
        for (String name : List.of("obiwanI", "farm", "han"))
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard(name))); //test2
    }

    private int CostToDeployHanWithEmperorsPower(boolean battleground) {
        var scn = Start();
        var site = battleground ? scn.GetLSCard("walkway") : scn.GetDSCard("bay");
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard("emperor"));
        scn.AttachCardsTo(scn.GetDSCard("throne"), scn.GetDSCard("power"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("han"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("han"));
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetLSCard("han"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void HeIsTheChosenOneStopsEmperorsPowerDeployCostAtBattlegroundsOnly() {
        assertEquals(5, CostToDeployHanWithEmperorsPower(false));
        assertEquals(3, CostToDeployHanWithEmperorsPower(true));
    }

    @Test
    public void HeIsTheChosenOneLetsYouInitiateBattlesForFreeThisSideUp() {
        //test1: free for you while this side up
        //test2: not free for opponent
        //test3: not free on the other side
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("trooper1"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSInitiateBattle(scn.GetLSCard("dunes"));
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
        scn.PassAllResponses();
        scn.SkipToLSTurn();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("trooper1"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.BATTLE);
        force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("dunes"), "Initiate battle for free");
        assertEquals(force, scn.GetLSForcePileCount()); //test1
    }

    @Test
    public void HeWillBringBalanceDoesNotMakeBattlesFree() {
        var scn = StartFlipped();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("dunes"), "for free"));
        scn.LSInitiateBattle(scn.GetLSCard("dunes"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void HeIsTheChosenOneFlipsForLukeOrJediAtBattlegroundSite() {
        //test1: Luke at a non-battleground site or Han at a battleground site: no flip
        //test2: Luke at a battleground site: flips
        //test3: a Jedi there instead of Luke keeps it flipped; without either it flips back
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.MoveCardsToLocation(scn.GetDSCard("core"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(objective.isFlipped()); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped()); //test2
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("yoda"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(objective.isFlipped()); //test3
        scn.MoveCardsToLSHand(scn.GetLSCard("yoda"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void HeIsTheChosenOneOpponentsHighAbilityCharacterStopsFlipAndFlipsBack() {
        //test1: ability > 4 at a battleground site, even another one, stops the flip
        //test2: an ability 1 character does not; test3: and a high-ability one flips it back
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(objective.isFlipped()); //test1
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped()); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(objective.isFlipped()); //test3
    }

    @Test
    public void HeWillBringBalancePeeksAtUpToAsManyCardsAsBattlegroundsYouOccupy() {
        //test1: X = 2 battlegrounds; you may choose 1 or 2
        //test2: choosing 1 shows only the top card; it goes to hand
        var scn = StartFlipped();
        var objective = scn.GetLSCard("objective");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("card1"), scn.GetLSCard("card2"), scn.GetLSCard("card3"));
        int hand = scn.GetLSHandCount();
        scn.LSUseCardAction(objective, "Peek");
        assertEquals(1, scn.LSGetChoiceMin()); //test1
        assertEquals(2, scn.LSGetChoiceMax());
        scn.LSDecided(1);
        assertTrue(LSMayChoose(scn, "card3")); //test2
        assertFalse(LSMayChoose(scn, "card2"));
        scn.LSChooseCard(scn.GetLSCard("card3"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("card3"));
        assertEquals(hand + 1, scn.GetLSHandCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective, "Peek"));
    }

    @Test
    public void HeWillBringBalanceMayPeekAtAllXCards() {
        var scn = StartFlipped();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("card1"), scn.GetLSCard("card2"), scn.GetLSCard("card3"));
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Peek");
        scn.LSDecided(2);
        assertTrue(LSMayChoose(scn, "card3"));
        assertTrue(LSMayChoose(scn, "card2"));
        assertFalse(LSMayChoose(scn, "card1"));
    }

    @Test
    public void HeWillBringBalanceRetrievesAnyCardDuringYourDrawPhase() {
        //test1: any one card from the Lost Pile, not only the top one
        //test2: opponent declines: it is retrieved; test3: once per turn
        var scn = StartFlipped();
        var objective = scn.GetLSCard("objective");
        scn.MoveCardsToDSHand(scn.GetDSCard("filler1"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(objective, "Retrieve"));
        scn.SkipToPhase(Phase.DRAW);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("card1"), scn.GetLSCard("card2"));
        scn.LSUseCardAction(objective, "Retrieve");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "card1")); //test1
        assertTrue(LSMayChoose(scn, "card2"));
        scn.LSChooseCard(scn.GetLSCard("card1"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Do you want to stack a card from hand");
        scn.DSChooseNo();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card1")); //test2
        assertInHand(scn.GetDSCard("filler1"));
        scn.PassAllResponses();
        if (scn.AwaitingDSDrawPhaseActions()) scn.DSPass();
        assertTrue(scn.AwaitingLSDrawPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, "Retrieve")); //test3
    }

    @Test
    public void HeWillBringBalanceOpponentMayStackCardFromHandToPlaceRetrievedCardOutOfPlay() {
        var scn = StartFlipped();
        scn.MoveCardsToDSHand(scn.GetDSCard("filler1"), scn.GetDSCard("filler2"));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("card1"), scn.GetLSCard("card2"));
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Retrieve");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("card1"));
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.DSChooseCard(scn.GetDSCard("filler2"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("conflict"), scn.GetDSCard("filler2")));
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetDSCard("filler2"));
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("card1"));
        assertInHand(scn.GetDSCard("filler1"));
    }

    private VirtualTableScenario WinBattle(String winner, boolean flipped) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        var site = flipped ? scn.GetLSCard("dunes") : scn.GetDSCard("core");
        scn.MoveCardsToLocation(site, scn.GetLSCard(winner), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertEquals(flipped, scn.GetLSCard("objective").isFlipped());
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        return scn;
    }

    @Test
    public void HeIsTheChosenOneMayRecirculateWhenLukeWinsBattle() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = WinBattle("luke", flipped);
            var objective = scn.GetLSCard("objective");
            PassUntil(scn, VirtualTableScenario.LS, objective, "Re-circulate");
            scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("card1"));
            scn.LSUseCardAction(objective, "Re-circulate");
            assertEquals(0, scn.GetLSUsedPileCount());
            assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("card1"));
        }
    }

    @Test
    public void HeIsTheChosenOneDoesNotRecirculateWhenAnotherCharacterWinsBattle() {
        var scn = WinBattle("han", false);
        var objective = scn.GetLSCard("objective");
        for (int i = 0; i < 30 && scn.IsActiveBattle(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, objective, "Re-circulate"));
            Step(scn);
        }
        assertFalse(scn.IsActiveBattle());
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
