package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Anger, Fear, Aggression (V) (Legacy Block 4, 1240_78 / 601_39); text per the Virtual Cards Master List (2014). */
public class Card_601_039_Tests {
    private static final StartingSetup SHIELDS = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("a", "13_1");
                put("b", "13_3");
                put("c", "13_4");
                put("d", "13_6");
                put("e", "13_8");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("afa", "601_39");
                    put("interrupt", "1_105");
                }},
                new HashMap<>() {{
                    put("uitf", "4_151");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                SHIELDS,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AngerFearAggressionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("afa").getBlueprint();
        
        assertEquals("Anger, Fear, Aggression", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AngerFearAggressionVTextIsTheMasterListText() {
        var card = GetScenario().GetLSCard("afa").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertEquals("Deploy on table with up to 15 cards from outside your deck face-down under here. Four times per game, may play a Defensive Shield from here (as if from hand). Unless canceling your Interrupt, opponent may not play Uncertain Is The Future until the end of your first turn.", card.getGameText());
    }

    @Test
    public void AngerFearAggressionVPlaysOnlyDefensiveShieldsFromUnderItFourTimesPerGame() {
        var scn = GetScenario();
        var afa = scn.GetLSCard("afa");
        var interrupt = scn.GetLSCard("interrupt");

        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, afa);
        //a card placed under it that is no Defensive Shield may not be played from here
        scn.StackCardsOn(afa, interrupt);
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (var shield : List.of("a", "b", "c", "d")) {
            assertTrue(scn.LSCardActionAvailable(afa, "Play a Defensive Shield"));
            scn.LSUseCardAction(afa, "Play a Defensive Shield");
            assertFalse(scn.LSHasCardChoiceAvailable(interrupt));
            scn.LSChooseCard(scn.GetLSCard(shield));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard(shield));
            scn.DSPass();
        }
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetLSCard("e"));
        assertFalse(scn.LSCardActionAvailable(afa, "Play a Defensive Shield"));
    }

    @Test
    public void OpponentMayNotPlayUncertainIsTheFutureUntilTheEndOfYourFirstTurn() {
        //test1: during your first turn opponent may not play it
        //test2: during opponent's next turn they may, and it resolves
        var scn = GetScenario();
        var uitf = scn.GetDSCard("uitf");

        scn.StartGame();
        scn.MoveCardsToDSHand(uitf, scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(1, scn.GetLSTurnCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(uitf)); //test1

        scn.EnsureDSForcePile(5);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(uitf)); //test2
        scn.DSPlayCard(uitf);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, uitf); //test2
    }
}
