package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("strangle", "6_76");
                    put("saber", "1_155");
                    put("clash", "5_38");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("clashchar", "1_21");
                }},
                new HashMap<>()
                {{
                    put("lobot", "223_16");
                    put("trooper", "1_194");
                    put("second", "1_194");
                    put("vader", "1_168");
                    put("guest", "5_169");
                    put("lower", "5_170");
                    put("choke", "1_264");
                    put("docks", "1_291");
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
    public void LobotLandosBrokerStatsAndKeywordsAreCorrect() {
        /**
         * Title: Lobot, Lando's Broker
         * Side: Dark
         * Type: Character
         * Subtype: Alien
         * Uniqueness: Unique
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Lore: Son of a traveling slaver. Helps run Cloud City with Administrator Lando Calrissian. Speech capability worn away by constant cyborg neural connection.
         * Game Text: Deploys free to Cloud City. Your characters of ability < 5 at same Cloud City site are immune
         *              to Clash Of Sabers, may not be targeted to be lost during the weapons segment of a battle,
         *              and during your move phase, may use 1 Force to relocate to a related site.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("lobot").getBlueprint();

        assertEquals("Lobot, Lando's Broker", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_23);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LOBOT);
        }});
    }

    @Test
    public void LobotLandosBrokerDeploysFreeToCloudCityOnly() {
        var scn = GetScenario();

        var lobot = scn.GetDSCard("lobot");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(lobot);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(lobot);
        scn.DSChooseCard(chasm);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void LobotLandosBrokerDeploysForPrintedCostElsewhere() {
        var scn = GetScenario();

        var lobot = scn.GetDSCard("lobot");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(lobot);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(lobot);
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void LobotLandosBrokerRelocatesYourCharactersFromHereForOneForceEach() {
        var scn = GetScenario();

        var lobot = scn.GetDSCard("lobot");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var second = scn.GetDSCard("second");
        var guest = scn.GetDSCard("guest");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(guest);
        scn.MoveCardsToLocation(chasm, lobot, trooper, vader, second);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(lobot, "Relocate");
        //not Vader, of ability 6
        assertTrue(scn.DSHasCardChoicesAvailable(lobot, trooper, second));
        assertFalse(scn.DSHasCardChoiceAvailable(vader));
        scn.DSChooseCard(trooper);
        scn.DSChooseCard(guest);
        scn.PassAllResponses();
        assertAtLocation(guest, trooper);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSUseCardAction(lobot, "Relocate");
        scn.DSChooseCard(second);
        scn.DSChooseCard(guest);
        scn.PassAllResponses();
        assertAtLocation(guest, second);
    }

    @Test
    public void LobotLandosBrokerDoesNotRelocateCharactersFromOtherSite() {
        var scn = GetScenario();

        var lobot = scn.GetDSCard("lobot");
        var trooper = scn.GetDSCard("trooper");
        var docks = scn.GetDSCard("docks");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(marketplace, lobot, trooper);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(lobot, "Relocate"));
    }

    @Test
    public void LobotLandosBrokerMakesYourCharactersOfAbilityLessThanFiveHereImmuneToClashOfSabers() {
        var scn = GetScenario();

        var clash = scn.GetLSCard("clash");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var lobot = scn.GetDSCard("lobot");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(clash);
        scn.MoveCardsToLocation(chasm, lobot, trooper, vader, luke);
        scn.AttachCardsTo(luke, saber);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(clash);
        assertTrue(scn.LSHasCardChoiceAvailable(vader));
        assertFalse(scn.LSHasCardChoiceAvailable(lobot));
        assertFalse(scn.LSHasCardChoiceAvailable(trooper));
    }

    @Test
    public void LobotLandosBrokerDoesNotProtectCharactersFromClashOfSabersAwayFromCloudCity() {
        var scn = GetScenario();

        var clash = scn.GetLSCard("clash");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var lobot = scn.GetDSCard("lobot");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(clash);
        scn.MoveCardsToLocation(marketplace, lobot, trooper, luke);
        scn.AttachCardsTo(luke, saber);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(clash);
        assertTrue(scn.LSHasCardChoiceAvailable(lobot));
        assertTrue(scn.LSHasCardChoiceAvailable(trooper));
    }

    @Test
    public void LobotLandosBrokerStopsCharactersBeingTargetedToBeLostInWeaponsSegment() {
        var scn = GetScenario();

        var strangle = scn.GetLSCard("strangle");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var lobot = scn.GetDSCard("lobot");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(strangle);
        scn.MoveCardsToLocation(chasm, lobot, luke);
        scn.CaptureCardWith(lobot, rebel);
        scn.DSActivateForceCheat(5);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chasm);
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(strangle));
    }

    @Test
    public void LobotLandosBrokerAllowsCharactersToBeTargetedToBeLostOutsideBattle() {
        var scn = GetScenario();

        var strangle = scn.GetLSCard("strangle");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var lobot = scn.GetDSCard("lobot");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(strangle);
        scn.MoveCardsToLocation(chasm, lobot, luke);
        scn.CaptureCardWith(lobot, rebel);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(strangle));
    }

    @Test
    public void LobotLandosBrokerAllowsCharactersToBeTargetedToBeLostInWeaponsSegmentAwayFromCloudCity() {
        var scn = GetScenario();

        var strangle = scn.GetLSCard("strangle");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var lobot = scn.GetDSCard("lobot");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(strangle);
        scn.MoveCardsToLocation(marketplace, lobot, luke);
        scn.CaptureCardWith(lobot, rebel);
        scn.DSActivateForceCheat(5);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(strangle));
    }

    /** Lobot escorts a captive at a site while a battle without Lobot goes on elsewhere. */
    private boolean MayBeStrangledDuringBattleElsewhere(boolean lobotAtCloudCity) {
        var scn = GetScenario();
        var strangle = scn.GetLSCard("strangle");
        var lobot = scn.GetDSCard("lobot");
        var docks = scn.GetDSCard("docks");
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLSHand(strangle);
        scn.MoveCardsToLocation(lobotAtCloudCity ? scn.GetLSStartingLocation() : docks, lobot);
        scn.CaptureCardWith(lobot, scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.DSActivateForceCheat(5);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn.LSCardPlayAvailable(strangle);
    }

    @Test
    public void LobotLandosBrokerStopsCharactersBeingTargetedToBeLostInWeaponsSegmentOfBattleElsewhere() {
        assertTrue(MayBeStrangledDuringBattleElsewhere(false));
        assertFalse(MayBeStrangledDuringBattleElsewhere(true));
    }
}
