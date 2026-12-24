package com.gempukku.swccgo.cards.set8.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Endor Operations / Imperial Outpost */
public class Card_8_167_Tests {
    private static final StartingSetup ENDOR_OPERATIONS = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "8_167");
                put("endor", "8_157");
                put("bunker", "8_160");
                put("platform", "8_166");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSExpectDecision("On which side");
            scn.DSChoose("Left");
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("deactivate", "8_43");
                    put("luke", "1_19");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("rumors", "8_127");
                    put("secret", "8_124");
                    put("scout", "8_92");
                    put("scout2", "8_97");
                    put("atst", "8_171");
                    put("vader", "1_168");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, ENDOR_OPERATIONS,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EndorOperationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("Endor Operations", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.OBJECTIVE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void EndorOperationsDeploysEndorSystemBunkerAndLandingPlatform() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("endor"), scn.GetDSCard("bunker"), scn.GetDSCard("platform"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("objective"));
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void EndorOperationsTakesOneOfItsTwoEffectsIntoHandOnceDuringEachOfYourControlPhases() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        scn.StartGame();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"), scn.GetDSCard("rumors"), scn.GetDSCard("secret"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"), scn.GetDSCard("rumors"), scn.GetDSCard("secret"));
        scn.DSUseCardAction(objective, "Take card from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("secret"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("secret"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(objective));
    }

    /** Both Effects are on the Endor system, so the Objective flips; stops in Dark Side's control phase. */
    private VirtualTableScenario Flipped() {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSCard("endor"), scn.GetDSCard("rumors"), scn.GetDSCard("secret"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void EndorOperationsFlipsOnlyWithBothEffectsOnTableAndFlipsBackWithoutOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSCard("endor"), scn.GetDSCard("rumors"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetDSCard("objective").isFlipped());

        var flipped = Flipped();
        flipped.MoveCardsToTopOfDSLostPile(flipped.GetDSCard("rumors"));
        flipped.SkipToPhase(Phase.DEPLOY);
        assertFalse(flipped.GetDSCard("objective").isFlipped());
    }

    @Test
    public void ImperialOutpostLimitsOpponentToOneBattleDestinyAndMakesYourAtStsImmuneToAttritionLessThanThree() {
        var scn = Flipped();
        var platform = scn.GetDSCard("platform");
        var atst = scn.GetDSCard("atst");
        scn.MoveCardsToLocation(platform, atst, scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("obi"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), atst), VirtualTableScenario.epsilon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(platform);
        assertEquals(1, scn.GetLSBattleDestinyLimit());
    }

    @Test
    public void ImperialOutpostRetrievesABikerScoutOnceDuringEachOfYourDrawPhases() {
        var scn = Flipped();
        var objective = scn.GetDSCard("objective");
        var scout = scn.GetDSCard("scout");
        scn.MoveCardsToTopOfDSLostPile(scout, scn.GetDSCard("scout2"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DRAW);
        scn.DSUseCardAction(objective, "Retrieve a biker scout");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scout);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scout);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective));
    }

    /** Luke controls the Bunker and Light Side blows it away with Deactivate The Shield Generator. */
    private void BlowAwayBunker(VirtualTableScenario scn) {
        var bunker = scn.GetDSCard("bunker");
        scn.AttachCardsTo(bunker, scn.GetLSCard("deactivate"));
        scn.MoveCardsToLocation(bunker, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("deactivate"));
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(bunker.isBlownAway());
    }

    @Test
    public void EndorOperationsIsPlacedOutOfPlayIfBunkerIsBlownAway() {
        var scn = GetScenario();
        scn.StartGame();
        BlowAwayBunker(scn);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("objective"));
    }

    @Test
    public void ImperialOutpostIsPlacedOutOfPlayIfBunkerIsBlownAway() {
        var scn = Flipped();
        BlowAwayBunker(scn);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("objective"));
    }
}
