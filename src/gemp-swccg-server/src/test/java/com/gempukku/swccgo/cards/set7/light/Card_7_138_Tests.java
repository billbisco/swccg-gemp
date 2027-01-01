package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_138_Tests {
    private static final StartingSetup MwyhlObjective = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("mwyhl", "7_138");
                put("dagobah", "4_084");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoda", "4_002");
                    put("jungle", "4_086"); // Dagobah: Jungle (1 Light Side Force icon)
                    put("luke", "1_019");
                    put("hut", "4_89");
                    put("test5", "4_78");
                    put("greatWarrior", "4_77");
                    put("hope", "4_44");
                    put("sense", "1_109");
                    put("trooper", "1_28");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("cave", "4_158"); // Dagobah: Cave (no Light Side Force icon)
                    put("choke", "1_264");
                    put("dsDagobah", "7_279");
                    put("vader", "1_168");
                }},
                15,
                15,
                MwyhlObjective,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MindWhatYouHaveLearnedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mwyhl").getBlueprint();

        assertEquals("Mind What You Have Learned", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());

        var back = scn.GetLSCard("mwyhl").getOtherSideBlueprint();

        assertEquals("Save You It Can", back.getTitle());
        assertEquals(7, back.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(back, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(back, new ArrayList<>());
    }

    @Test
    public void MindWhatYouHaveLearnedDoesNotDeployYodaToDagobahCaveWithoutPresenceOrForceIcons() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var jungle = scn.GetLSCard("jungle");

        ChooseYodaFromReserveDeck(scn);
        // Dagobah: Cave has no Light Side Force icon, so Dagobah: Jungle is the only place he can deploy
        scn.PassAllResponses();

        assertAtLocation(jungle, yoda);
    }

    @Test
    public void MindWhatYouHaveLearnedMayDeployYodaToDagobahCaveWithPresence() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var jungle = scn.GetLSCard("jungle");
        var cave = scn.GetDSCard("cave");

        ChooseYodaFromReserveDeck(scn, scn.GetLSCard("luke"));
        assertTrue(scn.LSHasCardChoicesAvailable(cave, jungle));
        scn.LSChooseCard(cave);
        scn.PassAllResponses();

        assertAtLocation(cave, yoda);
    }

    /** Uses the Objective to take Yoda from Reserve Deck, with the given Light Side characters already at Dagobah: Cave. */
    private void ChooseYodaFromReserveDeck(VirtualTableScenario scn, PhysicalCardImpl... charactersAtCave) {
        var mwyhl = scn.GetLSCard("mwyhl");
        var yoda = scn.GetLSCard("yoda");
        var cave = scn.GetDSCard("cave");

        scn.StartGame();
        scn.MoveLocationToTable(cave);
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveCardsToLocation(cave, charactersAtCave);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(yoda);

        scn.LSUseCardAction(mwyhl, "Deploy card to Dagobah from Reserve Deck");
        scn.LSChooseCard(yoda);
        scn.PassResponses("LOOKED_AT_CARDS_IN_CARD_PILE");
    }

    @Test
    public void MindWhatYouHaveLearnedDeploysYodaForTwoLessOnlyInYourDeployPhase() {
        var scn = GetScenario();
        //test1: no action in your control phase
        //test2: Yoda costs 2 less than printed
        //test3: Luke and Yoda may be chosen, but not Leia nor a Dagobah site

        var mwyhl = scn.GetLSCard("mwyhl");
        var yoda = scn.GetLSCard("yoda");
        var jungle = scn.GetLSCard("jungle");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(mwyhl)); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(yoda, scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("hut"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(mwyhl, "Deploy card to Dagobah from Reserve Deck");
        assertEquals(2, scn.LSGetSelectableCount()); //test3
        scn.LSChooseCard(yoda);
        scn.PassAllResponses();
        assertAtLocation(jungle, yoda);
        assertEquals(force - yoda.getBlueprint().getDeployCost() + 2, scn.GetLSForcePileCount(), scn.epsilon); //test2
    }

    @Test
    public void MindWhatYouHaveLearnedStopsYourForceDrainsAtDagobahButNotOpponents() {
        var scn = GetScenario();
        //test1: no Force drain at Dagobah, but one at another site
        //test2: opponent may Force drain at Dagobah

        var luke = scn.GetLSCard("luke");
        var cave = scn.GetDSCard("cave");
        var jungle = scn.GetLSCard("jungle");
        var other = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cave);
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(cave, luke);
        scn.MoveCardsToLocation(other, scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(jungle, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(jungle)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(cave)); //test1
        assertTrue(scn.LSForceDrainAvailable(other)); //test1
    }

    @Test
    public void MindWhatYouHaveLearnedAddsFourToDestinyForSense() {
        var scn = GetScenario();
        //test1: Luke's Sense draws 1 + 4, not less than ability 4, and fails

        var choke = scn.GetDSCard("choke");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(choke);
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.DSPlayCard(choke);
        scn.DSChooseCard(trooper);
        scn.LSPlayCard(scn.GetLSCard("sense"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, trooper); //test1
    }

    @Test
    public void MindWhatYouHaveLearnedPreventsDagobahFromBeingConverted() {
        var scn = GetScenario();

        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("dsDagobah"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("dsDagobah")));
    }

    @Test
    public void MindWhatYouHaveLearnedDrawsTwoTrainingDestinyAndChoosesOne() {
        var scn = GetScenario();

        var greatWarrior = scn.GetLSCard("greatWarrior");
        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var jungle = scn.GetLSCard("jungle");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLSHand(greatWarrior);
        scn.MoveCardsToLocation(jungle, yoda, luke);
        scn.AttachCardsTo(yoda, scn.GetLSCard("hope"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(greatWarrior);
        scn.LSChooseCard(jungle);
        scn.LSChooseCard(yoda);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(jungle, greatWarrior));

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(7);
        scn.LSChooseAction("Attempt Jedi Test #1");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose 1 destiny");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSDestiny(1), scn.GetLSDestiny(7)));
        scn.LSChooseCard(scn.GetLSDestiny(7));
        scn.PassAllResponses();

        // 7 + 1 for Yoda + 1 for Yoda's Hope + ability 4 is more than 12
        assertEquals(JediTestStatus.COMPLETED, greatWarrior.getJediTestStatus());
        assertFalse(scn.GetLSCard("mwyhl").isFlipped());
    }

    @Test
    public void MindWhatYouHaveLearnedFlipsWhenLukeCompletesJediTestFive() {
        var scn = GetScenario();
        //test1: still front side up while the test is being attempted
        //test2: flips when Luke completes it at the end of Light Side's next turn

        var mwyhl = scn.GetLSCard("mwyhl");
        var hut = scn.GetLSCard("hut");
        var luke = scn.GetLSCard("luke");
        var test5 = scn.GetLSCard("test5");

        scn.StartGame();
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(hut, luke);
        scn.AttachCardsTo(hut, test5);
        test5.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSExpectDecision("Start of Control phase - Optional responses");
        scn.LSChooseAction("Attempt Jedi Test #5");
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.DRAW);
        assertFalse(mwyhl.isFlipped()); //test1

        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.LSExpectDecision("just completed - Required responses");
        scn.LSChooseAction("Flip");
        scn.PassAllResponses();
        assertTrue(mwyhl.isFlipped()); //test2
    }
}
