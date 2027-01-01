package com.gempukku.swccgo.cards.set4.light;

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

public class Card_4_081_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("field", "4_81");
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("tie2", "1_304");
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
    public void AsteroidFieldStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("field").getBlueprint();

        assertEquals("Asteroid Field", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_3, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SECTOR, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("field")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("field")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.LIGHT_FORCE);
            add(Icon.SPACE);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ASTEROID);
        }});
    }

    @Test
    public void AsteroidFieldLightSideControllingMayCancelForceDrainAtRelatedSystem() {
        var scn = GetScenario();
        var field = scn.GetLSCard("field");
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(kessel, tie);
        scn.MoveCardsToLocation(field, xwing);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(kessel);
        scn.LSUseCardAction(field, "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void AsteroidFieldNeedsControlToCancelAForceDrain() {
        var scn = GetScenario();
        var field = scn.GetLSCard("field");
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(kessel, tie);
        scn.MoveCardsToLocation(field, xwing, tie2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(kessel);
        assertFalse(scn.LSCardActionAvailable(field));
    }

    @Test
    public void AsteroidFieldAsteroidRulesLetOpponentDrawAsteroidDestiny() {
        var scn = GetScenario();
        var field = scn.GetLSCard("field");
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(field, xwing, tie);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(tie, "asteroid");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, tie);
    }
}
