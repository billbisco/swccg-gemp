package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Endor: Landing Platform (Docking Bay) */
public class Card_8_166_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lsbay", "1_129"); // Tatooine: Docking Bay 94
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("platform", "8_166"); // Endor: Landing Platform (Docking Bay)
                    put("fett", "5_91"); // Boba Fett
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EndorLandingPlatformStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("platform").getBlueprint();

        assertEquals("Endor: Landing Platform (Docking Bay)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    /** Docking bay transit costs between Landing Platform and Docking Bay 94. */
    private float GetTransitCost(VirtualTableScenario scn, PhysicalCardImpl card, boolean fromPlatform) {
        return scn.game().getModifiersQuerying().getDockingBayTransitCost(scn.gameState(), card, fromPlatform ? scn.GetDSCard("platform") : scn.GetLSCard("lsbay"), fromPlatform ? scn.GetLSCard("lsbay") : scn.GetDSCard("platform"), 0);
    }
    @Test
    public void EndorLandingPlatformDarkSideTransitFromHereCostsOneOrIsFreeIfYourImperialPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("lsbay"));
        scn.MoveLocationToTable(scn.GetDSCard("platform"));
        scn.MoveCardsToLocation(scn.GetDSCard("platform"), scn.GetDSCard("fett"));
        assertEquals(1, GetTransitCost(scn, scn.GetDSCard("fett"), true), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("platform"), scn.GetDSCard("trooper"));
        assertEquals(0, GetTransitCost(scn, scn.GetDSCard("fett"), true), scn.epsilon);
    }
    @Test
    public void EndorLandingPlatformLightSideTransitCostsSevenFromHereAndNineMoreToHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("lsbay"));
        scn.MoveLocationToTable(scn.GetDSCard("platform"));
        scn.MoveCardsToLocation(scn.GetDSCard("platform"), scn.GetLSCard("luke"));
        assertEquals(7, GetTransitCost(scn, scn.GetLSCard("luke"), true), scn.epsilon);
        float base = scn.game().getModifiersQuerying().getDockingBayTransitCost(scn.gameState(), scn.GetLSCard("luke"), scn.GetLSCard("lsbay"), scn.GetLSCard("lsbay"), 0);
        scn.MoveCardsToLocation(scn.GetLSCard("lsbay"), scn.GetLSCard("luke"));
        assertEquals(base + 9, GetTransitCost(scn, scn.GetLSCard("luke"), false), scn.epsilon);
    }
}
