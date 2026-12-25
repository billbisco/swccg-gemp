package com.gempukku.swccgo.cards.set204.light;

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

/** Jakku: Tuanul Village */
public class Card_204_031_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "204_31"); // Jakku: Tuanul Village
                    put("tekka", "204_7"); // Lor San Tekka
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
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
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Jakku: Tuanul Village", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TuanulVillageRaisesPowerAndLowersDefenseValueOfLorSanTekkaHere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var tekka = scn.GetLSCard("tekka");
        var luke = scn.GetLSCard("luke");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(lsSite, tekka);
        int power = scn.GetPower(tekka);
        int defense = scn.GetDefense(tekka);
        scn.MoveCardsToLocation(card, tekka, luke);
        assertEquals(power + 4, scn.GetPower(tekka));
        assertEquals(defense - 2, scn.GetDefense(tekka));
        assertEquals(3, scn.GetPower(luke));
    }

    @Test
    public void TuanulVillageAddsTwoToDarkSideTotalPowerWithFirstOrderCharacterHere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, stormtrooper, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(card);
        assertEquals(scn.GetPower(stormtrooper) + 2, scn.GetDSTotalPower());
    }

    @Test
    public void TuanulVillageAddsNothingToDarkSideTotalPowerWithoutFirstOrderCharacterHere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, trooper, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(card);
        assertEquals(scn.GetPower(trooper), scn.GetDSTotalPower());
    }
}
