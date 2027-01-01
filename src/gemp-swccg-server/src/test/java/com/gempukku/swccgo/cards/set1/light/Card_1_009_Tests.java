package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("figrin", "1_9");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                20, 20,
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
    public void FigrinDanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("figrin").getBlueprint();

        assertEquals("Figrin D'an", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.BITH, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
            add(Keyword.GAMBLER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.FIGRIN_DAN);
        }});
    }

    /** Figrin D'an makes a wager: Light Side draws three times 2, Dark Side twice the given destiny. */
    private VirtualTableScenario Wager(int opponents) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("figrin"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"));
        for (int i = 0; i < 3; ++i)
            scn.PrepareLSDestiny(2);
        for (int i = 0; i < 2; ++i)
            scn.PrepareDSDestiny(opponents);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("figrin"));
        scn.PassAllResponses();
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void FigrinDanWinnerOfWagerMayRetrieveRandomCard() {
        for (boolean yes : new boolean[]{true, false}) {
            var scn = Wager(2);
            if (yes)
                scn.LSChooseYes();
            else
                scn.LSChooseNo();
            scn.PassAllResponses();
            assertEquals(yes, !scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
            assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("vader")));
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("figrin")));
        }
    }

    @Test
    public void FigrinDanOpponentMayWinWager() {
        var scn = Wager(4);
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertFalse(scn.GetDSLostPile().contains(scn.GetDSCard("vader")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
    }

    @Test
    public void FigrinDanTiedWagerRetrievesNothing() {
        var scn = Wager(3);
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("vader")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
    }
}
