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

public class Card_5_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vane", "5_030");
                    put("lefty1", "5_054"); //Into The Ventilation Shaft, Lefty
                    put("lefty2", "5_054");
                    put("rifle", "1_153"); //Blaster Rifle
                    put("cloudCity", "5_77");
                    put("bespin", "5_76");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("vader", "1_168");
                    put("boba", "5_91");
                    put("alter", "1_234");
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

    @Test
    public void WeatherVaneLosesCharacterAndItsWeaponWhenNewCharacterArrives() {
        //test1: first character to arrive stays on Weather Vane
        //test2: when another character arrives, the first character is lost
        //test3: weapon carried by the first character is lost too
        //test4: the new character stays on Weather Vane
        var scn = GetScenario();

        var vane = scn.GetLSCard("vane");
        var lefty1 = scn.GetLSCard("lefty1");
        var lefty2 = scn.GetLSCard("lefty2");
        var rifle = scn.GetLSCard("rifle");
        var trooper1 = scn.GetLSFiller(1);
        var trooper2 = scn.GetLSFiller(2);
        var chasmWalkway = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(vane);
        scn.MoveCardsToLSHand(lefty1, lefty2);
        scn.MoveCardsToLocation(chasmWalkway, trooper1, trooper2);
        scn.AttachCardsTo(trooper1, rifle);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(lefty1);
        scn.LSChooseCard(trooper1);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(vane, trooper1)); //test1

        scn.DSPass();
        scn.LSPlayCard(lefty2);
        scn.LSChooseCard(trooper2);
        scn.PassAllResponses();

        assertTrue(scn.LSDecisionAvailable("Choose card to put on Lost Pile"));
        scn.LSChooseCard(trooper1);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, trooper1); //test2
        assertInZone(Zone.LOST_PILE, rifle); //test3
        assertTrue(scn.IsStackedOn(vane, trooper2)); //test4
    }

    /** Puts a Light Side trooper on Weather Vane and a ship of each named player at Bespin: Cloud City. */
    private void SetUpVane(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl... ships) {
        var cloudCity = scn.GetLSCard("cloudCity");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("vane"));
        scn.StackCardsOn(scn.GetLSCard("vane"), character);
        scn.MoveCardsToLocation(cloudCity, ships);
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
    }

    @Test
    public void WeatherVaneDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();

        var vane = scn.GetLSCard("vane");

        scn.StartGame();
        scn.MoveCardsToLSHand(vane);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(vane);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, vane);

        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    @Test
    public void WeatherVaneCharacterMayBeRescuedByItsOwnersStarshipControllingCloudCity() {
        var scn = GetScenario();
        //test1: not in opponent's control phase
        //test2: Dark Side has no action, because Light Side controls Cloud City
        //test3: Light Side's starship takes the character aboard in Light Side's control phase

        var vane = scn.GetLSCard("vane");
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
        var scn = GetScenario();

        var vane = scn.GetLSCard("vane");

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
        var scn = GetScenario();
        //test1: with nobody aboard who can escort, the captive escapes to Used Pile
        //test2: a warrior aboard may seize the captive

        var vane = scn.GetLSCard("vane");
        var trooper = scn.GetLSFiller(1);

        SetUpVane(scn, trooper, scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(vane, "Capture");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, trooper); //test1

        scn = GetScenario();
        vane = scn.GetLSCard("vane");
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
        var scn = GetScenario();
        //test1: Light Side controls Cloud City but may not capture
        //test2: Dark Side rescues with its starship

        var vane = scn.GetLSCard("vane");
        var trooper = scn.GetDSFiller(1);
        var destroyer = scn.GetDSCard("destroyer");

        SetUpVane(scn, trooper, scn.GetLSCard("falcon"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(vane)); //test1

        scn = GetScenario();
        vane = scn.GetLSCard("vane");
        trooper = scn.GetDSFiller(1);
        destroyer = scn.GetDSCard("destroyer");
        SetUpVane(scn, trooper, destroyer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(vane, "Rescue");
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(destroyer, trooper)); //test2
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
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

    private void hangFrom(VirtualTableScenario scn, PhysicalCardImpl character) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("cloudCity"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("vane"));
        scn.StackCardsOn(scn.GetLSCard("vane"), character);
    }

    @Test
    public void WeatherVaneCharacterMayNotBeRescuedWhileOpponentAlsoOccupiesCloudCity() {
        var scn = GetScenarioWithOtherCards();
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
        var scn = GetScenarioWithOtherCards();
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
}
