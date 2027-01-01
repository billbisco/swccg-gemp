package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Lando Calrissian */
public class Card_5_005o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_5o"); // Lando Calrissian
                    put("falcon", "1_143"); // Millennium Falcon
                    put("red5", "2_71"); // Red 5
                    put("speeder", "3_69"); // Snowspeeder
                    put("incinerator", "5_81"); // Cloud City: Incinerator
                    put("sabacc", "5_39"); // Cloud City Sabacc
                    put("four", "1_71"); // Alter
                    put("five", "2_53"); // Let The Wookiee Win
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                new StartingSetup.StartingLocation("5_79"),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LandoCalrissianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lando Calrissian", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CLOUD_CITY);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
        }});
        assertTrue(card.hasPersona(Persona.LANDO));
    }

    @Test
    public void LandoCalrissianAddsThreeToPowerOfFalcon() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var falcon = scn.GetLSCard("falcon");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, falcon);
        scn.BoardAsPilot(falcon, card);
        assertEquals(3 + 3, scn.GetPower(falcon));
    }

    @Test
    public void LandoCalrissianAddsTwoToPowerOfOtherStarship() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var red5 = scn.GetLSCard("red5");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, red5);
        scn.BoardAsPilot(red5, card);
        assertEquals(3 + 2, scn.GetPower(red5));
    }

    @Test
    public void LandoCalrissianAddsNoPowerToVehicle() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var speeder = scn.GetLSCard("speeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder);
        scn.BoardAsPilot(speeder, card);
        assertEquals(3, scn.GetPower(speeder));
    }

    @Test
    public void LandoCalrissianIsPowerPlusOneForEachCloudCityLocationControlled() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var incinerator = scn.GetLSCard("incinerator");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(dsSite, card);
        assertEquals(2, scn.GetPower(card));
        scn.MoveCardsToLocation(incinerator, scn.GetLSFiller(1));
        assertEquals(2 + 1, scn.GetPower(card));
        scn.MoveCardsToLocation(incinerator, trooper);
        assertEquals(2, scn.GetPower(card));
    }

    @Test
    public void LandoCalrissianMayAddOneToSabaccTotal() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        PlaySabacc(scn);
        scn.LSUseCardAction(card, "Add 1");
        assertEquals(4 + 5 + 1, scn.GetLSSabaccTotal());
    }

    @Test
    public void LandoCalrissianMaySubtractOneFromSabaccTotal() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        PlaySabacc(scn);
        scn.LSUseCardAction(card, "Subtract 1");
        assertEquals(4 + 5 - 1, scn.GetLSSabaccTotal());
    }

    private void PlaySabacc(VirtualTableScenario scn) {
        var card = scn.GetLSCard("card");
        var sabacc = scn.GetLSCard("sabacc");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), card);
        scn.MoveCardsToLSHand(sabacc);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("four"), scn.GetLSCard("five"));
        scn.LSPlayCard(sabacc);
        scn.LSChooseCard(card);
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.LSChooseNo();
        scn.DSPass();
        assertEquals(4 + 5, scn.GetLSSabaccTotal());
    }
}
