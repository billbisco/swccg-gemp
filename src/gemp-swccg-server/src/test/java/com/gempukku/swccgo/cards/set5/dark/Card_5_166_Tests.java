package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

/** Cloud City: Carbonite Chamber */
public class Card_5_166_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "5_166");
                    put("freezing", "5_114");
                    put("console", "5_107");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloudCityCarboniteChamberDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Cloud City: Carbonite Chamber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.CLOUD_CITY);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    /** Vader is here with Luke captive, and a Rebel Trooper if contested; Carbon-Freezing (frozen if more than 10, lost if less than 5) draws this destiny. */
    private VirtualTableScenario GetFreezing(boolean contested, boolean withConsole, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("freezing"));
        if (withConsole)
            scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("console"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        if (contested)
            scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("freezing"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void CloudCityCarboniteChamberDarkAddsTwoToCarbonFreezingDestinyIfYouControl() {
        //Carbonite Chamber Console adds 3: 6 + 3 + 2 is more than 10, 5 + 3 + 2 is not
        assertTrue(GetFreezing(false, true, 6).GetLSCard("luke").isFrozen());
        assertFalse(GetFreezing(false, true, 5).GetLSCard("luke").isFrozen());
    }

    @Test
    public void CloudCityCarboniteChamberDarkSubtractsTwoFromOpponentsCarbonFreezingDestinyIfLightSideOccupies() {
        //6 - 2 is less than 5, 7 - 2 is not
        var lost = GetFreezing(true, false, 6);
        assertTrue(lost.GetLSLostPile().contains(lost.GetLSCard("luke")));
        var kept = GetFreezing(true, false, 7);
        assertTrue(kept.GetLSCard("luke").isCaptive());
    }
}
