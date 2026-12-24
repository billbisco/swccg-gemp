package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardCategory;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("anakin", "601_40");
                    put("angel", "202_7");
                    put("falcon", "1_143");
                    put("saber", "3_71");
                    put("bespin", "5_76");
                    put("trooper", "1_28");
                }},
                new HashMap<>()
                {{
                    put("vader", "1_168");
                    put("dstrooper", "1_194");
                    put("dstrooper2", "1_194");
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
    public void AnakinSkywalkerPadawanLearnerStatsAndKeywordsAreCorrect() {
        /**
         * Title: Anakin Skywalker, Padawan Learner
         * Side: Light
         * Type: Character
         * Subtype: Republic
         * Uniqueness: Unique
         * Destiny: 1
         * Deploy: 5
         * Power: 5
         * Ability: 5
         * Forfeit: 8
         * Icons: Pilot Warrior Episode I Clone Army
         * Game Text: [Pilot] 3. Deploys -2 aboard Azure Angel (Virtual Block 9){{!}}Azure Angel. Adds 2 to maneuver
         *              of anything he pilots. Players may initiate battles here for free. During battle, your battle
         *              destiny draws and Anakin’s weapon destiny draws are +1. Immune to attrition < 4.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("anakin").getBlueprint();

        assertEquals("Anakin Skywalker, Padawan Learner", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.CLONE_ARMY);
            add(Icon.REPUBLIC);
            add(Icon.LEGACY_BLOCK_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PADAWAN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.ANAKIN);
        }});
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerDeploysForTwoLessAboardAzureAngel() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var angel = scn.GetLSCard("angel");
        var bespin = scn.GetLSCard("bespin");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, angel);
        scn.MoveCardsToLSHand(anakin);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(anakin);
        scn.LSChooseCard(angel);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(angel, anakin));
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerDeploysForFullCostAboardOtherStarfighter() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var falcon = scn.GetLSCard("falcon");
        var bespin = scn.GetLSCard("bespin");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, falcon);
        scn.MoveCardsToLSHand(anakin);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(anakin);
        scn.LSChooseCard(falcon);
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertEquals(force - 5, scn.GetLSForcePileCount());
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerAddsThreeToPowerAndTwoToManeuverOfAnythingHePilots() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var falcon = scn.GetLSCard("falcon");
        var bespin = scn.GetLSCard("bespin");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, falcon);
        scn.BoardAsPilot(falcon, anakin);
        //Millennium Falcon is power 3 and maneuver 4
        assertEquals(6, scn.GetPower(falcon));
        assertEquals(6, scn.GetManeuver(falcon));
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerLetsBothPlayersInitiateBattleHereForFree() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, anakin, dstrooper);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(marketplace, "Initiate battle for free");
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(anakin));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerLetsYouInitiateBattleHereForFree() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, anakin, dstrooper);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(marketplace, "Initiate battle for free");
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(anakin));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerDoesNotMakeBattleElsewhereFree() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var trooper = scn.GetLSCard("trooper");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(chasm, anakin);
        scn.MoveCardsToLocation(marketplace, trooper, dstrooper);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        assertFalse(scn.DSCardActionAvailable(marketplace, "Initiate battle for free"));
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerAddsOneToYourBattleDestinyDraws() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, anakin, vader);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(2);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(4, scn.GetLSTotalDestiny());
        //Vader himself adds 1 to his own
        assertEquals(3, scn.GetDSTotalDestiny());
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerAddsOneToHisWeaponDestinyDraws() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, anakin, vader);
        scn.AttachCardsTo(anakin, saber);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(saber);
        scn.LSChooseCard(vader);
        //3 and 2, each +1, are more than defense value 6
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(3);
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
        assertTrue(vader.isHit());
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, anakin);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), anakin), scn.epsilon);
    }
}
