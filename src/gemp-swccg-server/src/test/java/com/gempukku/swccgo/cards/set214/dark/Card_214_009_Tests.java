package com.gempukku.swccgo.cards.set214.dark;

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

public class Card_214_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("steadfast", "214_9");
                    put("jakku", "204_51");
                    put("tatooine", "1_289");
                    put("kijimi", "214_6");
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
    public void SteadfastStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("steadfast").getBlueprint();

        assertEquals("Steadfast", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(9, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_14);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.FIRST_ORDER);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void SteadfastEqualizesForceIconsWhileAloneAtAnEpisodeVIISystem() {
        var scn = GetScenario();
        var steadfast = scn.GetDSCard("steadfast");
        var jakku = scn.GetDSCard("jakku");

        scn.StartGame();
        scn.MoveLocationToTable(jakku);
        int dark = scn.GetDSIconsOnLocation(jakku);
        int light = scn.GetLSIconsOnLocation(jakku);
        assertFalse(dark == light);
        assertEquals(dark, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), jakku, scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(jakku, steadfast);
        assertEquals(Math.max(dark, light), scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), jakku, scn.DS), scn.epsilon);
        assertEquals(Math.max(dark, light), scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), jakku, scn.LS), scn.epsilon);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), steadfast), scn.epsilon);
    }
}
