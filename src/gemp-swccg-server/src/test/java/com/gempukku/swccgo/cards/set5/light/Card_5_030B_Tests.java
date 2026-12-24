package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_030B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vane", "5_030");
                    put("leia", "1_17");
                    put("legend", "5_47");
                    put("han", "1_11");
                    put("cloudcar", "5_88");
                    put("cloudCity", "5_77");
                    put("bespin", "5_76");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("dsCar", "5_178");
                }},
                40, 40,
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
    public void WeatherVaneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("vane").getBlueprint();
        assertEquals("Weather Vane", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    private void hangFrom(VirtualTableScenario scn, PhysicalCardImpl character) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("cloudCity"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("vane"));
        scn.StackCardsOn(scn.GetLSCard("vane"), character);
    }


    @Test
    public void WeatherVaneDeploysOnTable() {
        var scn = GetScenario();
        var vane = scn.GetLSCard("vane");

        scn.StartGame();
        scn.MoveCardsToLSHand(vane);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(vane);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, vane);
    }

    @Test
    public void WeatherVaneCharacterMayBeRescuedByYourVehicleControllingCloudCity() {
        var scn = GetScenario();
        var vane = scn.GetLSCard("vane");
        var han = scn.GetLSCard("han");
        var cloudcar = scn.GetLSCard("cloudcar");
        var cloudCity = scn.GetLSCard("cloudCity");
        hangFrom(scn, han);
        scn.MoveCardsToLocation(cloudCity, cloudcar);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(vane, "Rescue Han Solo");
        scn.LSChooseCard(cloudcar);
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(cloudcar, han));
    }

    @Test
    public void WeatherVaneCharacterMayNotBeRescuedWhileOpponentAlsoOccupiesCloudCity() {
        var scn = GetScenario();
        var vane = scn.GetLSCard("vane");
        var han = scn.GetLSCard("han");
        var cloudcar = scn.GetLSCard("cloudcar");
        var cloudCity = scn.GetLSCard("cloudCity");
        var dsCar = scn.GetDSCard("dsCar");
        hangFrom(scn, han);
        scn.MoveCardsToLocation(cloudCity, cloudcar, dsCar);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(vane));
    }

    @Test
    public void WeatherVaneCharacterMayBeRescuedOnlyDuringYourControlPhase() {
        var scn = GetScenario();
        var vane = scn.GetLSCard("vane");
        var han = scn.GetLSCard("han");
        var cloudcar = scn.GetLSCard("cloudcar");
        var cloudCity = scn.GetLSCard("cloudCity");
        hangFrom(scn, han);
        scn.MoveCardsToLocation(cloudCity, cloudcar);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(vane));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(vane));
    }

    @Test
    public void WeatherVaneCharacterMayBeCapturedByOpponentControllingCloudCity() {
        var scn = GetScenario();
        var vane = scn.GetLSCard("vane");
        var han = scn.GetLSCard("han");
        var cloudCity = scn.GetLSCard("cloudCity");
        var dsCar = scn.GetDSCard("dsCar");
        hangFrom(scn, han);
        scn.MoveCardsToLocation(cloudCity, dsCar);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(vane, "Capture Han Solo");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, han); //nobody there to escort him, so he escapes
        assertFalse(scn.IsStackedOn(vane, han));
    }

    @Test
    public void WeatherVaneIsImmuneToAlter() {
        var scn = GetScenario();
        var vane = scn.GetLSCard("vane");
        assertTrue(vane.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void WeatherVaneCharacterIsLostWhenANewCharacterArrives() {
        var scn = GetScenario();
        var vane = scn.GetLSCard("vane");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var legend = scn.GetLSCard("legend");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        hangFrom(scn, leia);
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, han, trooper, vader);
        scn.MoveCardsToLSHand(legend);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(han);
        scn.DSPass();
        scn.LSUseCardAction(legend, "Relocate Han Solo to Weather Vane");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(vane, han));
        assertInZone(Zone.LOST_PILE, leia);
    }
}
