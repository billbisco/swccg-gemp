package com.gempukku.swccgo.cards.set216.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_216_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falls", "216_32");
                    put("wookiee", "7_50");
                    put("trooper", "1_28");
                    put("depths", "215_13");
                }},
                new HashMap<>() {{
                    put("imperial", "1_194");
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
    public void KashyyykSacredFallsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("falls").getBlueprint();

        assertEquals("Kashyyyk: Sacred Falls (Forest)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("falls")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("falls")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_16);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FOREST);
        }});
    }

    private int GetMoveCost(String mover) {
        var scn = GetScenario();
        var falls = scn.GetLSCard("falls");
        var depths = scn.GetLSCard("depths");
        scn.StartGame();
        scn.MoveLocationToTable(falls);
        scn.MoveLocationToTable(depths);
        scn.MoveCardsToLocation(falls, scn.GetLSCard(mover));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard(mover), depths);
        scn.PassAllResponses();
        assertAtLocation(depths, scn.GetLSCard(mover));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void KashyyykSacredFallsLetsYourWookieesMoveFromHereForFree() {
        assertEquals(0, GetMoveCost("wookiee"));
        assertEquals(1, GetMoveCost("trooper"));
    }

    @Test
    public void KashyyykSacredFallsCancelsDarkSideForceGenerationHereWhileLightSideOccupiesWithAWookiee() {
        var scn = GetScenario();
        var falls = scn.GetLSCard("falls");
        var wookiee = scn.GetLSCard("wookiee");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(falls);
        scn.MoveCardsToLocation(falls, trooper);
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), falls, scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(falls, wookiee);
        assertEquals(0, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), falls, scn.DS), scn.epsilon);
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), falls, scn.LS), scn.epsilon);
    }
}
