package com.gempukku.swccgo.cards.set211.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ahch-To: Cliffs */
public class Card_211_047_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_47"); // Ahch-To: Cliffs
                    put("luke", "1_19"); // Luke Skywalker
                    put("projection", "211_51"); // Force Projection
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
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
    public void AhchToCliffsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ahch-To: Cliffs", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_11);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void AhchToCliffsAddsOneToAttritionAgainstDarkSideEverywhereWhileLukeHere() {
        var scn = GetScenario();


        assertEquals(3 + 1, AttritionAgainstDarkSide(scn, true));
    }

    @Test
    public void AhchToCliffsLeavesAttritionAloneWithoutLukeHere() {
        var scn = GetScenario();


        assertEquals(3, AttritionAgainstDarkSide(scn, false));
    }

    @Test
    public void AhchToCliffsMakesForceProjectionImmuneToSenseWithLukeHereOrOutOfPlay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        assertFalse(ImmuneToSense(scn));
        scn.MoveCardsToLocation(card, luke);
        assertTrue(ImmuneToSense(scn));
        scn.MoveOutOfPlay(luke);
        assertTrue(ImmuneToSense(scn));
    }

    private boolean ImmuneToSense(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("projection"), "Sense");
    }

    private int AttritionAgainstDarkSide(VirtualTableScenario scn, boolean lukeHere) {
        var card = scn.GetLSCard("card");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(card);
        if (lukeHere)
            scn.MoveCardsToLocation(card, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(dsSite, scn.GetLSCard("obi"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidDSAttrition();
    }
}
