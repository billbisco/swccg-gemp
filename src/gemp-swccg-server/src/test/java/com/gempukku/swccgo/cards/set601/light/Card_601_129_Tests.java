package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

public class Card_601_129_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cell", "601_129");
                    put("artoo", "2_14");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void Cell2187StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cell").getBlueprint();

        assertEquals("Cell 2187", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAN_RELEASE_CAPTIVES);
        }});
    }

    @Test
    public void Cell2187DeploysSpyR2D2FromReserveDeckForFreeOncePerGame() {
        var scn = GetScenario();
        var cell = scn.GetLSCard("cell");
        var artoo = scn.GetLSCard("artoo");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(cell);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(artoo);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(cell, "Deploy spy R2-D2");
        scn.PassAllResponses();
        scn.LSChooseCard(artoo);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, artoo);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void Cell2187ReleasesCaptiveLeiaWithR2D2ForOneForceDuringControlPhase() {
        var scn = GetScenario();
        var cell = scn.GetLSCard("cell");
        var artoo = scn.GetLSCard("artoo");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(cell);
        scn.MoveCardsToLocation(site, vader, leia);
        scn.CaptureCardWith(vader, leia);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(cell, "Release"));

        scn.MoveCardsToLocation(site, artoo);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(cell, "Release");
        scn.PassAllResponses();
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertFalse(leia.isCaptive());
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }
}
