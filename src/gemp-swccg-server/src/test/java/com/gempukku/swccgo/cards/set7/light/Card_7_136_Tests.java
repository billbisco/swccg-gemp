package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Hidden Base / Systems Will Slip Through Your Fingers */
public class Card_7_136_Tests {
    private static final String[] OTHER_SYSTEMS = {"kessel", "tatooine", "yavin", "corellia", "endor"};

    private static StartingSetup Cards(String name, String blueprint, String name2, String blueprint2) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put(name, blueprint);
                    put(name2, blueprint2);
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    /** Alderaan, the only planet system outside the deck, is the 'Hidden Base'. */
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alderaan", "1_121");
                    put("kessel", "1_126");
                    put("tatooine", "1_127");
                    put("yavin", "1_135");
                    put("corellia", "2_61");
                    put("endor", "8_68");
                    put("falcon", "1_143");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("stalker", "3_152");
                    put("cantina", "1_290");
                    put("vader", "1_168");
                }},
                20, 20,
                Cards("objective", "7_136", "rendezvous", "7_123"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                Cards("hidden", "1_121", "shield", "13_8"), StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HiddenBaseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("Hidden Base", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void HiddenBaseDeploysRendezvousPointAndPlacesAPlanetSystemFaceDownFromOutsideYourDeck() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("rendezvous"));
        var stacked = scn.GetStackedCards(scn.GetLSCard("objective"));
        assertEquals(1, stacked.size());
        assertEquals("Alderaan", stacked.getFirst().getBlueprint().getTitle());
    }

    @Test
    public void HiddenBaseDeploysOneSystemFromReserveDeckInEachOfYourDeployPhases() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var kessel = scn.GetLSCard("kessel");
        scn.StartGame();
        scn.MoveCardsToBottomOfLSReserveDeck(kessel);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(objective, "Deploy system from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, kessel);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective));
    }

    private void LSDeploysSystem(VirtualTableScenario scn, String system) {
        scn.LSDeployLocation(scn.GetLSCard(system));
        scn.PassAllResponses();
        scn.DSPass();
    }

    /** Light Side has all six systems in hand in its deploy phase. */
    private VirtualTableScenario SystemsInHand() {
        var scn = GetScenario();
        scn.StartGame();
        for (String name : OTHER_SYSTEMS) scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.MoveCardsToLSHand(scn.GetLSCard("alderaan"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn;
    }

    private VirtualTableScenario Flipped() {
        var scn = SystemsInHand();
        for (String name : OTHER_SYSTEMS) LSDeploysSystem(scn, name);
        LSDeploysSystem(scn, "alderaan");
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Flip");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void HiddenBaseMayBeFlippedOnlyAfterFiveBattlegroundSystemsAndTheHiddenBaseSystemAreDeployed() {
        //test1: not after the other five systems
        //test2: with the 'Hidden Base' system it may, but does not have to
        var scn = SystemsInHand();
        var objective = scn.GetLSCard("objective");
        for (String name : OTHER_SYSTEMS) LSDeploysSystem(scn, name);
        assertFalse(scn.LSCardActionAvailable(objective, "Flip")); //test1
        LSDeploysSystem(scn, "alderaan");
        assertTrue(scn.LSCardActionAvailable(objective, "Flip")); //test2
        assertFalse(objective.isFlipped());
    }

    @Test
    public void SystemsWillSlipThroughYourFingersKeepsYouFromDeployingSystems() {
        var scn = Flipped();
        scn.DSPass();
        scn.MoveCardsToLSHand(scn.GetLSCard("endor"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("endor")));
    }

    @Test
    public void SystemsWillSlipThroughYourFingersMakesOpponentUseOneForceToDrawFromForcePile() {
        //test1: opponent's draw takes one card into hand and one to Used Pile
        //test2: you draw without using Force
        var scn = Flipped();
        scn.SkipToPhase(Phase.DRAW);
        int hand = scn.GetLSHandCount();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetLSHandCount()); //test2
        assertEquals(force - 1, scn.GetLSForcePileCount());

        var opponent = Flipped();
        opponent.SkipToDSTurn(Phase.CONTROL);
        opponent.EnsureDSForcePile(4);
        opponent.SkipToPhase(Phase.DRAW);
        hand = opponent.GetDSHandCount();
        force = opponent.GetDSForcePileCount();
        int used = opponent.GetDSUsedPileCount();
        opponent.DSUseCardAction(opponent.GetTopOfDSForcePile());
        opponent.PassAllResponses();
        assertEquals(hand + 1, opponent.GetDSHandCount()); //test1
        assertEquals(force - 2, opponent.GetDSForcePileCount());
        assertEquals(used + 1, opponent.GetDSUsedPileCount());
    }

    /** Dark Side's Stalker, at the given system, 'probes' there with a card from hand in Dark Side's deploy phase. */
    private VirtualTableScenario Probed(String system) {
        var scn = Flipped();
        var target = scn.GetLSCard(system);
        scn.MoveCardsToLocation(target, scn.GetDSCard("stalker"));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetLSCard("objective"), "'Probe' a system");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void SystemsWillSlipThroughYourFingersIsPlacedOutOfPlayIfHiddenBaseSystemIsProbed() {
        var scn = Probed("alderaan");
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("objective"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSFiller(1));
    }

    @Test
    public void SystemsWillSlipThroughYourFingersStaysIfAnotherSystemIsProbed() {
        var scn = Probed("kessel");
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("objective"));
        assertEquals(1, scn.GetStackedCards(scn.GetLSCard("kessel")).size());
    }

    /** Vader Force drains at the Cantina with Light Side in control of this many battleground systems; whether it may be canceled. */
    private boolean MayCancelForceDrain(VirtualTableScenario scn, String... starshipsAtSystems) {
        var cantina = scn.GetDSCard("cantina");
        for (int i = 0; i < starshipsAtSystems.length; i += 2) {
            scn.MoveCardsToLocation(scn.GetLSCard(starshipsAtSystems[i + 1]), scn.GetLSCard(starshipsAtSystems[i]));
        }
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(cantina);
        return scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("objective"), "Cancel Force drain");
    }

    @Test
    public void SystemsWillSlipThroughYourFingersMayCancelAForceDrainOnlyIfYouControlABattlegroundSystem() {
        //test1: Han's Falcon controls Tatooine
        //test2: nothing is controlled
        var scn = Flipped();
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        assertTrue(MayCancelForceDrain(scn, "falcon", "tatooine")); //test1
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Cancel Force drain");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
        assertFalse(scn.AwaitingLSForceLossPayment());

        assertFalse(MayCancelForceDrain(Flipped())); //test2
    }

    @Test
    public void HiddenBaseLimitsOpponentsLossFromYourForceDrainsAtSystemsToOneForce() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var falcon = scn.GetLSCard("falcon");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, falcon);
        scn.BoardAsPilot(falcon, scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(kessel);
        scn.PassForceDrainStartResponses();
        assertEquals(3, scn.GetForceDrainTotal());
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }
}
