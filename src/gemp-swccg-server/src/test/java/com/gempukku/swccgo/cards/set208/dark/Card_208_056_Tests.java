package com.gempukku.swccgo.cards.set208.dark;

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

public class Card_208_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("whirl", "6_57");
                    put("trooper", "1_28");
                    put("camp2", "1_131");
                }},
                new HashMap<>() {{
                    put("espa", "208_56");
                    put("junkyard", "12_178");
                    put("stormtrooper", "1_194");
                    put("own", "6_148");
                    put("camp", "1_293");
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
    public void MosEspaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("espa").getBlueprint();

        assertEquals("Tatooine: Mos Espa", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("espa")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("espa")));
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_8);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Whether Sandwhirl at the site makes the stormtrooper there missing. */
    private boolean GoesMissing(String sandwhirl, String place) {
        var scn = GetScenario();
        var espa = scn.GetDSCard("espa");
        var junkyard = scn.GetDSCard("junkyard");
        var camp = scn.GetDSCard("camp");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSCard(place);
        scn.StartGame();
        scn.MoveLocationToTable(espa);
        scn.MoveLocationToTable(junkyard);
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(site, stormtrooper);
        scn.AttachCardsTo(site, sandwhirl.equals("own") ? scn.GetDSCard(sandwhirl) : scn.GetLSCard(sandwhirl));
        scn.SkipToPhase(Phase.CONTROL);
        return stormtrooper.isMissing();
    }

    @Test
    public void MosEspaProtectsDarkSideCharactersHereAndAtJunkyardFromOpponentsSandwhirlOnly() {
        assertFalse(GoesMissing("whirl", "espa"));
        assertFalse(GoesMissing("whirl", "junkyard"));
        assertTrue(GoesMissing("whirl", "camp"));
        assertTrue(GoesMissing("own", "espa"));
    }
}
