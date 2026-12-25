package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_281_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("alderaan", "1_281");
                    put("deathStar", "2_143");
                    put("room", "1_287");
                    put("corridor", "1_284");
                    put("tie", "1_304");
                    put("tk1", "1_194");
                    put("tk2", "1_194");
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
    public void AlderaanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("alderaan").getBlueprint();

        assertEquals("Alderaan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(2, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AlderaanForceDrainIsPlusOneForEachDeathStarSiteYouControl() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("alderaan"));
        scn.MoveLocationToTable(scn.GetDSCard("deathStar"));
        scn.MoveLocationToTable(scn.GetDSCard("room"));
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetDSCard("alderaan"), scn.GetDSCard("tie"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("alderaan"), scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("room"), scn.GetDSCard("tk1"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("alderaan"), scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetDSCard("tk2"));
        assertEquals(3, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("alderaan"), scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetLSCard("rebel"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("alderaan"), scn.DS), scn.epsilon);
    }
}
