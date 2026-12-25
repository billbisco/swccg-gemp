package com.gempukku.swccgo.cards.set226.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "216_23");
                    put("luke", "1_19");
                    put("kachirho", "215_14");
                    put("homestead", "216_46");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                }},
                20, 20,
                HutStart(),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ChewiesHutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hut").getBlueprint();

        assertEquals("Kashyyyk: Chewie's Hut", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("hut")));
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("hut")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_26);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static StartingSetup HutStart() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("hut", "226_17"); // Kashyyyk: Chewie's Hut
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.LSChooseCard(scn.GetLSCard("hut"));
            }
        };
    }

    @Test
    public void ChewiesHutTakesWookieeIntoHandOncePerGame() {
        var scn = GetScenario();
        var hut = scn.GetLSCard("hut");
        var chewie = scn.GetLSCard("chewie");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(chewie, luke);
        scn.LSUseCardAction(hut, "Take Wookiee into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(chewie);
        scn.PassAllResponses();
        assertInHand(chewie);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(hut));
    }

    @Test
    public void ChewiesHutAllowsNoForceDrainsWhileWookieeHomesteadOnTable() {
        var scn = GetScenario();
        var hut = scn.GetLSCard("hut");
        var kachirho = scn.GetLSCard("kachirho");
        var homestead = scn.GetLSCard("homestead");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.MoveLocationToTable(kachirho);
        scn.MoveCardsToLocation(hut, stormtrooper);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(hut));

        scn.AttachCardsTo(kachirho, homestead);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSForceDrainAvailable(hut));
    }
}
