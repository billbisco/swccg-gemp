package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_223_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("perimeter", "223_38");
                    put("trooper", "3_6");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("tk", "1_194");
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
    public void HothDefensivePerimeterVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("perimeter").getBlueprint();

        assertEquals("Hoth: Defensive Perimeter (3rd Marker)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.VIRTUAL_SET_23);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MARKER_3);
        }});
    }

    @Test
    public void HothDefensivePerimeterVDarkSideForceGenerationIsPlusOneIfItOccupies() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("perimeter"), scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetDSCard("tk"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("perimeter"), scn.DS), scn.epsilon);
    }

    @Test
    public void HothDefensivePerimeterVLightSideMayActivateOneForceDuringOpponentsTurnWithHothCharacter() {
        for (String who : new String[]{"trooper", "rebel"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
            scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard(who));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPass();
            assertEquals(who.equals("trooper"), scn.LSCardActionAvailable(scn.GetLSCard("perimeter")));
            if (who.equals("trooper")) {
                int force = scn.GetLSForcePileCount();
                scn.LSUseCardAction(scn.GetLSCard("perimeter"));
                scn.PassAllResponses();
                assertEquals(force + 1, scn.GetLSForcePileCount());
            }
        }
    }
}
