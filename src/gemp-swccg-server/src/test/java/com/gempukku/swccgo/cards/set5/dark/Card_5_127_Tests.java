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

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cloudCity", "5_77");
                    put("bespin", "5_76");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("alter", "1_71");
                    put("lefty1", "5_54");
                    put("lefty2", "5_54");
                }},
                new HashMap<>() {{
                    put("vane", "5_127");
                    put("destroyer", "1_302");
                    put("vader", "1_168");
                    put("boba", "5_91");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Puts a Light Side trooper on Weather Vane and a ship of each named player at Bespin: Cloud City. */
    private void SetUpVane(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl... ships) {
        var cloudCity = scn.GetLSCard("cloudCity");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToSideOfTable(scn.GetDSCard("vane"));
        scn.StackCardsOn(scn.GetDSCard("vane"), character);
        scn.MoveCardsToLocation(cloudCity, ships);
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
    }

    @Test
    public void WeatherVaneDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenarioWithOtherCards();

        var vane = scn.GetDSCard("vane");

        scn.StartGame();
        scn.MoveCardsToDSHand(vane);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(vane);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, vane);

        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }

    @Test
    public void WeatherVaneCharacterMayBeRescuedByItsOwnersStarshipControllingCloudCity() {
        var scn = GetScenarioWithOtherCards();
        //test1: not in opponent's control phase
        //test2: Dark Side has no action, because Light Side controls Cloud City
        //test3: Light Side's starship takes the character aboard in Light Side's control phase

        var vane = scn.GetDSCard("vane");
        var trooper = scn.GetLSFiller(1);
        var falcon = scn.GetLSCard("falcon");

        SetUpVane(scn, trooper, falcon);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(vane)); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(vane)); //test1

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(vane, "Rescue");
        scn.LSChooseCard(falcon);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(falcon, trooper)); //test3
    }

    @Test
    public void WeatherVaneCharacterMayNotBeRescuedOrCapturedWhileNobodyControlsCloudCity() {
        var scn = GetScenarioWithOtherCards();

        var vane = scn.GetDSCard("vane");

        SetUpVane(scn, scn.GetLSFiller(1), scn.GetLSCard("falcon"), scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(vane));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(vane));
    }

    @Test
    public void WeatherVaneCharacterMayBeCapturedByOpponentsStarshipControllingCloudCity() {
        var scn = GetScenarioWithOtherCards();
        //test1: with nobody aboard who can escort, the captive escapes to Used Pile
        //test2: a warrior aboard may seize the captive

        var vane = scn.GetDSCard("vane");
        var trooper = scn.GetLSFiller(1);

        SetUpVane(scn, trooper, scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(vane, "Capture");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, trooper); //test1

        scn = GetScenarioWithOtherCards();
        vane = scn.GetDSCard("vane");
        trooper = scn.GetLSFiller(1);
        var destroyer = scn.GetDSCard("destroyer");
        var boba = scn.GetDSCard("boba");
        SetUpVane(scn, trooper, destroyer);
        scn.BoardAsPassenger(destroyer, boba);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(vane, "Capture");
        scn.PassAllResponses();
        assertTrue(scn.DSCaptureDecisionAvailable());
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(trooper.isCaptive()); //test2
        assertTrue(scn.IsAttachedTo(boba, trooper)); //test2
    }

    @Test
    public void WeatherVaneDarkSideCharacterMayBeRescuedByDarkSideButNotCapturedByLightSide() {
        var scn = GetScenarioWithOtherCards();
        //test1: Light Side controls Cloud City but may not capture
        //test2: Dark Side rescues with its starship

        var vane = scn.GetDSCard("vane");
        var trooper = scn.GetDSFiller(1);
        var destroyer = scn.GetDSCard("destroyer");

        SetUpVane(scn, trooper, scn.GetLSCard("falcon"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(vane)); //test1

        scn = GetScenarioWithOtherCards();
        vane = scn.GetDSCard("vane");
        trooper = scn.GetDSFiller(1);
        destroyer = scn.GetDSCard("destroyer");
        SetUpVane(scn, trooper, destroyer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(vane, "Rescue");
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(destroyer, trooper)); //test2
    }

    @Test
    public void WeatherVaneLosesCharacterWhenNewCharacterArrives() {
        var scn = GetScenarioWithOtherCards();

        var vane = scn.GetDSCard("vane");
        var trooper1 = scn.GetLSFiller(1);
        var trooper2 = scn.GetLSFiller(2);

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(vane);
        scn.MoveCardsToLSHand(scn.GetLSCard("lefty1"), scn.GetLSCard("lefty2"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper1, trooper2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("lefty1"));
        scn.LSChooseCard(trooper1);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(vane, trooper1));

        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("lefty2"));
        scn.LSChooseCard(trooper2);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, trooper1);
        assertTrue(scn.IsStackedOn(vane, trooper2));
    }
}
