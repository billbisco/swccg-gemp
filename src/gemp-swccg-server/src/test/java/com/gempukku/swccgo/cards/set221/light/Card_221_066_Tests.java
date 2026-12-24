package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_066_Tests {
    /** He Is The Chosen One and the cards it deploys at the start of the game. */
    private static final StartingSetup HE_IS_THE_CHOSEN_ONE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("chosenOne", "208_25"); // He Is The Chosen One
                put("pyre", "217_34"); // Endor: Anakin's Funeral Pyre
                put("village", "208_23"); // Endor: Ewok Village
                put("conflict", "9_34"); // I Feel The Conflict
                put("prophecy", "208_14"); // Prophecy Of The Force
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 12 && !scn.AwaitingDSActivatePhaseActions(); ++i) {
                if (scn.LSDecisionAvailable("On which side"))
                    scn.LSChoose("Left");
                else
                    scn.PassResponses();
            }
        }
    };

    private static final StartingSetup ANAKIN_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("anakin", "9_48"); // Anakin Skywalker, not [Set 13]
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario(StartingSetup lightSideStart) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("destiny", "221_66"); // His Destiny
                    put("luke", "15_18"); // Young Skywalker
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("wedge", "15_16"); // Wedge
                }},
                new HashMap<>() {{
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                    put("emperor", "15_160"); // Emperor
                    put("guard", "15_161"); // Emperor's Royal Guard
                }},
                20, 20,
                lightSideStart, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                ANAKIN_OUTSIDE_DECK, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    private VirtualTableScenario GetPreparedScenario() {
        var scn = GetScenario(HE_IS_THE_CHOSEN_ONE);
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("destiny"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        return scn;
    }

    @Test
    public void HisDestinyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario(HE_IS_THE_CHOSEN_ONE);
        var card = scn.GetLSCard("destiny").getBlueprint();
        assertEquals("His Destiny", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HisDestinyDeploysOnTableOnlyWithHeIsTheChosenOne() {
        var without = GetScenario(StartingSetup.DefaultLSGroundLocation);
        without.StartGame();
        without.MoveCardsToLSHand(without.GetLSCard("destiny"));
        without.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(without.LSCardPlayAvailable(without.GetLSCard("destiny")));

        var scn = GetScenario(HE_IS_THE_CHOSEN_ONE);
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("destiny"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("destiny"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("destiny"));
    }

    /** Wedge and Old Ben Kenobi battle the Guard at the Cantina without battle destiny; Light Side wins. */
    private void WinBattle(VirtualTableScenario scn) {
        var cantina = scn.GetDSCard("cantina");
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("wedge"), scn.GetLSCard("ben"), scn.GetDSCard("guard"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(cantina);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.LSChooseNo();
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("destiny"))); ++i) {
            if (scn.DSDecisionAvailable("Choose Force to lose or a card from battle to forfeit"))
                scn.DSChooseCard(scn.GetDSCard("guard"));
            else if (scn.AwaitingDSForceLossPayment())
                scn.DSPayForceLossFromReserveDeck();
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void HisDestinyTakesOneOfTopTwoCardsIntoHandAfterWinningBattle() {
        var scn = GetPreparedScenario();
        var first = scn.GetLSFiller(1);
        var second = scn.GetLSCard("luke");
        WinBattle(scn);
        scn.MoveCardsToTopOfLSReserveDeck(first);
        scn.MoveCardsToTopOfLSReserveDeck(second);
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSUseCardAction(scn.GetLSCard("destiny"));
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(first);
        scn.PassAllResponses();
        assertInHand(first);
        assertInZone(Zone.RESERVE_DECK, second);
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
    }

    @Test
    public void HisDestinyRelocatesLukeToProphecysBattlegroundOncePerGameDuringYourMovePhase() {
        var scn = GetPreparedScenario();
        //test1: not while Prophecy is at a site that is no battleground
        //test2: not outside your move phase
        //test3: Luke is relocated for no Force
        //test4: once per game
        var destiny = scn.GetLSCard("destiny");
        var luke = scn.GetLSCard("luke");
        var cantina = scn.GetDSCard("cantina");
        var market = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(market, luke);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("pyre"));
        scn.AttachCardsTo(cantina, scn.GetLSCard("prophecy"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(destiny, "Relocate Luke")); //test2
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(destiny, "Relocate Luke");
        scn.PassAllResponses();
        assertAtLocation(cantina, luke); //test3
        assertEquals(force, scn.GetLSForcePileCount()); //test3
        scn.MoveCardsToLocation(market, luke);
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(destiny, "Relocate Luke")); //test4
    }

    @Test
    public void HisDestinyDoesNotRelocateLukeToSiteThatIsNoBattleground() {
        var scn = GetPreparedScenario();
        var operations = scn.GetLSCard("prophecy").getAttachedTo();
        assertEquals(scn.GetLSCard("pyre"), operations);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("destiny"), "Relocate Luke"));
    }

    /** Luke is about to be forfeited in a battle against Vader and the Emperor at the Cantina. */
    private void ForfeitLuke(VirtualTableScenario scn) {
        var cantina = scn.GetDSCard("cantina");
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("emperor"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(cantina);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("Choose Force to lose or a card from battle to forfeit"); ++i) {
            if (scn.DSDecisionAvailable("battle destiny?"))
                scn.DSChooseNo();
            else if (scn.LSDecisionAvailable("battle destiny?"))
                scn.LSChooseNo();
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 6 && scn.DSDecisionAvailable("optional"); ++i)
            scn.DSPass();
    }

    @Test
    public void HisDestinyPlaysAnakinSkywalkerFromOutsideDeckForOneForceWithoutForceLoss() {
        var scn = GetScenario(StartingSetup.DefaultLSGroundLocation); // the Objective would subtract from the crossover attempt
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("destiny"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        //test1: you lose 1 Force
        //test2: Anakin Skywalker takes effect: Luke stays, the Emperor is lost
        //test3: it does not make opponent lose Force
        var destiny = scn.GetLSCard("destiny");
        ForfeitLuke(scn);
        assertTrue(scn.LSCardActionAvailable(destiny, "Play Anakin Skywalker"));
        int dark = scn.GetDSLostPileCount();
        scn.LSUseCardAction(destiny, "Play Anakin Skywalker");
        scn.PassAllResponsesUntil("Choose Force to lose");
        int lost = scn.GetLSLostPileCount();
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetLSLostPileCount()); //test1
        while (scn.GetLSReserveDeckCount() > 0)
            scn.MoveCardsToTopOfLSUsedPile(scn.GetTopOfLSReserveDeck());
        scn.PrepareLSDestiny(7);
        scn.LSChooseCard(scn.GetLSCard("anakin"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke")); //test2
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("emperor")); //test2
        assertFalse(scn.AwaitingDSForceLossPayment()); //test3
        assertEquals(dark + 1, scn.GetDSLostPileCount()); //test3: only the Emperor
    }
}
