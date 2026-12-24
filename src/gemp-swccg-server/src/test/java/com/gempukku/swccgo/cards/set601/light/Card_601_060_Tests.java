package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_601_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hut", "601_60");
                    put("communing", "2273_33");
                    put("obi", "1_21");
                    put("fleet", "7_73");
                    put("planners", "1_60");
                    put("warroom", "1_139");
                }},
                new HashMap<>(),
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

    /** The Hut and Communing with Obi-Wan stacked on it are on table; it is Light Side's deploy phase. */
    private void SkipToDeployPhase(VirtualTableScenario scn) {
        var hut = scn.GetLSCard("hut");
        var communing = scn.GetLSCard("communing");
        var obi = scn.GetLSCard("obi");
        var fleet = scn.GetLSCard("fleet");
        var planners = scn.GetLSCard("planners");
        var warroom = scn.GetLSCard("warroom");
        scn.MoveLocationToTable(hut);
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToLSSideOfTable(communing);
        scn.StackCardsOn(communing, obi);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(fleet, planners);
    }

    @Test
    public void ObiWansHutLightSideDeploysEffectWithRebelInTitleFromReserveDeckOnlyOncePerTurn() {
        var scn = GetScenario();
        //test1: an Effect with 'Rebel' in its title
        //test2: not twice in a turn
        //test3: again next turn
        var hut = scn.GetLSCard("hut");
        var fleet = scn.GetLSCard("fleet");

        scn.StartGame();
        SkipToDeployPhase(scn);
        scn.LSUseCardAction(hut);
        assertEquals(2, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(fleet);
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(hut)); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(hut)); //test3
    }

    @Test
    public void ObiWansHutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var hut = scn.GetLSCard("hut");

        scn.StartGame();
        var card = hut.getBlueprint();
        assertEquals("Tatooine: Obi-Wan's Hut", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, scn.GetDSIconsOnLocation(hut));
        assertEquals(2, scn.GetLSIconsOnLocation(hut));
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
}
