package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** We'll Handle This / Duel Of The Fates */
public class Card_13_046_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "13_46"); // We'll Handle This
                put("core", "13_32"); // Naboo: Theed Palace Generator Core
                put("generator", "13_31"); // Naboo: Theed Palace Generator
                put("inner", "13_24"); // Inner Strength
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSExpectDecision("On which side");
            scn.LSChoose("Left");
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("vader", "1_168"); // Darth Vader
                    put("rodian", "2_104"); // Rodian
                    put("hit", "106_16"); // Stormtrooper Cadet
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                }},
                20, 20,
                OBJECTIVE, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WellHandleThisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("We'll Handle This", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Qui-Gon and Maul at the Generator; Maul makes the Objective flip. */
    private VirtualTableScenario GetDuelScenario(int light1, int light2, int dark1, int dark2) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("generator"), scn.GetLSCard("quigon"), scn.GetDSCard("maul"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        scn.PrepareLSDestiny(light2);
        scn.PrepareLSDestiny(light1);
        scn.PrepareDSDestiny(dark2);
        scn.PrepareDSDestiny(dark1);
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Initiate lightsaber combat");
        scn.LSChooseCard(scn.GetLSCard("quigon"));
        scn.LSChooseCard(scn.GetDSCard("maul"));
        // more than 20 responses in the combat
        for (int i = 0; i < 4; ++i)
            scn.PassAllResponses();
        return scn;
    }

    @Test
    public void WellHandleThisDeploysItsCards() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("core"), scn.GetLSCard("generator"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("inner"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void WellHandleThisStopsOpponentsForceDrainsWhereOpponentHasDarkJedi() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSCard("core"), scn.GetDSFiller(2));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetLSCard("objective").isFlipped());
        assertFalse(scn.DSForceDrainAvailable(scn.GetDSCard("bay")));
        assertTrue(scn.DSForceDrainAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.DSForceDrainAvailable(scn.GetLSCard("core")));
    }

    @Test
    public void WellHandleThisForceDrainsAtNabooSitesWithJediMayNotBeCanceled() {
        //test1: Qui-Gon at a Naboo site
        //test2: Luke at a Naboo site
        //test3: Qui-Gon at a site that is not on Naboo
        for (int test = 1; test <= 3; ++test) {
            var scn = GetScenario();
            scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
            var site = test == 3 ? scn.GetDSCard("bay") : scn.GetLSCard("core");
            scn.MoveCardsToLocation(site, scn.GetLSCard(test == 2 ? "luke" : "quigon"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(site);
            assertEquals(test != 1, com.gempukku.swccgo.cards.GameConditions.canCancelForceDrain(scn.game(), scn.GetDSCard("hit")));
        }
    }

    @Test
    public void WellHandleThisMakesCharacterPresentWithJediAtTheedPalaceSiteLostOncePerControlPhase() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var rodian = scn.GetDSCard("rodian");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("core"), scn.GetLSCard("quigon"), rodian, scn.GetDSFiller(1));
        // with a Rebel who is no Jedi, and with a Jedi elsewhere
        scn.MoveCardsToLocation(scn.GetLSCard("generator"), scn.GetLSCard("luke"), scn.GetDSFiller(2));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(objective, "Target character");
        assertTrue(scn.LSHasCardChoicesAvailable(rodian, scn.GetDSFiller(1)));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSFiller(2)));
        scn.LSChooseCard(rodian);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, rodian);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective));
    }

    @Test
    public void WellHandleThisTargetsNobodyAwayFromTheedPalace() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetLSCard("quigon"), scn.GetDSCard("rodian"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("objective")));
    }

    @Test
    public void WellHandleThisFlipsWhileDarkJediIsPresentAtInteriorNabooBattlegroundSite() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("maul"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(objective.isFlipped());
        scn.MoveCardsToLocation(scn.GetLSCard("generator"), scn.GetDSCard("maul"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());
        // Dark may drain where it has a Dark Jedi while this side is up
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(scn.GetLSCard("generator")));

        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("maul"));
        int lostPile = scn.GetLSLostPileCount();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertFalse(objective.isFlipped());
        assertEquals(lostPile - 1, scn.GetLSLostPileCount());
    }

    @Test
    public void DuelOfTheFatesStopsYourForceDrainsAndBattlesWhereYouHaveJedi() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("generator"), scn.GetDSCard("maul"));
        scn.MoveCardsToLocation(scn.GetLSCard("core"), scn.GetLSCard("quigon"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        assertFalse(scn.LSForceDrainAvailable(scn.GetLSCard("core")));
        assertTrue(scn.LSForceDrainAvailable(scn.GetDSCard("bay")));
        scn.MoveCardsToLocation(scn.GetLSCard("core"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSFiller(2));
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(scn.GetLSCard("core")));
        assertTrue(scn.LSCanInitiateBattle(scn.GetDSCard("bay")));
    }

    @Test
    public void DuelOfTheFatesLoserByLessThanFiveLosesTwoForce() {
        var scn = GetDuelScenario(4, 4, 2, 2);
        int reserve = scn.GetDSReserveDeckCount();
        int lost = scn.GetDSLostPileCount();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertEquals(reserve - 2, scn.GetDSReserveDeckCount());
        assertAtLocation(scn.GetLSCard("generator"), scn.GetDSCard("maul"), scn.GetLSCard("quigon"));
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("objective")));
    }

    @Test
    public void DuelOfTheFatesLoserByFiveLosesForceFromReserveDeckAndCharacter() {
        var scn = GetDuelScenario(5, 4, 2, 2);
        int reserve = scn.GetDSReserveDeckCount();
        assertEquals(1, scn.DSGetCardChoices().size());
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(reserve - 2, scn.GetDSReserveDeckCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("maul"));
        assertEquals(3, scn.GetDSLostPileCount());
        assertAtLocation(scn.GetLSCard("generator"), scn.GetLSCard("quigon"));
    }

    @Test
    public void DuelOfTheFatesLightMayLoseTheCombat() {
        var scn = GetDuelScenario(1, 1, 4, 4);
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("quigon"));
        assertEquals(3, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetLSCard("generator"), scn.GetDSCard("maul"));
    }

    @Test
    public void DuelOfTheFatesTieHasNoLoser() {
        var scn = GetDuelScenario(3, 3, 2, 4);
        assertEquals(0, scn.GetDSLostPileCount());
        assertEquals(0, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetLSCard("generator"), scn.GetDSCard("maul"), scn.GetLSCard("quigon"));
    }

    @Test
    public void DuelOfTheFatesNeedsJediWithDarkJediInYourMovePhase() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("generator"), scn.GetDSCard("maul"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetLSCard("quigon"), scn.GetDSCard("rodian"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(objective.isFlipped());
        assertFalse(scn.LSCardActionAvailable(objective));
    }
}
