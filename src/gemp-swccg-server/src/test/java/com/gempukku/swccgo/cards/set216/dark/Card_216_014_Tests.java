package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

/** Scarif: Beach */
public class Card_216_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cassian", "206_3"); // Captain Cassian Andor
                    put("speeder", "3_69"); // Snowspeeder
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "216_14"); // Scarif: Beach
                    put("krennic", "207_20"); // Director Orson Krennic
                    put("deathtrooper", "206_10"); // Death Trooper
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
    public void ScarifBeachStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Scarif: Beach", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_16);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ScarifBeachAddsOneToPowerOfKrennicAndDeathTroopersHereOnly() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var krennic = scn.GetDSCard("krennic");
        var deathtrooper = scn.GetDSCard("deathtrooper");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(dsSite, krennic, deathtrooper, trooper);
        int krennicPower = scn.GetPower(krennic);
        int deathtrooperPower = scn.GetPower(deathtrooper);
        scn.MoveCardsToLocation(card, krennic, deathtrooper, trooper);
        assertEquals(krennicPower + 1, scn.GetPower(krennic));
        assertEquals(deathtrooperPower + 1, scn.GetPower(deathtrooper));
        assertEquals(1, scn.GetPower(trooper));
    }

    @Test
    public void ScarifBeachAddsOneToForfeitOfLightSideCombatVehiclesAndSpiesHereOnly() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var cassian = scn.GetLSCard("cassian");
        var speeder = scn.GetLSCard("speeder");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(dsSite, cassian, speeder, luke);
        int cassianForfeit = scn.GetForfeit(cassian);
        int speederForfeit = scn.GetForfeit(speeder);
        scn.MoveCardsToLocation(card, cassian, speeder, luke);
        assertEquals(cassianForfeit + 1, scn.GetForfeit(cassian));
        assertEquals(speederForfeit + 1, scn.GetForfeit(speeder));
        assertEquals(7, scn.GetForfeit(luke));
    }
}
