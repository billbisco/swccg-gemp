package com.gempukku.swccgo.cards.set1115.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_052_Tests {
    private static final StartingSetup OutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("shield1", "13_51");
                put("shield2", "13_52");
                put("shield3", "13_54");
                put("shield4", "13_61");
                put("shield5", "13_63");
                put("shield6", "13_66");
                put("shield7", "13_68");
                put("shield8", "13_72");
                put("shield9", "13_78");
                put("shield10", "13_81");
                put("shield11", "13_84");
                put("restrictedAccess", "1111_28");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "1115_52");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                OutsideDeck,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KnowledgeAndDefenseVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("card").getBlueprint();
        assertEquals("Knowledge And Defense", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, bp.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private static final String PLAY = "Play a Defensive Shield or Restricted Access";

    /** Deploys the Starting Effect from hand and stacks its 12 cards. */
    private VirtualTableScenario withTwelveCardsUnderIt() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        for (int i = 1; i <= 11; i++) {
            scn.StackCardsFaceDownOn(card, scn.GetDSCard("shield" + i));
        }
        scn.StackCardsFaceDownOn(card, scn.GetDSCard("restrictedAccess"));
        return scn;
    }

    private void play(VirtualTableScenario scn, String name) {
        scn.DSUseCardAction(scn.GetDSCard("card"), PLAY);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard(name)));
        scn.DSChooseCard(scn.GetDSCard(name));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard(name));
        scn.LSPass();
    }

    @Test
    public void KnowledgeAndDefenseVPlaysThreeCardsFromUnderItPerGameIncludingRestrictedAccessOutsideDeployPhase() {
        var scn = withTwelveCardsUnderIt();
        scn.SkipToDSTurn(Phase.CONTROL);
        play(scn, "shield1");
        play(scn, "restrictedAccess");
        play(scn, "shield2");
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), PLAY));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), PLAY));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetDSCard("shield3")));
    }
}
