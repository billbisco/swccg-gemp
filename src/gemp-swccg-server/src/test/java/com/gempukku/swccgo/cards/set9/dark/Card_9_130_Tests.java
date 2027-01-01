package com.gempukku.swccgo.cards.set9.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_130_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("overseeing", "9_130");
                    put("emperor", "9_109");
                    put("stormtrooper", "1_194");
                    put("ponda", "1_190");
                    put("camp", "1_293");
                    put("vader", "1_168");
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
    public void OverseeingItPersonallyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("overseeing").getBlueprint();

        assertEquals("Overseeing It Personally", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void OverseeingItPersonallyDeploysOnlyOnEmperor() {
        var scn = GetScenario();
        var overseeing = scn.GetDSCard("overseeing");
        var emperor = scn.GetDSCard("emperor");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToDSHand(overseeing);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(overseeing));
        scn.MoveCardsToLocation(site, emperor);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(overseeing);
        scn.DSChooseCard(emperor);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(emperor, overseeing));
    }

    /** Dark Side's Force drain at the site next to Emperor's with the given character there. */
    private int DrainAtRelatedSite(String character, boolean emperorControls) {
        var scn = GetScenario();
        var overseeing = scn.GetDSCard("overseeing");
        var emperor = scn.GetDSCard("emperor");
        var camp = scn.GetDSCard("camp");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(site, emperor);
        if (!emperorControls) scn.MoveCardsToLocation(site, trooper);
        scn.AttachCardsTo(emperor, overseeing);
        scn.MoveCardsToLocation(camp, scn.GetDSCard(character));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(camp);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void OverseeingItPersonallyAddsOneToForceDrainAtRelatedSiteWhereImperialPresent() {
        assertEquals(DrainAtRelatedSite("ponda", true) + 1, DrainAtRelatedSite("stormtrooper", true));
    }

    @Test
    public void OverseeingItPersonallyAddsNothingWhenOwnerDoesNotControlEmperorsSite() {
        assertEquals(DrainAtRelatedSite("ponda", true), DrainAtRelatedSite("stormtrooper", false));
    }
}
