package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.TableStepper.assertTextState;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The Hidden Path / Gather Allies And Train: 226_28o (as released, December 2025), 226_28o1 (PC-E1, 27 December 2025)
 * and the current 226_28 (PC-E2, March 2026).
 */
public class Card_226_028_TextStates_Tests {
    private static final String[] ALL = {"226_28o", "226_28o1", "226_28"};

    private static StartingSetup objective(String id) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", id);
                    put("village", "226_21"); // Mapuzo: Mining Village
                    put("safehouse", "226_22"); // Mapuzo: Safehouse
                    put("corridor", "226_23"); // Mapuzo: Underground Corridor
                    put("fallenOrder", "226_14"); // Fallen Order
                    put("kelleran", "226_18"); // Kelleran Beq (Jedi survivor)
                    put("quinlan", "226_26"); // Quinlan Vos (Jedi survivor)
                    put("obiExile", "226_24"); // Obi-Wan Kenobi, Jedi In Exile
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 10 && !scn.AwaitingDSActivatePhaseActions(); ++i)
                    scn.LSChoose("Left");
            }
        };
    }

    private VirtualTableScenario Start(String id) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("hangar", "226_16"); // Jabiim: Starship Hangar
                    put("operations", "226_15"); // Jabiim: Path Operations Center
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("tibrin", "6_87"); // Tibrin
                    put("anakin", "15_2"); // Anakin Skywalker, ability 4
                    put("lukesSaber", "9_90"); // Luke's Lightsaber
                    put("luke", "1_19"); // Luke Skywalker
                    put("jediSaber", "1_155"); // Jedi Lightsaber (non-unique)
                    put("council", "12_76"); // cancels Force drain bonuses of non-unique lightsabers
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("levitation", "5_160"); // Weapon Levitation
                }},
                20, 20, objective(id), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        scn.MoveOutOfPlay(scn.GetLSCard("fallenOrder")); // it changes the cost, movement and game text of Jedi survivors
        return scn;
    }

    /** Two Jedi survivors at Tatooine sites, so that the Objective flips. */
    private VirtualTableScenario StartFlipped(String id) {
        var scn = Start(id);
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("kelleran"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quinlan"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(id, scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    /** Ends the turn(s) up to Light Side's next turn; Dark Side pays any Force loss from Reserve Deck. */
    private void SkipToLSTurn(VirtualTableScenario scn, Phase phase) {
        do {
            scn.SkipToPhase(Phase.DRAW);
            scn.PassDrawActions();
            scn.PassAllResponses();
            if (scn.AwaitingDSForceLossPayment())
                scn.DSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
        } while (!scn.GetCurrentPlayer().equals(scn.LS));
        scn.SkipToPhase(phase);
    }

    @Test
    public void TheHiddenPathTextStatesAreCorrect() {
        var library = new SwccgCardBlueprintLibrary();
        String[][] texts = {
                {"226_28o", "Deploy Mining Village, Safehouse, Underground Corridor, and Fallen Order. For remainder of game, you may not deploy <> locations or Jedi (except Jedi survivors). Once per turn, may [download] a Jabiim site or a battleground (except a Kamino, Tatooine, or [Reflections III] location). While this side up, you may not play Nabrun Leids. Your Force drains at Mapuzo sites are -1. Once per turn, may [download] a holocron. Flip this card if Jedi occupy two non-Mapuzo sites."},
                {"226_28o_BACK", "While this side up, if your holocron is about to leave table, place it in Used Pile. Your lightsaber Force drain bonuses may not be canceled. Opponent's total battle destiny where they have a character of ability > 4 is -1. During your move phase, may relocate a Jedi between a Jabiim site and a battleground site as a regular move for free. At the end of your turn, opponent loses 1 Force. Flip this card if you do not occupy two sites with Jedi."},
                {"226_28o1", "Deploy Mining Village, Safehouse, Underground Corridor, and Fallen Order. For remainder of game, you may not deploy <> locations or Jedi (except Jedi survivors). Weapon Levitation may not steal weapons. Once per turn, may [download] a Jabiim location. While this side up, you may not play Nabrun Leids. Your Force drains at Mapuzo sites are -1. Once per turn, may [download] a holocron. Flip this card if Jedi occupy two non-Mapuzo sites."},
                {"226_28o1_BACK", "While this side up, Jedi survivors are deploy -1. If your holocron is about to leave table, place it in Used Pile. Opponent's total battle destiny where they have a character of ability > 4 is -1. During your move phase, may use 2 Force to relocate a Jedi between a Jabiim site and a battleground site as a regular move. At the end of your turn, if Jedi occupy two battleground sites, opponent loses 1 Force. Flip this card if Jedi do not occupy two sites."}};
        for (String[] row : texts) {
            var card = library.getSwccgoCardBlueprint(row[0]);
            boolean back = row[0].endsWith("_BACK");
            boolean first = !row[0].startsWith("226_28o1");
            assertEquals(row[1], card.getGameText());
            assertEquals(back ? "Gather Allies And Train" : "The Hidden Path", card.getTitle());
            assertTrue(card.getCardTypes().contains(CardType.OBJECTIVE));
            assertEquals(back ? 7 : 0, card.getDestiny(), VirtualTableScenario.epsilon);
            assertTextState(card, back ? "226_28_BACK" : "226_28", first ? "Printed" : "PC-E1",
                    first ? LocalDate.of(2025, 12, 4) : LocalDate.of(2025, 12, 27), first ? LocalDate.of(2025, 12, 27) : LocalDate.of(2026, 3, 9));
        }
    }

    @Test
    public void TheHiddenPathOldTextsLetYouDeployAnakin() {
        for (String id : ALL) {
            var scn = Start(id);
            scn.MoveCardsToLSHand(scn.GetLSCard("anakin"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(8);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, !id.equals("226_28"), scn.LSDeployAvailable(scn.GetLSCard("anakin")));
        }
    }

    @Test
    public void TheHiddenPathFirstTextDeploysABattlegroundToo() {
        for (String id : ALL) {
            var scn = Start(id);
            boolean first = id.equals("226_28o");
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("hangar"), scn.GetLSCard("tibrin"), scn.GetLSCard("cantina"));
            scn.LSUseCardAction(scn.GetLSCard("objective"), first ? "Deploy location" : "Deploy a Jabiim location");
            assertTrue(id, mayChoose(scn, scn.LS, scn.GetLSCard("hangar")));
            assertEquals(id, first, mayChoose(scn, scn.LS, scn.GetLSCard("tibrin")));
            assertFalse(id, mayChoose(scn, scn.LS, scn.GetLSCard("cantina"))); // a Tatooine location
        }
    }

    /** Dark Side battles Luke, armed with his lightsaber; may Weapon Levitation be played for its 'steal' text? */
    private boolean MayStealWeapon(String id) {
        var scn = Start(id);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("levitation"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("lukesSaber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("BATTLE_INITIATED");
        scn.LSPass();
        return scn.DSCardPlayAvailable(scn.GetDSCard("levitation"));
    }

    @Test
    public void TheHiddenPathFirstTextDoesNotStopWeaponLevitation() {
        assertTrue(MayStealWeapon("226_28o"));
        assertFalse(MayStealWeapon("226_28o1"));
        assertFalse(MayStealWeapon("226_28"));
    }

    @Test
    public void GatherAlliesAndTrainFirstTextDoesNotReduceDeployCost() {
        for (String id : ALL) {
            var scn = StartFlipped(id);
            scn.MoveCardsToLSHand(scn.GetLSCard("obiExile"));
            assertEquals(id, id.equals("226_28o") ? 8 : 7, scn.GetDeployCost(scn.GetLSCard("obiExile")));
        }
    }

    @Test
    public void GatherAlliesAndTrainFirstTextRelocatesForFree() {
        for (String id : ALL) {
            var scn = StartFlipped(id);
            var hangar = scn.GetLSCard("hangar");
            var kelleran = scn.GetLSCard("kelleran");
            scn.MoveLocationToTable(hangar);
            SkipToLSTurn(scn, Phase.BATTLE);
            scn.EnsureLSForcePile(3);
            scn.SkipToPhase(Phase.MOVE);
            int force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(scn.GetLSCard("objective"), "Relocate");
            scn.LSChooseCard(kelleran);
            if (scn.LSHasCardChoiceAvailable(hangar))
                scn.LSChooseCard(hangar);
            scn.PassAllResponses();
            assertAtLocation(hangar, kelleran);
            assertEquals(id, id.equals("226_28o") ? 0 : 2, force - scn.GetLSForcePileCount());
        }
    }

    /** Dark Side's Force loss at the end of {Dark Side's turn, Light Side's turn} with these sites occupied by the two Jedi. */
    private int[] LossAtEndOfTurns(String id, boolean twoBattlegrounds) {
        var scn = StartFlipped(id);
        if (!twoBattlegrounds) { // Path Operations Center has no Dark Side icon: two sites with Jedi, one battleground site
            scn.MoveLocationToTable(scn.GetLSCard("operations"));
            scn.MoveCardsToLocation(scn.GetLSCard("operations"), scn.GetLSCard("kelleran"));
        }
        int[] loss = new int[2];
        for (int turn = 0; turn < 2; ++turn) {
            scn.SkipToPhase(Phase.DRAW);
            scn.PassDrawActions();
            for (int i = 0; i < 10 && scn.GetCurrentPhase() != Phase.ACTIVATE; ++i) {
                if (scn.AwaitingDSForceLossPayment()) {
                    loss[turn]++;
                    scn.DSPayForceLossFromReserveDeck();
                }
                else scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        return loss;
    }

    @Test
    public void GatherAlliesAndTrainOldTextsMakeOpponentLoseForceAtTheEndOfYourTurn() {
        for (String id : ALL) {
            int[] loss = LossAtEndOfTurns(id, true);
            boolean current = id.equals("226_28");
            assertEquals(id, current ? 1 : 0, loss[0]);
            assertEquals(id, current ? 0 : 1, loss[1]);
        }
    }

    @Test
    public void GatherAlliesAndTrainFirstTextNeedsNoBattlegroundSites() {
        assertEquals(1, LossAtEndOfTurns("226_28o", false)[1]);
        assertEquals(0, LossAtEndOfTurns("226_28o1", false)[1]);
    }

    @Test
    public void GatherAlliesAndTrainOldTextsStayFlippedWithAMapuzoSite() {
        for (String id : ALL) {
            var scn = StartFlipped(id);
            scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetLSCard("kelleran"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, !id.equals("226_28"), scn.GetLSCard("objective").isFlipped());
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("kelleran"));
            scn.SkipToPhase(Phase.BATTLE);
            assertFalse(id, scn.GetLSCard("objective").isFlipped());
        }
    }

    // PlayedClauses
    /** A Jedi survivor's Force drain at the Cantina with a non-unique lightsaber, while Jedi Council Chamber is on table. */
    private int DrainWithLightsaber(String id) {
        var scn = StartFlipped(id);
        var cantina = scn.GetLSCard("cantina");
        var saber = scn.GetLSCard("jediSaber");
        scn.MoveLocationToTable(scn.GetLSCard("council"));
        scn.AttachCardsTo(scn.GetLSCard("kelleran"), saber);
        SkipToLSTurn(scn, Phase.CONTROL);
        scn.LSForceDrainAt(cantina);
        int without = scn.GetForceDrainTotal();
        for (int i = 0; i < 6 && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(saber)); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(saber);
        scn.PassAllResponses();
        return scn.GetForceDrainTotal() - without;
    }

    @Test
    public void GatherAlliesAndTrainFirstTextKeepsLightsaberForceDrainBonuses() {
        // each text's Force drain has the same other changes
        assertEquals(1, DrainWithLightsaber("226_28o") - DrainWithLightsaber("226_28o1"));
    }
}
