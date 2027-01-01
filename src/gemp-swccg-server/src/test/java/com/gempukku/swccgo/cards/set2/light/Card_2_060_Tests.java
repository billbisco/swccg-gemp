package com.gempukku.swccgo.cards.set2.light;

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

public class Card_2_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("clakdor", "2_60");
                    put("xwing", "1_146");
                    put("figrin", "1_9");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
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
    public void ClakdorVIIStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("clakdor").getBlueprint();

        assertEquals("Clak'dor VII", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals("If you occupy, each Bith character is destiny +2.", card.getLocationLightSideGameText());
        assertEquals("If you control, each Bith character is destiny -1 and Ghhhk is power +2 in battles at a holosite.", card.getLocationDarkSideGameText());
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ClakdorVIIChangesDestinyOfBithCharacters() {
        var scn = GetScenario();
        var clakdor = scn.GetLSCard("clakdor");
        var xwing = scn.GetLSCard("xwing");
        var figrin = scn.GetLSCard("figrin");
        var luke = scn.GetLSCard("luke");
        var tie = scn.GetDSCard("tie");
        var mq = scn.game().getModifiersQuerying();

        scn.StartGame();
        scn.MoveLocationToTable(clakdor);
        scn.MoveCardsToLSHand(figrin, luke);
        assertEquals(2, mq.getDestiny(scn.gameState(), figrin), scn.epsilon);

        //test1: Dark Side controls
        scn.MoveCardsToLocation(clakdor, tie);
        assertEquals(2 - 1, mq.getDestiny(scn.gameState(), figrin), scn.epsilon); //test1

        //test2: both occupy
        scn.MoveCardsToLocation(clakdor, xwing);
        assertEquals(2 + 2, mq.getDestiny(scn.gameState(), figrin), scn.epsilon); //test2
        assertEquals(1, mq.getDestiny(scn.gameState(), luke), scn.epsilon); //test2
    }
}
