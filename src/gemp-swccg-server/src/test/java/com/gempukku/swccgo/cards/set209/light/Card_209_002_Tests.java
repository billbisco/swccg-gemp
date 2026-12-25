package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("melshi", "209_2");
                    put("charge", "8_63");
                    put("trooper", "1_28");
                    put("pilot", "1_27");
                    put("leia", "1_17");
                    put("trooper2", "1_28");
                }},
                new HashMap<>()
                {{
                    put("dstrooper", "1_194");
                    put("tusken", "1_196");
                    put("vader", "1_168");
                    put("prison", "6_164");
                    put("otherprison", "5_172");
                    put("escort", "1_194");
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
    public void CommanderRuescottMelshiStatsAndKeywordsAreCorrect() {
        /**
         * Title: Commander Ruescott Melshi
         * Side: Light
         * Type: Character
         * Subtype: Rebel
         * Uniqueness: Unique
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 2
         * Landspeed: 1
         * Forfeit: 4
         * Icons: Warrior
         * Lore: Scout trooper.
         * Game Text: When deployed (or if just lost), may ▲ Throw Me Another Charge or a trooper. Opponent’s
         *              troopers are power and forfeit -1 here. During any move phase, may use 2 Force to release an
         *              imprisoned captive here.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("melshi").getBlueprint();

        assertEquals("Commander Ruescott Melshi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.TROOPER);
            add(Keyword.COMMANDER);
            add(Keyword.CAN_RELEASE_CAPTIVES);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MELSHI);
        }});
    }

    @Test
    public void CommanderRuescottMelshiTakesThrowMeAnotherChargeOrTrooperIntoHandWhenDeployed() {
        var scn = GetScenario();

        var melshi = scn.GetLSCard("melshi");
        var charge = scn.GetLSCard("charge");
        var trooper = scn.GetLSCard("trooper");
        var pilot = scn.GetLSCard("pilot");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(melshi);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(melshi);
        scn.LSChooseCard(marketplace);
        scn.PassForceUseResponses();
        scn.PassResponses("PLAY");
        scn.MoveCardsToTopOfOwnReserveDeck(charge, trooper, pilot);
        scn.LSUseCardAction(melshi);
        int allowed = Filters.filter(scn.gameState().getReserveDeck(scn.LS), scn.game(), Filters.or(Filters.trooper, Filters.title("Throw Me Another Charge"))).size();
        assertEquals(allowed, scn.LSGetSelectableCount());
        assertTrue(allowed < scn.GetLSReserveDeckCount());
        scn.LSChooseCard(charge);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, charge);
    }

    @Test
    public void CommanderRuescottMelshiTakesTrooperIntoHandWhenLost() {
        var scn = GetScenario();

        var melshi = scn.GetLSCard("melshi");
        var trooper = scn.GetLSCard("trooper");
        var pilot = scn.GetLSCard("pilot");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, melshi, vader);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.MoveCardsToTopOfOwnReserveDeck(trooper);
        scn.LSChooseCard(melshi);
        assertInZone(Zone.TOP_OF_LOST_PILE, melshi);
        scn.DSPass();
        scn.LSUseCardAction(melshi);
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, trooper);
    }

    @Test
    public void CommanderRuescottMelshiMayDeclineToTakeCardWhenDeployed() {
        var scn = GetScenario();

        var melshi = scn.GetLSCard("melshi");
        var charge = scn.GetLSCard("charge");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(melshi);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(charge);
        scn.LSDeployCard(melshi);
        scn.LSChooseCard(marketplace);
        scn.PassForceUseResponses();
        scn.PassResponses("PLAY");
        assertTrue(scn.LSCardActionAvailable(melshi));
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.RESERVE_DECK, charge);
    }

    @Test
    public void CommanderRuescottMelshiMakesOpponentsTroopersHerePowerAndForfeitMinusOne() {
        var scn = GetScenario();

        var melshi = scn.GetLSCard("melshi");
        var trooper = scn.GetLSCard("trooper");
        var dstrooper = scn.GetDSCard("dstrooper");
        var tusken = scn.GetDSCard("tusken");
        var escort = scn.GetDSCard("escort");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, melshi, trooper, dstrooper, tusken);
        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), escort);
        assertEquals(0, scn.GetPower(dstrooper));
        assertEquals(1, scn.GetForfeit(dstrooper));
        assertEquals(1, scn.GetPower(tusken));
        assertEquals(1, scn.GetForfeit(tusken));
        assertEquals(1, scn.GetPower(escort));
        assertEquals(1, scn.GetPower(trooper));
        assertEquals(2, scn.GetForfeit(trooper));
    }

    @Test
    public void CommanderRuescottMelshiUsesTwoForceToReleaseImprisonedCaptiveDuringAnyMovePhase() {
        var scn = GetScenario();

        var melshi = scn.GetLSCard("melshi");
        var leia = scn.GetLSCard("leia");
        var prison = scn.GetDSCard("prison");

        scn.StartGame();

        scn.MoveLocationToTable(prison);
        scn.MoveCardsToLocation(prison, melshi);
        scn.gameState().imprisonCharacter(scn.game(), leia, prison);
        assertTrue(leia.isImprisoned());
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(melshi);
        assertTrue(scn.LSHasCardChoiceAvailable(leia));
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertFalse(leia.isCaptive());
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void CommanderRuescottMelshiDoesNotReleaseCaptiveImprisonedElsewhere() {
        var scn = GetScenario();

        var melshi = scn.GetLSCard("melshi");
        var leia = scn.GetLSCard("leia");
        var prison = scn.GetDSCard("prison");
        var otherprison = scn.GetDSCard("otherprison");

        scn.StartGame();

        scn.MoveLocationToTable(prison);
        scn.MoveLocationToTable(otherprison);
        scn.MoveCardsToLocation(prison, melshi);
        scn.gameState().imprisonCharacter(scn.game(), leia, otherprison);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(melshi));
    }

    @Test
    public void CommanderRuescottMelshiDoesNotReleaseImprisonedCaptiveOutsideMovePhase() {
        var scn = GetScenario();

        var melshi = scn.GetLSCard("melshi");
        var leia = scn.GetLSCard("leia");
        var prison = scn.GetDSCard("prison");

        scn.StartGame();

        scn.MoveLocationToTable(prison);
        scn.MoveCardsToLocation(prison, melshi);
        scn.gameState().imprisonCharacter(scn.game(), leia, prison);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(melshi));
    }

    @Test
    public void CommanderRuescottMelshiDoesNotReleaseImprisonedCaptiveForLessThanTwoForce() {
        var scn = GetScenario();

        var melshi = scn.GetLSCard("melshi");
        var leia = scn.GetLSCard("leia");
        var prison = scn.GetDSCard("prison");

        scn.StartGame();

        scn.MoveLocationToTable(prison);
        scn.MoveCardsToLocation(prison, melshi);
        scn.gameState().imprisonCharacter(scn.game(), leia, prison);
        scn.LSActivateForceCheat(1);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        assertEquals(1, scn.GetLSForcePileCount());
        assertFalse(scn.LSCardActionAvailable(melshi));
    }

    @Test
    public void CommanderRuescottMelshiReleasesOnlyOneCaptiveEachMovePhase() {
        var scn = GetScenario();

        var melshi = scn.GetLSCard("melshi");
        var leia = scn.GetLSCard("leia");
        var prison = scn.GetDSCard("prison");

        scn.StartGame();

        scn.MoveLocationToTable(prison);
        scn.MoveCardsToLocation(prison, melshi);
        scn.gameState().imprisonCharacter(scn.game(), leia, prison);
        scn.gameState().imprisonCharacter(scn.game(), scn.GetLSCard("trooper2"), prison);
        assertTrue(leia.isImprisoned());
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(melshi);
        assertTrue(scn.LSHasCardChoiceAvailable(leia));
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertFalse(leia.isCaptive());
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.DSPass();
        assertTrue(scn.LSAnyDecisionsAvailable());
        assertFalse(scn.LSCardActionAvailable(melshi, "Release an imprisoned captive"));
    }
}
