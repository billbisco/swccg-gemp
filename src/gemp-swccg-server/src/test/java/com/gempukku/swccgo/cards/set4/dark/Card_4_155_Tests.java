package com.gempukku.swccgo.cards.set4.dark;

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

public class Card_4_155_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                    put("xwing2", "1_146");
                }},
                new HashMap<>() {{
                    put("field", "4_155");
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
    public void AsteroidFieldStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("field").getBlueprint();

        assertEquals("Asteroid Field", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_3, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SECTOR, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("field")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("field")));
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
    public void AsteroidFieldDarkSideControllingMayCancelForceDrainAtRelatedSystem() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");
        var field = scn.GetDSCard("field");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(kessel, xwing);
        scn.MoveCardsToLocation(field, tie);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(kessel);
        scn.DSUseCardAction(field, "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void AsteroidFieldNeedsControlToCancelAForceDrain() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");
        var xwing2 = scn.GetLSCard("xwing2");
        var field = scn.GetDSCard("field");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(kessel, xwing);
        scn.MoveCardsToLocation(field, tie, xwing2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(kessel);
        assertFalse(scn.DSCardActionAvailable(field));
    }

    @Test
    public void AsteroidFieldAsteroidRulesLetOpponentDrawAsteroidDestiny() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");
        var field = scn.GetDSCard("field");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(field, xwing, tie);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(xwing, "asteroid");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, xwing);
    }
}
