package com.gempukku.swccgo.cards.set6.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_085_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("desert", "6_85");
                    put("luke", "1_19");
                    put("special", "8_10");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("specialDS", "8_92");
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
    public void TatooineDesertStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("desert").getBlueprint();

        assertEquals("Tatooine: Desert", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DESERT);
        }});
    }

    @Test
    public void TatooineDesertForceIconsAreCorrect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("desert"));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("desert")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("desert")));
    }

    /** Both sites next to the desert; the given characters at the desert. */
    private VirtualTableScenario GetDesertScenario() {
        var scn = GetScenario();
        var desert = scn.GetLSCard("desert");
        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, scn.GetLSCard("luke"), scn.GetLSCard("special"), scn.GetDSCard("stormtrooper"), scn.GetDSCard("specialDS"));
        assertTrue(scn.IsAdjacentTo(desert, scn.GetDSStartingLocation()));
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(3);
        return scn;
    }

    @Test
    public void TatooineDesertRequiresOneMoreLandspeedFromMostDarkSideCharacters() {
        var scn = GetDesertScenario();
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(scn.GetDSCard("stormtrooper")));
        assertTrue(scn.DSMoveAvailable(scn.GetDSCard("specialDS")));
        scn.DSMoveCard(scn.GetDSCard("specialDS"), scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("specialDS"));
    }

    @Test
    public void TatooineDesertRequiresOneMoreLandspeedFromMostLightSideCharacters() {
        var scn = GetDesertScenario();
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("luke")));
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("special")));
    }

    @Test
    public void TatooineDesertDoesNotHinderMovementToHere() {
        var scn = GetDesertScenario();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(scn.GetDSCard("stormtrooper"), scn.GetLSCard("desert"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("desert"), scn.GetDSCard("stormtrooper"));
    }
}
