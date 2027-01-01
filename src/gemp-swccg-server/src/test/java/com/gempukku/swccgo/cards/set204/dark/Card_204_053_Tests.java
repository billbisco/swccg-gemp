package com.gempukku.swccgo.cards.set204.dark;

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

/** Jakku: Tuanul Village */
public class Card_204_053_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("poe", "204_8"); // Poe Dameron
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "204_53"); // Jakku: Tuanul Village
                    put("stormtrooper", "204_40"); // First Order Stormtrooper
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
    public void TuanulVillageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jakku: Tuanul Village", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TuanulVillageAddsOneToPowerOfFirstOrderCharactersHereOnly() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(dsSite, stormtrooper);
        int power = scn.GetPower(stormtrooper);
        scn.MoveCardsToLocation(card, stormtrooper, trooper);
        assertEquals(power + 1, scn.GetPower(stormtrooper));
        assertEquals(1, scn.GetPower(trooper));
    }

    @Test
    public void TuanulVillageAddsOneToDefenseValueAndForfeitOfResistanceCharactersHereOnly() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var poe = scn.GetLSCard("poe");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(dsSite, poe);
        int defense = scn.GetDefense(poe);
        assertEquals(6, scn.GetForfeit(poe));
        scn.MoveCardsToLocation(card, poe, luke);
        assertEquals(defense + 1, scn.GetDefense(poe));
        assertEquals(6 + 1, scn.GetForfeit(poe));
        assertEquals(7, scn.GetForfeit(luke));
    }
}
