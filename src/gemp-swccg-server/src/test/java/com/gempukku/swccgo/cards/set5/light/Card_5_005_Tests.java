package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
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

/** Lando Calrissian */
public class Card_5_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_5"); // Lando Calrissian
                    put("falcon", "1_143"); // Millennium Falcon
                    put("red5", "2_71"); // Red 5
                    put("tatooine", "1_127"); // Tatooine
                    put("incinerator", "5_81"); // Cloud City: Incinerator
                    put("sabacc", "5_39"); // Cloud City Sabacc
                    put("four", "1_71"); // Alter
                    put("five", "2_53"); // Let The Wookiee Win
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LandoCalrissianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lando Calrissian", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LANDO);
        }});
    }

    @Test
    public void LandoCalrissianAddsTwoToPowerOfAnythingHePilotsOrThreeIfFalcon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("falcon")));
    }
    @Test
    public void LandoCalrissianAddsTwoToPowerOfOtherStarshipHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("red5"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("red5")));
    }
    @Test
    public void LandoCalrissianPowerPlusOneForEveryCloudCityLocationYouControl() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("incinerator"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(2 + 1, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("incinerator"), scn.GetLSFiller(1));
        assertEquals(2 + 2, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("incinerator"), scn.GetDSCard("trooper"));
        assertEquals(2 + 1, scn.GetPower(scn.GetLSCard("card")));
    }
    @Test
    public void LandoCalrissianMayAddOrSubtractOneFromYourSabaccTotal() {
        for (String text : new String[] {"Add 1", "Subtract 1"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
            scn.MoveCardsToLSHand(scn.GetLSCard("sabacc"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("four"), scn.GetLSCard("five"));
            scn.LSPlayCard(scn.GetLSCard("sabacc"));
            if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("card"))) scn.LSChooseCard(scn.GetLSCard("card"));
            scn.PassAllResponses();
            scn.DSChooseNo();
            scn.LSChooseNo();
            for (int i = 0; i < 20 && !(scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("card"), text)); i++) scn.PlayerPass(scn.GetDecidingPlayer());
            assertEquals(9, scn.GetLSSabaccTotal());
            scn.LSUseCardAction(scn.GetLSCard("card"), text);
            assertEquals(text.equals("Add 1") ? 10 : 8, scn.GetLSSabaccTotal());
        }
    }
}
