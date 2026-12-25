package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Scarif: Landing Pad Five (Docking Bay) */
public class Card_216_017_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "216_17"); // Scarif: Landing Pad Five (Docking Bay)
                    put("bay", "1_297"); // Yavin 4: Docking Bay
                    put("krennic", "207_20"); // Director Orson Krennic
                    put("trooper", "1_194"); // Stormtrooper
                    put("gate", "216_18"); // Shield Gate
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ScarifLandingPadFiveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Scarif: Landing Pad Five (Docking Bay)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PLANET);
            add(Icon.EXTERIOR_SITE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_16);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    @Test
    public void ScarifLandingPadFiveDarkSideTransitFromHereRequiresOneForceOrIsFreeWithImperialLeaderHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        assertEquals(1, scn.game().getModifiersQuerying().getDockingBayTransitCost(scn.gameState(), scn.GetDSCard("trooper"), scn.GetDSCard("card"), scn.GetDSCard("bay"), 0), VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("krennic"));
        assertEquals(0, scn.game().getModifiersQuerying().getDockingBayTransitCost(scn.gameState(), scn.GetDSCard("trooper"), scn.GetDSCard("card"), scn.GetDSCard("bay"), 0), VirtualTableScenario.epsilon);
    }

    @Test
    public void ScarifLandingPadFiveLightSideTransitFromHereRequiresThreeForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        assertEquals(3, scn.game().getModifiersQuerying().getDockingBayTransitCost(scn.gameState(), scn.GetLSCard("luke"), scn.GetDSCard("card"), scn.GetDSCard("bay"), 0), VirtualTableScenario.epsilon);
    }

    @Test
    public void ScarifLandingPadFiveLightSideTransitFromHereRequiresSevenForceWithShieldGateOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("gate"));
        assertEquals(7, scn.game().getModifiersQuerying().getDockingBayTransitCost(scn.gameState(), scn.GetLSCard("luke"), scn.GetDSCard("card"), scn.GetDSCard("bay"), 0), VirtualTableScenario.epsilon);
    }
}
