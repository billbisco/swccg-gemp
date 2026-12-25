package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_117_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("xwing", "1_146");
                    put("farship", "1_146");
                    put("bespin", "5_76");
                    put("clouds", "5_85");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("card", "5_117");
                    put("platform", "5_169");
                    put("tie", "1_304");
                    put("cc", "5_165");
                }},
                60, 60,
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
    public void ForcedLandingStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Forced Landing", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void target(VirtualTableScenario scn, PhysicalCardImpl starfighter) {
        var bespin = scn.GetLSCard("bespin");
        var kessel = scn.GetLSCard("kessel");
        var clouds = scn.GetLSCard("clouds");
        var platform = scn.GetDSCard("platform");
        var falcon = scn.GetLSCard("falcon");
        var tie = scn.GetDSCard("tie");
        var han = scn.GetLSCard("han");
        var xwing = scn.GetLSCard("xwing");
        var farship = scn.GetLSCard("farship");
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(clouds);
        scn.MoveLocationToTable(platform);
        scn.MoveCardsToLocation(bespin, falcon, tie);
        scn.BoardAsPilot(falcon, han);
        scn.MoveCardsToLocation(clouds, xwing);
        scn.MoveCardsToLocation(kessel, farship);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(platform);
        assertTrue(scn.DSHasCardChoicesAvailable(falcon, xwing));
        assertFalse(scn.DSHasCardChoiceAvailable(farship));
        assertFalse(scn.DSHasCardChoiceAvailable(tie));
        scn.DSChooseCard(starfighter);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(platform, card));
    }

    @Test
    public void ForcedLandingIsCanceledWhenReachedByTarget() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var platform = scn.GetDSCard("platform");
        var card = scn.GetDSCard("card");

        target(scn, xwing);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(xwing, "Land");
        scn.LSChooseCard(platform);
        scn.PassAllResponses();
        assertAtLocation(platform, xwing);
        assertInZone(Zone.LOST_PILE, card);
    }

    @Test
    public void ForcedLandingKeepsTargetFromMovingAway() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var bespin = scn.GetLSCard("bespin");
        var farship = scn.GetLSCard("farship");

        target(scn, falcon);
        scn.LSActivateForceCheat(8);
        scn.MoveCardsToLocation(bespin, farship);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSCardActionAvailable(farship, "hyperspeed"));
        assertFalse(scn.LSCardActionAvailable(falcon, "hyperspeed"));
    }
}
