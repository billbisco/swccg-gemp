package com.gempukku.swccgo.cards.set5.dark;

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

public class Card_5_127_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("cloudcar", "5_88");
                    put("cloudCity", "5_77");
                    put("bespin", "5_76");
                }},
                new HashMap<>() {{
                    put("vane", "5_127");
                    put("tarkin", "1_179");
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
        var card = scn.GetDSCard("vane").getBlueprint();
        assertEquals("Weather Vane", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("vane"));
        scn.StackCardsOn(scn.GetDSCard("vane"), character);
    }


    @Test
    public void WeatherVaneDeploysOnTable() {
        var scn = GetScenario();
        var vane = scn.GetDSCard("vane");

        scn.StartGame();
        scn.MoveCardsToDSHand(vane);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(vane);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, vane);
    }

    @Test
    public void WeatherVaneCharacterMayBeRescuedByYourVehicleControllingCloudCity() {
        var scn = GetScenario();
        var vane = scn.GetDSCard("vane");
        var tarkin = scn.GetDSCard("tarkin");
        var dsCar = scn.GetDSCard("dsCar");
        var cloudCity = scn.GetLSCard("cloudCity");
        hangFrom(scn, tarkin);
        scn.MoveCardsToLocation(cloudCity, dsCar);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(vane, "Rescue Grand Moff Tarkin");
        scn.DSChooseCard(dsCar);
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(dsCar, tarkin));
    }

    @Test
    public void WeatherVaneCharacterMayNotBeRescuedWithoutControllingCloudCity() {
        var scn = GetScenario();
        var vane = scn.GetDSCard("vane");
        var tarkin = scn.GetDSCard("tarkin");
        var dsCar = scn.GetDSCard("dsCar");
        var cloudCity = scn.GetLSCard("cloudCity");
        var cloudcar = scn.GetLSCard("cloudcar");
        hangFrom(scn, tarkin);
        scn.MoveCardsToLocation(cloudCity, dsCar, cloudcar);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(vane));
    }

    @Test
    public void WeatherVaneLetsLightSideRescueItsOwnCharacterFromYourWeatherVane() {
        var scn = GetScenario();
        var vane = scn.GetDSCard("vane");
        var han = scn.GetLSCard("han");
        var cloudCity = scn.GetLSCard("cloudCity");
        var cloudcar = scn.GetLSCard("cloudcar");
        hangFrom(scn, han);
        scn.MoveCardsToLocation(cloudCity, cloudcar);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(vane, "Rescue Han Solo");
        scn.LSChooseCard(cloudcar);
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(cloudcar, han));
    }
}
