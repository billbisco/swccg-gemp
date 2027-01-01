package com.gempukku.swccgo.cards.set601.dark;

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

/** Knowledge And Defense (V) (Legacy Block 4, 1240_31 / 601_1); text per the Virtual Cards Master List (2014). */
public class Card_601_001_Tests {
    private static final StartingSetup SHIELDS = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("a", "13_51");
                put("b", "13_52");
                put("c", "13_54");
                put("d", "13_61");
                put("e", "13_63");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("recoil", "4_58");
                }},
                new HashMap<>() {{
                    put("kad", "601_1");
                    put("interrupt", "1_234");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                SHIELDS,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KnowledgeAndDefenseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("kad").getBlueprint();
        
        assertEquals("Knowledge And Defense", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
    public void KnowledgeAndDefenseVTextIsTheMasterListText() {
        var card = GetScenario().GetDSCard("kad").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertEquals("Deploy on table with up to 15 cards from outside your deck face-down under here. Four times per game, may play a Defensive Shield from here (as if from hand). Unless canceling your Interrupt, opponent may not play Recoil In Fear until the end of your first turn.", card.getGameText());
    }

    @Test
    public void KnowledgeAndDefenseVPlaysOnlyDefensiveShieldsFromUnderItFourTimesPerGame() {
        var scn = GetScenario();
        var kad = scn.GetDSCard("kad");
        var interrupt = scn.GetDSCard("interrupt");

        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, kad);
        //a card placed under it that is no Defensive Shield may not be played from here
        scn.StackCardsOn(kad, interrupt);
        scn.SkipToDSTurn(Phase.DEPLOY);
        for (var shield : List.of("a", "b", "c", "d")) {
            assertTrue(scn.DSCardActionAvailable(kad, "Play a Defensive Shield"));
            scn.DSUseCardAction(kad, "Play a Defensive Shield");
            assertFalse(scn.DSHasCardChoiceAvailable(interrupt));
            scn.DSChooseCard(scn.GetDSCard(shield));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard(shield));
            scn.LSPass();
        }
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetDSCard("e"));
        assertFalse(scn.DSCardActionAvailable(kad, "Play a Defensive Shield"));
    }

    @Test
    public void OpponentMayNotPlayRecoilInFearUntilTheEndOfYourFirstTurn() {
        //test1: during your first turn opponent may not play it
        //test2: during opponent's next turn they may, and it resolves
        var scn = GetScenario();
        var recoil = scn.GetLSCard("recoil");

        scn.StartGame();
        scn.MoveCardsToLSHand(recoil, scn.GetLSFiller(1));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(1, scn.GetDSTurnCount());
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(recoil)); //test1

        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(recoil)); //test2
        scn.LSPlayCard(recoil);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, recoil); //test2
    }
}
