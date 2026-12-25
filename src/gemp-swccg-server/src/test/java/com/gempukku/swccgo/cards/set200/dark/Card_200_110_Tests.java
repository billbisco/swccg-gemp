package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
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

/** Knowledge And Defense */
public class Card_200_110_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("recoil", "4_58"); // Recoil In Fear
                }},
                new HashMap<>() {{
                    put("card", "200_110"); // Knowledge And Defense
                }},
                20, 20,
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
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Knowledge And Defense", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void KnowledgeAndDefenseDeploysWithShieldsUnderItAndPlaysFourOfThemPerGame() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        scn.StartGame();
        assertTrue(scn.IsCardActive(card));
        assertEquals(5, scn.GetStackedCards(card).size());
        scn.SkipToPhase(Phase.DEPLOY);
        for (int i = 0; i < 4; ++i) {
            var shield = scn.GetDSCard("s" + i);
            scn.DSUseCardAction(card, "Play a card");
            scn.DSChooseCard(shield);
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, shield);
            scn.LSPass();
        }
        assertEquals(1, scn.GetStackedCards(card).size());
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card));
    }

    @Test
    public void KnowledgeAndDefenseOpponentMayNotPlayRecoilUntilEndOfYourFirstTurn() {
        var scn = GetScenario();
        var recoil = scn.GetLSCard("recoil");

        scn.StartGame();
        scn.MoveCardsToLSHand(recoil);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(recoil));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(recoil));
    }

    private static final StartingSetup SHIELDS = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("s0", "13_52");
                put("s1", "13_54");
                put("s2", "13_61");
                put("s3", "13_81");
                put("s4", "13_86");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };
}
