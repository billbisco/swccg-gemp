package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1105_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scrambled", "1105_18");
                    put("delay", "1103_14");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ScrambledTransmissionStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("scrambled").getBlueprint();

        assertEquals("Scrambled Transmission", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ScrambledTransmissionDeploysOnTableAndTakesLogisticalDelay() {
        var scn = GetScenario();
        var scrambled = scn.GetLSCard("scrambled");
        var delay = scn.GetLSCard("delay");

        scn.StartGame();
        scn.MoveCardsToLSHand(scrambled);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scrambled));
        scn.LSDeployCard(scrambled);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scrambled);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(delay);
        assertTrue(scn.LSCardActionAvailable(scrambled, "Take Logistical Delay into hand from Reserve Deck"));
        scn.LSUseCardAction(scrambled, "Take Logistical Delay into hand from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(delay);
        scn.PassAllResponses();
        assertInHand(delay);
    }

    protected VirtualTableScenario GetFullScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scrambled", "1105_18");
                    put("delay", "2_34");
                }},
                new HashMap<>() {{
                    put("monnok", "2_135");
                    put("motion", "12_137");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ScrambledTransmissionVDeploysOnTableAndTakesLogisticalDelayOncePerTurn() {
        var scn = GetFullScenario();
        var scrambled = scn.GetLSCard("scrambled");
        var delay = scn.GetLSCard("delay");

        scn.StartGame();
        scn.MoveCardsToLSHand(scrambled);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scrambled));
        scn.LSDeployCard(scrambled);
        scn.PassAllResponses();
        assertEquals(Zone.SIDE_OF_TABLE, scrambled.getZone());

        scn.DSPass();
        scn.MoveCardsToTopOfLSReserveDeck(delay);
        assertTrue(scn.LSCardActionAvailable(scrambled, "Take Logistical Delay"));
        scn.LSUseCardAction(scrambled, "Take Logistical Delay");
        scn.PassAllResponses();
        scn.LSChooseCard(delay);
        scn.PassAllResponses();
        assertInHand(delay);

        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scrambled, "Take Logistical Delay"));
    }

    @Test
    public void ScrambledTransmissionVProtectsHandUnless13OrMoreCardsExceptMonnok() {
        var scn = GetFullScenario();
        var scrambled = scn.GetLSCard("scrambled");
        var monnok = scn.GetDSCard("monnok");
        var motion = scn.GetDSCard("motion");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scrambled);
        var mq = scn.game().getModifiersQuerying();

        // Fewer than 13 cards in hand: opponent may not peek at or remove them (except with Monnok).
        assertTrue(scn.gameState().getHand(scn.LS).size() < 13);
        assertTrue(mq.mayNotLookAtOpponentsHand(scn.gameState(), motion, scn.DS));
        assertTrue(mq.mayNotRemoveCardsFromOpponentsHand(scn.gameState(), motion, scn.DS));
        assertFalse(mq.mayNotLookAtOpponentsHand(scn.gameState(), monnok, scn.DS));
        assertFalse(mq.mayNotRemoveCardsFromOpponentsHand(scn.gameState(), monnok, scn.DS));

        // 13 or more cards in hand: protection ends.
        while (scn.gameState().getHand(scn.LS).size() < 13) {
            scn.MoveCardsToLSHand(scn.GetTopOfLSReserveDeck());
        }
        assertEquals(13, scn.gameState().getHand(scn.LS).size());
        assertFalse(mq.mayNotLookAtOpponentsHand(scn.gameState(), motion, scn.DS));
        assertFalse(mq.mayNotRemoveCardsFromOpponentsHand(scn.gameState(), motion, scn.DS));
    }

    @Test
    public void ScrambledTransmissionVLoses2ForceToCancelPoliticalEffect() {
        var scn = GetFullScenario();
        var scrambled = scn.GetLSCard("scrambled");
        var motion = scn.GetDSCard("motion");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scrambled);
        scn.MoveCardsToDSSideOfTable(motion);
        scn.SkipToLSTurn(Phase.DEPLOY);

        int lifeForce = scn.GetPlayerLifeForceRemaining(scn.LS);
        assertTrue(scn.LSCardActionAvailable(scrambled, "cancel a Political Effect"));
        scn.LSUseCardAction(scrambled, "cancel a Political Effect");
        scn.LSChooseCard(motion);
        scn.PassAllResponses();
        if (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(lifeForce - 2, scn.GetPlayerLifeForceRemaining(scn.LS));
        assertTrue(motion.getZone() == Zone.LOST_PILE || motion.getZone() == Zone.TOP_OF_LOST_PILE);

        // Shares the once-per-turn limit with the Logistical Delay option.
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scrambled, "Take Logistical Delay"));
    }

    /** The Objective deploys Watto's Junkyard and Mos Espa. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() { return new HashMap<>(); }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSExpectDecision("On which side");
            scn.DSChoose("Left");
        }
    };

    protected VirtualTableScenario GetSlaveScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scrambled", "1105_18");
                    put("delay", "2_34");
                }},
                new HashMap<>() {{
                    put("objective", "12_180");
                    put("junkyard", "12_178");
                    put("mosespa", "11_93");
                    put("watto", "11_65");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("djas", "1_171");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private VirtualTableScenario VaderPlacedFaceDown(boolean transmissionOnTable) {
        var scn = GetSlaveScenario();
        var objective = scn.GetDSCard("objective");
        scn.StartGame();
        if (transmissionOnTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("scrambled"));
        scn.MoveCardsToLocation(scn.GetDSCard("junkyard"), scn.GetDSCard("watto"));
        scn.MoveCardsToLocation(scn.GetDSCard("mosespa"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(objective.isFlipped());
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"), scn.GetDSCard("djas"));
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(objective, "Place card face down on side of table");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        return scn;
    }

    @Test
    public void ScrambledTransmissionVPeeksAtCardPlacedFaceDownByYoureASlaveBeforeChoosing() {
        //test1: the card is shown before the choice; test2: it uses up the action for the turn
        var scn = VaderPlacedFaceDown(true);
        scn.LSExpectDecision("peek at the card");
        scn.LSChooseYes();
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("djas"))); //test1
        scn.LSPass();
        scn.LSChooseOption("Use 2 Force");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("mosespa"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("mosespa"), scn.GetDSCard("vader"));
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("scrambled"), "Logistical Delay")); //test2
    }

    @Test
    public void ScrambledTransmissionVMayDeclineToPeekAtCardPlacedByYoureASlave() {
        var scn = VaderPlacedFaceDown(true);
        scn.LSExpectDecision("peek at the card");
        scn.LSChooseNo();
        scn.LSChooseOption("Lose 2 Force");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("scrambled"), "Logistical Delay"));
    }

    @Test
    public void YoureASlaveOffersNoPeekWithoutScrambledTransmissionV() {
        var scn = VaderPlacedFaceDown(false);
        scn.LSExpectDecision("Choose effect");
    }

    @Test
    public void ScrambledTransmissionVLoses2ForceToCancelPoliticalEffectWithEmptyForcePile() {
        var scn = GetFullScenario();
        var scrambled = scn.GetLSCard("scrambled");
        var motion = scn.GetDSCard("motion");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scrambled);
        scn.MoveCardsToDSSideOfTable(motion);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, scn.GetLSForcePileCount());
        int life = scn.GetPlayerLifeForceRemaining(scn.LS);

        scn.LSUseCardAction(scrambled, "cancel a Political Effect");
        scn.LSChooseCard(motion);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 2, scn.GetPlayerLifeForceRemaining(scn.LS));
        assertTrue(scn.GetDSLostPile().contains(motion));
    }

}
