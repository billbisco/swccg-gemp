package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_8_075_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trail", "8_75");
                    put("scout", "8_10");
                    put("luke", "1_19");
                    put("bunker", "8_70");
                }},
                new HashMap<>() {{
                    put("forest", "8_162");
                    put("great", "8_165");
                    put("stormtrooper", "1_194");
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
    public void EndorHiddenForestTrailStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("trail").getBlueprint();

        assertEquals("Endor: Hidden Forest Trail", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void EndorHiddenForestTrailForceIconsAreCorrect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("trail"));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("trail")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("trail")));
    }

    /** The trail with two other exterior Endor sites, in Light Side's move phase. */
    private VirtualTableScenario GetMoveScenario(boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("trail"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveLocationToTable(scn.GetDSCard("great"));
        scn.MoveLocationToTable(scn.GetLSCard("bunker"));
        if (occupied)
            scn.MoveCardsToLocation(scn.GetLSCard("trail"), scn.GetDSCard("stormtrooper"));
        scn.EnsureLSForcePile(4);
        return scn;
    }

    @Test
    public void EndorHiddenForestTrailTextIsCanceledWhileDarkSideOccupies() {
        for (boolean occupied : new boolean[]{true, false}) {
            var scn = GetMoveScenario(occupied);
            scn.MoveCardsToLocation(scn.GetLSCard("trail"), scn.GetLSCard("scout"));
            scn.SkipToLSTurn(Phase.MOVE);
            assertEquals(!occupied, scn.LSCardActionAvailable(scn.GetLSCard("trail"), "Move from here"));
        }
    }

    @Test
    public void EndorHiddenForestTrailLetsScoutsMoveToAndFromExteriorEndorSites() {
        var scn = GetMoveScenario(false);
        var trail = scn.GetLSCard("trail");
        var scout = scn.GetLSCard("scout");
        scn.MoveCardsToLocation(trail, scout, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(trail, "Move from here to exterior Endor site");
        scn.LSChooseCard(trail);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("forest"), scn.GetDSCard("great")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("bunker")));
        scn.LSChooseCard(scn.GetDSCard("great"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scout);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("great"), scout);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(trail, "Move from exterior Endor site to here");
        scn.LSChooseCard(scn.GetDSCard("great"));
        scn.LSChooseCard(trail);
        scn.LSChooseCard(scout);
        scn.PassAllResponses();
        assertAtLocation(trail, scout);
    }
}
