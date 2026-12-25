package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.step;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * He Is The Chosen One / He Will Bring Balance (Virtual Set 8): 208_25o (30 November 2017), 208_25o1 (errata of March 2021)
 * and 208_25o2 (12 December 2022 to 18 June 2023).
 */
public class Card_208_025_TextStates_Tests {
    private static final String FRONT_2017 = "Deploy Jedi Council Chamber (with Prophecy Of The Force there), Ewok Village, and I Feel The Conflict. For remainder of game, you may not deploy [Episode I] Jedi (except Yoda) or [Episode I] padawans. Luke may not be captured by Bring Him Before Me unless there are 2 or more cards stacked on Insignificant Rebellion during any move phase. While this side up, you may initiate battles for free. Flip this card if Luke (or a Jedi) at a battleground site and opponent has no characters of ability > 4 at battleground sites.";
    private static final String FRONT_2021 = "Deploy Jedi Council Chamber (with Prophecy Of The Force there), Ewok Village, and I Feel The Conflict. For remainder of game, you may not deploy [Episode I] or [Episode VII] characters or locations (except Obi-Wan and Yoda). Luke may not be captured by Bring Him Before Me unless there are two cards stacked on Insignificant Rebellion during any move phase. While this side up, you may initiate battles for free. Flip this card if Luke or a Jedi at a battleground site (unless an opponent's character of ability > 4 is).";
    private static final String FRONT_2022 = "Deploy Anakin's Funeral Pyre (with Prophecy Of The Force there), Ewok Village, and I Feel The Conflict. For remainder of game, you may not deploy [Episode I] or [Episode VII] characters or locations (except Obi-Wan, Yoda, and Lars' Moisture Farm). If Luke just won a battle, may re-circulate and shuffle Reserve Deck. Emperor's Power does not increase deploy costs at battlegrounds. While this side up, you may initiate battles for free. Flip this card if Luke or a Jedi at a battleground site (unless an opponent's character of ability > 4 is).";
    private static final String BACK = "While this side up, once during your control phase, may peek at up to X cards from the top of your Reserve Deck, where X = number of battlegrounds you occupy; take one into hand and shuffle your Reserve Deck. During your draw phase, may retrieve any one card; opponent may stack a card from hand on I Feel The Conflict to place that card out of play instead. Flip this card (unless Vader crossed over) if opponent's character of ability > 4 at a battleground site or you do not have Luke (or a Jedi) at a battleground site.";

    private static StartingSetup objective(String id) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>(Map.of("objective", id, "council", "12_76", "pyre", "217_34", "prophecy", "208_14", "village", "8_73", "conflict", "9_34"));
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 6 && scn.LSDecisionAvailable("On which side"); ++i)
                    scn.LSChoose("Left");
            }
        };
    }

    private static VirtualTableScenario game(String id, StartingSetup dark) {
        return start(new HashMap<>() {{
                    put("luke", "1_19");
                    put("yoda", "4_2");
                    put("obiwanI", "13_33"); // Obi-Wan Kenobi, Jedi Knight ([Episode I] Jedi)
                    put("kiAdi", "12_10"); // Ki-Adi-Mundi ([Episode I] Jedi)
                    put("poe", "204_8"); // [Episode VII]
                    put("threepio", "11_13"); // [Episode I], not a Jedi
                    put("farm", "205_6"); // Tatooine: Lars' Moisture Farm ([Episode I])
                    put("dunes", "1_130");
                    put("card1", "1_72");
                }}, new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("filler1", "1_308");
                    put("filler2", "1_304");
                }}, objective(id), dark);
    }

    private static final String[] OLDER = {"208_25o", "208_25o1", "208_25o2"};

    @Test
    public void HeIsTheChosenOneOlderTexts() {
        assertTextState("208_25o", FRONT_2017, "Printed", "2017-11-30", "2021-03-14");
        assertTextState("208_25o1", FRONT_2021, "PC-E1", "2021-03-14", "2022-12-12");
        assertTextState("208_25o2", FRONT_2022, "PC-E5", "2022-12-12", "2023-06-18");
        assertTextState("208_25o_BACK", BACK, "Printed", "2017-11-30", "2021-03-14");
        assertTextState("208_25o1_BACK", BACK, "PC-E1", "2021-03-14", "2022-12-12");
        assertTextState("208_25o2_BACK", BACK, "PC-E5", "2022-12-12", "2023-06-18");
    }

    @Test
    public void HeIsTheChosenOneBefore2022StartsWithJediCouncilChamber() {
        for (String id : OLDER) {
            var scn = game(id, StartingSetup.DefaultDSGroundLocation);
            assertTrue(id, scn.IsAttachedTo(scn.GetLSCard(id.equals("208_25o2") ? "pyre" : "council"), scn.GetLSCard("prophecy")));
            assertInZone(Zone.LOCATIONS, scn.GetLSCard("village"));
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("conflict"));
        }
    }

    @Test
    public void HeIsTheChosenOneOlderTextsLimitDifferentCards() {
        //test1: 2017: only [Episode I] Jedi except Yoda; test2: March 2021: all [Episode I] and [Episode VII] except Obi-Wan and Yoda; test3: Lars' Moisture Farm since December 2022
        for (String id : OLDER) {
            var scn = game(id, StartingSetup.DefaultDSGroundLocation);
            scn.MoveLocationToTable(scn.GetLSCard("dunes"));
            scn.MoveCardsToLSHand(scn.GetLSCard("kiAdi"), scn.GetLSCard("obiwanI"), scn.GetLSCard("poe"), scn.GetLSCard("threepio"), scn.GetLSCard("farm"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSActivateForceCheat(15);
            scn.SkipToPhase(Phase.DEPLOY);
            boolean first = id.equals("208_25o");
            assertFalse(id, scn.LSCardPlayAvailable(scn.GetLSCard("kiAdi")));
            assertEquals(id, !first, scn.LSCardPlayAvailable(scn.GetLSCard("obiwanI"))); //test1
            assertEquals(id, first, scn.LSCardPlayAvailable(scn.GetLSCard("poe"))); //test2
            assertEquals(id, first, scn.LSCardPlayAvailable(scn.GetLSCard("threepio")));
            assertEquals(id, !id.equals("208_25o1"), scn.LSCardPlayAvailable(scn.GetLSCard("farm"))); //test3
        }
    }

    @Test
    public void HeIsTheChosenOneBefore2022LimitsBringHimBeforeMe() {
        //test1: Luke present with Vader in battle phase, or in a move phase with one card stacked: not captured
        //test2: in a move phase with two cards stacked on Insignificant Rebellion: captured; test3: always captured by the later text
        for (String id : OLDER) {
            var scn = game(id, StartingSetup.BHBMObjective);
            var luke = scn.GetLSCard("luke");
            scn.MoveLocationToTable(scn.GetLSCard("dunes"));
            scn.MoveCardsToLocation(scn.GetLSCard("dunes"), luke, scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, id.equals("208_25o2"), luke.isCaptive()); //test1, test3
            if (id.equals("208_25o2"))
                continue;
            var insignificant = (PhysicalCardImpl) Filters.findFirstFromAllOnTable(scn.game(), Filters.Insignificant_Rebellion);
            scn.StackCardsFaceDownOn(insignificant, scn.GetDSCard("filler1"));
            scn.SkipToPhase(Phase.MOVE);
            assertFalse(id, luke.isCaptive()); //test1
            scn.SkipToLSTurn();
            scn.StackCardsFaceDownOn(insignificant, scn.GetDSCard("filler2"));
            scn.SkipToPhase(Phase.BATTLE);
            assertFalse(id, luke.isCaptive());
            stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.MOVE);
            stepUntil(scn, luke::isCaptive); //test2
            assertEquals(Phase.MOVE, scn.GetCurrentPhase());
        }
    }

    private static VirtualTableScenario flipped(String id) {
        var scn = game(id, StartingSetup.DefaultDSGroundLocation);
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("luke"));
        stepUntil(scn, () -> scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void HeWillBringBalanceBeforeJune2023StacksOpponentsCardFaceUp() {
        for (String id : new String[]{"208_25o", "208_25o1", "208_25o2", "208_25"}) {
            var scn = flipped(id);
            scn.MoveCardsToDSHand(scn.GetDSCard("filler1"));
            scn.SkipToLSTurn(Phase.DRAW);
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("card1"));
            scn.LSUseCardAction(scn.GetLSCard("objective"), "Retrieve");
            for (int i = 0; i < 20 && !scn.DSDecisionAvailable("Do you want to stack"); ++i) {
                if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("card1")))
                    scn.LSChooseCard(scn.GetLSCard("card1"));
                else
                    step(scn);
            }
            scn.DSChooseYes();
            if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("filler1")))
                scn.DSChooseCard(scn.GetDSCard("filler1"));
            stepUntil(scn, () -> isInZone(scn.GetLSCard("card1"), Zone.OUT_OF_PLAY));
            assertTrue(id, scn.IsStackedOn(scn.GetLSCard("conflict"), scn.GetDSCard("filler1")));
            assertEquals(id, id.equals("208_25") ? Zone.STACKED_FACE_DOWN : Zone.STACKED, scn.GetDSCard("filler1").getZone());
        }
    }

    @Test
    public void HeIsTheChosenOneBefore2022DoesNotRecirculate() {
        for (String id : OLDER) {
            var scn = flipped(id);
            scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("st1"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(scn.GetLSCard("dunes"));
            assertEquals(id, id.equals("208_25o2"), offeredBefore(scn, scn.LS, scn.GetLSCard("objective"), "Re-circulate", () -> !scn.IsActiveBattle() && scn.AwaitingDSBattlePhaseActions()));
        }
    }
}
