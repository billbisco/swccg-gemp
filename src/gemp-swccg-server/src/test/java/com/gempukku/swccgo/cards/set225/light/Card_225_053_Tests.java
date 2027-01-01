package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_225_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("objective", "225_53");
                    put("corridor", "225_40");
                    put("hut", "4_89");
                    put("yoda", "4_2");
                    put("disintegrations", "225_55");
                    put("patience", "225_57");
                    put("bespin", "5_76");
                    put("jungle", "4_86");
                    put("chamber", "5_78");
                    put("advice", "7_81");
                    put("hope", "4_44");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.NoLSShields,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MindWhatYouHaveLearnedVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("Mind What You Have Learned", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_25);
            add(Icon.SPECIAL_EDITION);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Ready() {
        var scn = GetScenario();
        scn.StartGame();
        for (var card : new PhysicalCardImpl[]{scn.GetLSCard("corridor"), scn.GetLSCard("hut"), scn.GetLSCard("yoda"), scn.GetLSCard("disintegrations"), scn.GetLSCard("patience")})
            assertTrue(card.getZone().isInPlay());
        return scn;
    }

    /** The Reserve Deck holds the given cards; Light Side uses the action and takes the first one. */
    private void Download(VirtualTableScenario scn, String text, int offered, String card, String... others) {
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (String name : others)
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(name));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(card));
        scn.LSUseCardAction(scn.GetLSCard("objective"), text);
        scn.PassAllResponses();
        assertEquals(offered, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard(card));
        scn.PassAllResponses();
    }

    @Test
    public void MindWhatYouHaveLearnedVDeploysBespinSystemOrCloudCitySite() {
        var scn = Ready();
        Download(scn, "Bespin", 2, "bespin", "chamber");
        assertTrue(scn.GetLSCard("bespin").getZone().isInPlay());
    }

    @Test
    public void MindWhatYouHaveLearnedVDeploysDagobahLocation() {
        var scn = Ready();
        Download(scn, "Dagobah", 1, "jungle", "bespin");
        scn.LSDecided(0);
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("jungle").getZone().isInPlay());
    }

    @Test
    public void MindWhatYouHaveLearnedVDeploysWiseAdviceOrYodasHope() {
        var scn = Ready();
        Download(scn, "Effect", 2, "advice", "hope");
        assertTrue(scn.GetLSCard("advice").getZone().isInPlay());
    }

    @Test
    public void MindWhatYouHaveLearnedVPreventsYourForceDrainsOnDagobah() {
        var scn = Ready();
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(scn.GetLSCard("jungle")));
        assertTrue(scn.LSForceDrainAvailable(scn.GetDSStartingLocation()));
    }

    @Test
    public void MindWhatYouHaveLearnedVMayFlipIfLukeOnDagobahDuringYourTurn() {
        var scn = Ready();
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("objective"), "Flip"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Flip");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("objective").isFlipped());
    }
}
