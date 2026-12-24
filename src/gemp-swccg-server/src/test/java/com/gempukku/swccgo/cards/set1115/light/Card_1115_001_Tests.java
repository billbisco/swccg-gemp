package com.gempukku.swccgo.cards.set1115.light;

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

public class Card_1115_001_Tests {
    private static final StartingSetup OutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("shield1", "13_1");
                put("shield2", "13_3");
                put("shield3", "13_4");
                put("shield4", "13_6");
                put("shield5", "13_8");
                put("shield6", "13_15");
                put("shield7", "13_16");
                put("shield8", "13_22");
                put("shield9", "13_30");
                put("shield10", "13_35");
                put("shield11", "13_37");
                put("professor", "1109_22");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1115_1");
                }},
                new HashMap<>() {{
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                OutsideDeck,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AngerFearAggressionVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("card").getBlueprint();
        assertEquals("Anger, Fear, Aggression", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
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

    private static final String PLAY = "Play a Defensive Shield or The Professor";

    /** Deploys the Starting Effect from hand and stacks its 12 cards. */
    private VirtualTableScenario withTwelveCardsUnderIt() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        for (int i = 1; i <= 11; i++) {
            scn.StackCardsFaceDownOn(card, scn.GetLSCard("shield" + i));
        }
        scn.StackCardsFaceDownOn(card, scn.GetLSCard("professor"));
        return scn;
    }

    private void play(VirtualTableScenario scn, String name) {
        scn.LSUseCardAction(scn.GetLSCard("card"), PLAY);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard(name)));
        scn.LSChooseCard(scn.GetLSCard(name));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard(name));
        scn.DSPass();
    }

    @Test
    public void AngerFearAggressionVPlaysThreeCardsFromUnderItPerGameIncludingTheProfessorOutsideDeployPhase() {
        var scn = withTwelveCardsUnderIt();
        scn.SkipToLSTurn(Phase.CONTROL);
        play(scn, "shield1");
        play(scn, "professor");
        play(scn, "shield2");
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), PLAY));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), PLAY));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("shield3")));
    }
}
