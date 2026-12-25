package com.gempukku.swccgo.cards.set200.light;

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

/** Anger, Fear, Aggression */
public class Card_200_035_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_35"); // Anger, Fear, Aggression
                }},
                new HashMap<>() {{
                    put("uncertain", "4_151"); // Uncertain Is The Future
                }},
                20, 20,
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
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Anger, Fear, Aggression", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void AngerFearAggressionDeploysWithShieldsUnderItAndPlaysFourOfThemPerGame() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        scn.StartGame();
        assertTrue(scn.IsCardActive(card));
        assertEquals(5, scn.GetStackedCards(card).size());
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (int i = 0; i < 4; ++i) {
            var shield = scn.GetLSCard("s" + i);
            scn.LSUseCardAction(card, "Play a card");
            scn.LSChooseCard(shield);
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, shield);
            scn.DSPass();
        }
        assertEquals(1, scn.GetStackedCards(card).size());
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void AngerFearAggressionOpponentMayNotPlayUncertainUntilEndOfYourFirstTurn() {
        var scn = GetScenario();
        var uncertain = scn.GetDSCard("uncertain");

        scn.StartGame();
        scn.MoveCardsToDSHand(uncertain);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(uncertain));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(uncertain));
    }

    private static final StartingSetup SHIELDS = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("s0", "13_6");
                put("s1", "13_37");
                put("s2", "13_4");
                put("s3", "13_8");
                put("s4", "13_47");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };
}
