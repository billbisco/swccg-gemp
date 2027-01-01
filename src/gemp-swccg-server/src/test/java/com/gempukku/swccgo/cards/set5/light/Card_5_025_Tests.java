package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Hero Of A Thousand Devices */
public class Card_5_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_25"); // Hero Of A Thousand Devices
                    put("r2d2", "2_14"); // R2-D2 (Artoo-Detoo)
                    put("sensorArray", "3_31"); // R2 Sensor Array
                    put("sensorscope", "4_9"); // Droid Sensorscope
                    put("binoculars", "1_35"); // Electrobinoculars
                    put("luke", "1_19"); // Luke Skywalker
                    put("r5", "2_15"); // R5-D4 (Arfive-Defour)
                }},
                new HashMap<>() {{
                    put("lin", "1_186"); // LIN-V8M (Elleyein-Veeateemm)
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HeroOfAThousandDevicesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hero Of A Thousand Devices", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void HeroOfAThousandDevicesDeploysOnlyOnOneOfYourDroids() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("r2d2"), scn.GetLSCard("r5"), scn.GetLSCard("luke"), scn.GetDSCard("lin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("r5")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("lin")));
        scn.LSChooseCard(scn.GetLSCard("r2d2"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("r2d2"), scn.GetLSCard("card")));
    }

    @Test
    public void HeroOfAThousandDevicesTakesADeviceThatDeploysOnADroidIntoHandDuringYourDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("r2d2"));
        scn.AttachCardsTo(scn.GetLSCard("r2d2"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("sensorArray"), scn.GetLSCard("sensorscope"), scn.GetLSCard("binoculars"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, force - scn.GetLSForcePileCount());
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("sensorArray"));
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetLSCard("sensorArray"));
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("binoculars"));
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    /** Luke and R2-D2 (total power 4) lose a battle to Vader and Tarkin (total power 10); a device is on R2-D2 or on another droid. */
    private VirtualTableScenario GetLostBattleScenario(boolean deviceOnThisDroid) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("r2d2"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("r5"));
        scn.AttachCardsTo(scn.GetLSCard("r2d2"), scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard(deviceOnThisDroid ? "r2d2" : "r5"), scn.GetLSCard("sensorscope"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("binoculars"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(false);
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        return scn;
    }

    @Test
    public void HeroOfAThousandDevicesLetsYouForfeitADeviceOnThisDroidForItsDestinyNumber() {
        var scn = GetLostBattleScenario(true);
        assertEquals(6, scn.GetUnpaidLSBattleDamage());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Forfeit a device");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("binoculars")));
        scn.LSChooseCard(scn.GetLSCard("sensorscope"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("sensorscope"));
        assertEquals(6 - 4, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void HeroOfAThousandDevicesForfeitingADeviceIsOptional() {
        var scn = GetLostBattleScenario(true);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.LSDecline();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertEquals(6, scn.GetUnpaidLSBattleDamage());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("r2d2"), scn.GetLSCard("sensorscope")));
    }

    @Test
    public void HeroOfAThousandDevicesDoesNotLetYouForfeitDevicesOnOtherCharacters() {
        var scn = GetLostBattleScenario(false);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("binoculars")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("sensorscope")));
    }
}
