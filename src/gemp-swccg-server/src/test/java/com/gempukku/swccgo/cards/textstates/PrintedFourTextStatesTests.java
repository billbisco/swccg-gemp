package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.cards.PrintedRep;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The printed Probe Droid, ComScan Detection, Agents In The Court and My Kind Of Scum, each beside the current
 * card (docs/legacy-versions.md "Text states").
 */
public class PrintedFourTextStatesTests extends TextStateTestBase {
    @Test
    public void PrintedTextsAndDatesAreCorrect() {
        var scn = ground(Map.of("agents", "112_1o"),
                Map.of("probe", "3_90o", "comscan", "3_119o", "scum", "112_15o"));
        assertTextState(scn.GetDSCard("probe"), "3_90", "Printed",
                "May deploy only if a Star Destroyer on table. During your control phase, may glance at X cards randomly selected from opponent's hand, where X = number of [Light Side Force] icons at same site. May Force drain, initiate battle and be battled.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        assertTextState(scn.GetDSCard("comscan"), "3_119", "Printed",
                "If opponent just moved a character, vehicle or starship as a 'react' to a location, you may immediately move one vehicle or starship, if within range, to that location (at normal use of the Force).",
                LocalDate.of(1996, 11, 1), LocalDate.of(2013, 4, 16));
        assertEquals(LocalDate.of(2022, 11, 12), scn.GetLSCard("agents").getBlueprint().getTextState().supersededOn());
        assertEquals(LocalDate.of(2024, 10, 15), scn.GetDSCard("scum").getBlueprint().getTextState().supersededOn());
        assertTrue(scn.GetLSCard("agents").getBlueprint().getGameText().contains("Reveal one unique (•) alien from your deck whose lore specifies its species."));
        assertTrue(scn.GetDSCard("scum").getBlueprint().getGameText().contains("Reveal one unique (•) alien from your deck whose lore specifies its species."));
    }

    private static boolean mayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(card);
    }

    @Test
    public void ProbeDroidAsPrintedGlancesAsOftenAsYouLikeInYourControlPhase() {
        for (String id : List.of("3_90", "3_90o")) {
            var scn = ground(Map.of("trooper", "1_28", "luke", "1_19", "han", "1_11", "eisley", "1_133"), Map.of("probe", id));
            var probe = scn.GetDSCard("probe");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("eisley"));
            scn.MoveCardsToLocation(scn.GetLSCard("eisley"), probe);
            scn.MoveCardsToLSHand(scn.GetLSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("han"));
            scn.SkipToDSTurn(Phase.CONTROL);
            int times = id.equals("3_90") ? 1 : 3;
            for (int i = 0; i < times; ++i) {
                assertTrue(id + " glance " + i, darkMay(scn, probe, "Peek at 2"));
                scn.DSUseCardAction(probe, "Peek at 2");
                scn.PassAllResponses();
                assertEquals(2, scn.DSGetCardChoiceCount());
                scn.DSDismissRevealedCards();
                scn.PassAllResponses();
                scn.LSPass();
            }
            assertEquals(id, id.equals("3_90o"), darkMay(scn, probe, "Peek"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(id, darkMay(scn, probe, "Peek"));
        }
    }

    /** Arcona 'reacts' away from a battle, ComScan Detection moves the walker after him; may the walker still move in the move phase? */
    private static boolean walkerMayStillMove(String comscanId) {
        var scn = ground(Map.of("arcona", "2_1"), Map.of("comscan", comscanId, "walker", "104_5", "db", "1_291"));
        var comscan = scn.GetDSCard("comscan");
        var walker = scn.GetDSCard("walker");
        var arcona = scn.GetLSCard("arcona");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(comscan);
        scn.MoveLocationToTable(scn.GetDSCard("db"));
        scn.MoveCardsToLocation(scn.GetDSCard("db"), walker, arcona);
        scn.LSActivateForceCheat(2);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("db"));
        scn.LSUseCardAction(arcona, "away");
        scn.LSChooseCard(site);
        assertTrue(passResponsesUntil(scn, () -> mayPlay(scn, comscan)));
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(comscan);
        scn.DSChooseCard(walker);
        scn.PassAllResponses();
        assertAtLocation(site, walker, arcona);
        assertEquals(comscanId, force - 1, scn.GetDSForcePileCount()); // "at normal use of the Force"
        scn.SkipToPhase(Phase.MOVE);
        return darkMay(scn, walker, "Move");
    }

    @Test
    public void ComScanDetectionAsPrintedIsNotTheRegularMove() {
        assertTrue(walkerMayStillMove("3_119o"));
        assertFalse(walkerMayStillMove("3_119"));
    }

    private static StartingSetup objective(String... cards) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                var map = new HashMap<String, String>();
                for (int i = 0; i < cards.length; i += 2) {
                    map.put(cards[i], cards[i + 1]);
                }
                return map;
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    private static boolean offered(List<String> shown, List<String> selectable, String id) {
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(id) && selectable.get(i).equals("true")) {
                return true;
            }
        }
        return false;
    }

    /** Answers the choices before the Rep (sides and places of the two sites) with the first answer. */
    private static void untilRep(VirtualTableScenario scn, String player) {
        for (int i = 0; i < 10 && !scn.GetCurrentDecision().getText().contains("Choose Rep"); ++i) {
            if (scn.GetCurrentDecision().getText().contains("On which side")) {
                scn.PlayerDecided(player, "0");
            } else {
                scn.PlayerDecided(player, scn.GetADParam(player, "cardId")[0]);
            }
        }
        assertTrue(scn.GetCurrentDecision().getText(), scn.GetCurrentDecision().getText().contains("Choose Rep"));
    }

    @Test
    public void MyKindOfScumAsPrintedNeedsARepWhoseSpeciesIsSpecified() {
        for (String id : List.of("112_15", "112_15o")) {
            var scn = new VirtualTableScenario(new HashMap<>(), new HashMap<>(Map.of("gardulla", "12_106", "iasa", "7_180",
                    "desilijic", "13_71", "thok", "13_92", "ponda", "1_190", "boba", "5_91")), 20, 20,
                    StartingSetup.LSStartingLocation("1_131"),
                    objective("objective", id, "heart", "112_20", "chamber", "6_162", "greedo", "2_89"),
                    StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                    StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
            scn.StartGame();
            untilRep(scn, scn.DS);
            var shown = scn.DSGetADParamAsList("blueprintId");
            var selectable = scn.DSGetADParamAsList("selectable");
            boolean current = id.equals("112_15");
            assertEquals(id, current, offered(shown, selectable, "12_106")); // Gardulla: neither her lore nor Decipher's books say it
            assertEquals(id, current, offered(shown, selectable, "7_180")); // Iasa
            assertTrue(id, offered(shown, selectable, "13_71")); // Jabba Desilijic Tiure: Glossary Supplement
            assertTrue(id, offered(shown, selectable, "13_92")); // Thok & Thug: Glossary Supplement
            assertTrue(id, offered(shown, selectable, "1_190")); // Ponda Baba: lore
            assertFalse(id, offered(shown, selectable, "5_91")); // Boba Fett: no species
            scn.DSChooseCard(scn.GetDSCard("greedo"));
            scn.PassAllResponses();
            var objective = scn.GetDSCard("objective");
            scn.MoveCardsToLocation(scn.GetDSCard("heart"), scn.GetDSCard("boba"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(1));
            scn.SkipToPhase(Phase.CONTROL);
            assertTrue(id, objective.isFlipped());
            assertEquals(id, !current, objective.getBlueprint().getTextState() != null);
        }
    }

    @Test
    public void AgentsInTheCourtAsPrintedNeedsARepWhoseSpeciesIsSpecified() {
        for (String id : List.of("112_1", "112_1o")) {
            var scn = new VirtualTableScenario(new HashMap<>(Map.of("thedit", "7_45", "dash", "10_6", "ghoel", "6_16", "kabe", "1_14")),
                    new HashMap<>(), 20, 20,
                    objective("objective", id, "hutt", "112_9", "chamber", "6_81"),
                    StartingSetup.DefaultDSGroundLocation,
                    StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                    StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
            scn.StartGame();
            untilRep(scn, scn.LS);
            var shown = scn.LSGetADParamAsList("blueprintId");
            var selectable = scn.LSGetADParamAsList("selectable");
            assertEquals(id, id.equals("112_1"), offered(shown, selectable, "7_45")); // Thedit: only his game text says Jawa
            assertTrue(id, offered(shown, selectable, "10_6")); // Dash Rendar: Glossary Supplement
            assertTrue(id, offered(shown, selectable, "6_16")); // Ghoel: "Wol Cabasshite" on the card
            assertTrue(id, offered(shown, selectable, "1_14")); // Kabe: lore
        }
    }

    /** Decipher's unique aliens with a species in GEMP that are no Reps by the printed text; a new one here needs a look at its lore. */
    @Test
    public void OnlyTheseDecipherAliensAreNoRepsAsPrinted() {
        var library = new SwccgCardBlueprintLibrary();
        var left = new java.util.TreeSet<String>();
        for (int set = 1; set <= 14; ++set) {
            for (int n = 1; n <= 400; ++n) {
                var card = library.getSwccgoCardBlueprint(set + "_" + n);
                if (card != null && card.getCardTypes().contains(CardType.ALIEN) && card.getUniqueness() == Uniqueness.UNIQUE
                        && card.hasSpeciesAttribute() && card.getSpecies() != null && !PrintedRep.isSpeciesSpecified(card)) {
                    left.add(card.getTitle());
                }
            }
        }
        assertEquals(new java.util.TreeSet<>(List.of("Gardulla The Hutt", "Iasa, The Traitor Of Jawa Canyon", "Thedit")), left);
    }
}
