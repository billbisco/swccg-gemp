package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("endorGreatForest", "8_74");
                    put("trooper", "1_28");
                    put("scout", "3_16");
                    put("ewok", "8_12");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("biker", "8_92");
                    put("yuzzum", "6_137");
                    put("clearing", "8_164");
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
    public void EndorGreatForestStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("endorGreatForest").getBlueprint();

        assertEquals("Endor: Great Forest", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.ENDOR);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FOREST);
        }});
    }

    private void SetUpForest(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endorGreatForest"));
        scn.MoveLocationToTable(scn.GetDSCard("clearing"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("endorGreatForest"), scn.GetDSCard("clearing")));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        scn.EnsureLSForcePile(5);
    }

    @Test
    public void EndorGreatForestKeepsLandspeedOneDarkSideCharactersHereExceptYuzzumAndScouts() {
        var scn = GetScenario();
        var endorGreatForest = scn.GetLSCard("endorGreatForest");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var biker = scn.GetDSCard("biker");
        var yuzzum = scn.GetDSCard("yuzzum");
        var clearing = scn.GetDSCard("clearing");

        SetUpForest(scn);
        scn.MoveCardsToLocation(endorGreatForest, stormtrooper, biker, yuzzum);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(stormtrooper));
        assertTrue(scn.DSMoveAvailable(biker));
        scn.DSMoveCard(yuzzum, clearing);
        scn.PassAllResponses();
        assertAtLocation(clearing, yuzzum);
    }

    @Test
    public void EndorGreatForestKeepsLandspeedOneLightSideCharactersHereExceptEwoksAndScouts() {
        var scn = GetScenario();
        var endorGreatForest = scn.GetLSCard("endorGreatForest");
        var trooper = scn.GetLSCard("trooper");
        var scout = scn.GetLSCard("scout");
        var ewok = scn.GetLSCard("ewok");
        var clearing = scn.GetDSCard("clearing");

        SetUpForest(scn);
        scn.MoveCardsToLocation(endorGreatForest, trooper, scout, ewok);
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(trooper));
        assertTrue(scn.LSMoveAvailable(scout));
        scn.LSMoveCard(ewok, clearing);
        scn.PassAllResponses();
        assertAtLocation(clearing, ewok);
    }

    @Test
    public void EndorGreatForestLetsCharactersMoveHereNormally() {
        var scn = GetScenario();
        var clearing = scn.GetDSCard("clearing");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var endorGreatForest = scn.GetLSCard("endorGreatForest");

        SetUpForest(scn);
        scn.MoveCardsToLocation(clearing, stormtrooper);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(stormtrooper, endorGreatForest);
        scn.PassAllResponses();
        assertAtLocation(endorGreatForest, stormtrooper);
    }
}
