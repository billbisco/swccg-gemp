package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("supremacy", "225_27");
                    put("snoke", "209_39");
                    put("fleet", "225_34");
                    put("dqar", "211_19");
                    put("tie", "1_304");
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
    public void SupremacyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("supremacy").getBlueprint();

        assertEquals("Supremacy", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(13, card.getPower(), scn.epsilon);
        assertEquals(10, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getHyperspeed(), scn.epsilon);
        assertEquals(16, card.getDeployCost(), scn.epsilon);
        assertEquals(16, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_25);
            add(Icon.STARSHIP);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_VII);
            add(Icon.FIRST_ORDER);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void SupremacyIsImmuneToAttritionLessThanTenOrTwelveWithSnokeAboard() {
        var scn = GetScenario();
        var supremacy = scn.GetDSCard("supremacy");
        var snoke = scn.GetDSCard("snoke");
        var dqar = scn.GetDSCard("dqar");

        scn.StartGame();
        scn.MoveLocationToTable(dqar);
        scn.MoveCardsToLocation(dqar, supremacy);
        assertEquals(10, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), supremacy), scn.epsilon);
        scn.BoardAsPassenger(supremacy, snoke);
        assertEquals(12, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), supremacy), scn.epsilon);
        assertFalse(scn.IsImmuneToAttrition(supremacy));
    }

    @Test
    public void SupremacyIsImmuneToAttritionWhileTrackedFleetHere() {
        var scn = GetScenario();
        var supremacy = scn.GetDSCard("supremacy");
        var fleet = scn.GetDSCard("fleet");
        var dqar = scn.GetDSCard("dqar");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(dqar);
        scn.MoveCardsToLocation(dqar, supremacy, tie);
        scn.AttachCardsTo(dqar, fleet);
        assertTrue(scn.IsImmuneToAttrition(supremacy));
        assertFalse(scn.IsImmuneToAttrition(tie));
    }
}
