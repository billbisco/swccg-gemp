package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Black Sun Fleet */
public class Card_10_032_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("skate", "10_20"); // Pulsar Skate
                    put("boshek", "1_4"); // BoShek
                    put("falcon", "1_143"); // Millennium Falcon
                    put("alter", "1_71"); // Alter
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("order", "10_32"); // Black Sun Fleet
                    put("hound", "4_168"); // Hound's Tooth
                    put("cruiser", "7_304"); // Jabba's Space Cruiser
                    put("bossk", "4_91"); // 4-LOM
                    put("guri", "10_41"); // Guri
                    put("vigo", "10_53"); // Vigo
                    put("fett", "109_8"); // Boba Fett In Slave I
                    put("exchange", "6_145"); // Information Exchange
                    put("strike", "7_229"); // First Strike
                    put("tatooine", "1_289"); // Tatooine
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                    put("kessel", "1_288"); // Kessel
                    put("tie", "1_304"); // TIE Fighter
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("pilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlackSunFleetStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("order").getBlueprint();

        assertEquals("Black Sun Fleet", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ADMIRALS_ORDER);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetTatooineScenario(boolean order) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        if (order)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        return scn;
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void BlackSunFleetMakesIndependentStarshipsWithAlienPilotCharacterImmune() {
        var scn = GetTatooineScenario(true);
        var cruiser = scn.GetDSCard("cruiser");
        var skate = scn.GetLSCard("skate");
        var falcon = scn.GetLSCard("falcon");
        var destroyer = scn.GetDSCard("destroyer");
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), cruiser, skate, falcon, destroyer);
        assertEquals(0, GetImmunity(scn, cruiser), scn.epsilon);
        scn.BoardAsPilot(cruiser, scn.GetDSCard("pilot"));
        assertEquals(0, GetImmunity(scn, cruiser), scn.epsilon); // no alien
        scn.BoardAsPassenger(cruiser, scn.GetDSCard("vigo"));
        assertEquals(4, GetImmunity(scn, cruiser), scn.epsilon); // aboard is enough
        scn.BoardAsPilot(skate, scn.GetLSCard("boshek"));
        assertEquals(4, GetImmunity(scn, skate), scn.epsilon); // the opponent's too
        scn.BoardAsPilot(falcon, scn.GetLSCard("boshek"));
        assertEquals(0, GetImmunity(scn, falcon), scn.epsilon); // not [Independent]
        scn.BoardAsPassenger(destroyer, scn.GetDSCard("vigo"));
        assertEquals(0, GetImmunity(scn, destroyer), scn.epsilon);
    }

    @Test
    public void BlackSunFleetMakesBlackSunAgentsInformationBrokersAtSitesRelatedToSystemYouOccupy() {
        var scn = GetTatooineScenario(true);
        var vigo = scn.GetDSCard("vigo");
        var guri = scn.GetDSCard("guri");
        var fett = scn.GetDSCard("fett");
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), vigo, scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), guri);
        assertFalse(Filters.information_broker.accepts(scn.game(), vigo));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), fett);
        assertTrue(Filters.information_broker.accepts(scn.game(), vigo));
        assertFalse(Filters.information_broker.accepts(scn.game(), scn.GetDSFiller(1)));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), vigo);
        assertFalse(Filters.information_broker.accepts(scn.game(), vigo));
    }

    @Test
    public void BlackSunFleetMakesInformationExchangeImmuneToAlter() {
        for (boolean order : new boolean[]{false, true}) {
            var scn = GetTatooineScenario(order);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("exchange"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
            scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
            scn.LSActivateForceCheat(2);
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(!order, scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
        }
    }

    @Test
    public void BlackSunFleetStopsOnlyYouFromRetrievingForceForInitiatingBattle() {
        for (boolean order : new boolean[]{false, true}) {
            for (boolean dark : new boolean[]{false, true}) {
                var scn = GetTatooineScenario(order);
                var site = scn.GetDSStartingLocation();
                // First Strike: player initiating battle retrieves 1 Force
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("strike"));
                scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetLSFiller(1));
                scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(2), scn.GetDSFiller(3));
                scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(2), scn.GetLSFiller(3));
                scn.DSActivateForceCheat(2);
                scn.LSActivateForceCheat(2);
                if (dark) {
                    scn.SkipToPhase(Phase.BATTLE);
                    scn.DSInitiateBattle(site);
                }
                else {
                    scn.SkipToLSTurn(Phase.BATTLE);
                    scn.LSInitiateBattle(site);
                }
                scn.PassAllResponses();
                if (dark)
                    assertEquals(order ? 2 : 1, scn.GetDSLostPileCount());
                else
                    assertEquals(1, scn.GetLSLostPileCount());
            }
        }
    }

    @Test
    public void BlackSunFleetMovesOneOfYourIndependentStarshipsDuringYourControlPhase() {
        var scn = GetTatooineScenario(true);
        var order = scn.GetDSCard("order");
        var fett = scn.GetDSCard("fett");
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), fett, scn.GetDSCard("tie"), scn.GetDSCard("hound"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(order, "regular move");
        assertTrue(scn.DSHasCardChoiceAvailable(fett));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie")));
        // unpiloted
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("hound")));
        scn.DSChooseCard(fett);
        scn.DSChoose("Move using hyperspeed");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("kessel"), fett);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(order));
    }

    @Test
    public void BlackSunFleetMoveUsesUpTheStarshipsRegularMove() {
        var scn = GetTatooineScenario(true);
        var fett = scn.GetDSCard("fett");
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), fett);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("order"), "regular move");
        scn.DSChooseCard(fett);
        scn.DSChoose("Move using hyperspeed");
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(fett));
    }
}
