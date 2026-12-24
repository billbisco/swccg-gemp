package com.gempukku.swccgo.cards.set220.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_220_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("landspeeder", "1_151");
                    put("generalkenobi", "209_6");
                }},
                new HashMap<>()
                {{
                    put("sister", "220_4");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("docks", "1_291");
                    put("wastes", "1_293");
                    put("ponda", "1_190");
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
    public void ThirdSisterStatsAndKeywordsAreCorrect() {
        /**
         * Title: Third Sister
         * Side: Dark
         * Type: Character
         * Subtype: Imperial
         * Uniqueness: Unique
         * Destiny: 3
         * Deploy: 3
         * Power: 4
         * Ability: 4
         * Landspeed: 1
         * Forfeit: 5
         * Icons: Pilot Warrior
         * Lore: Female Inquisitor.
         * Game Text: Deploys +3 to your location. Obi-Wan is not a general. Once per turn, if opponent’s card just
         *              moved from here, opponent loses 1 Force. Your characters here move (using landspeed) to sites
         *              opponent occupies for free. Immune to attrition < 4.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("sister").getBlueprint();

        assertEquals("Third Sister", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
            add(Icon.VIRTUAL_SET_20);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INQUISITOR);
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>());
    }

    @Test
    public void ThirdSisterDeploysForThreeMoreToYourLocationOnly() {
        var scn = GetScenario();

        var sister = scn.GetDSCard("sister");
        var marketplace = scn.GetDSCard("starting-location");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(sister);
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(sister);
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertEquals(force - 6, scn.GetDSForcePileCount());
    }

    @Test
    public void ThirdSisterDeploysForPrintedCostToOpponentsLocation() {
        var scn = GetScenario();

        var sister = scn.GetDSCard("sister");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(sister);
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(sister);
        scn.DSChooseCard(chasm);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void ThirdSisterMakesObiWanNotAGeneral() {
        var scn = GetScenario();

        var generalkenobi = scn.GetLSCard("generalkenobi");
        var sister = scn.GetDSCard("sister");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), generalkenobi);
        assertTrue(scn.HasKeyword(generalkenobi, Keyword.GENERAL));
        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), sister);
        assertFalse(scn.HasKeyword(generalkenobi, Keyword.GENERAL));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), sister), scn.epsilon);
    }

    @Test
    public void ThirdSisterMakesOpponentLoseOneForceWhenTheirCardMovesFromHereOncePerTurn() {
        var scn = GetScenario();

        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        var sister = scn.GetDSCard("sister");
        var docks = scn.GetDSCard("docks");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(marketplace, sister, rebel, rebel2);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(rebel, docks);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
        scn.DSPass();
        scn.LSMoveCard(rebel2, docks);
        scn.PassAllResponses();
        assertAtLocation(docks, rebel, rebel2);
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void ThirdSisterDoesNotMakeOpponentLoseForceWhenTheirCardMovesElsewhereOrYoursMoves() {
        var scn = GetScenario();

        var rebel = scn.GetLSCard("rebel");
        var sister = scn.GetDSCard("sister");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var wastes = scn.GetDSCard("wastes");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(marketplace, sister, trooper);
        scn.MoveCardsToLocation(docks, rebel);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(trooper, docks);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(rebel, marketplace);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void ThirdSisterLetsYourCharactersHereMoveForFreeToSiteOpponentOccupies() {
        var scn = GetScenario();

        var rebel = scn.GetLSCard("rebel");
        var sister = scn.GetDSCard("sister");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var wastes = scn.GetDSCard("wastes");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(marketplace, sister, trooper);
        scn.MoveCardsToLocation(docks, rebel);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(trooper, docks);
        scn.PassAllResponses();
        assertAtLocation(docks, trooper);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void ThirdSisterDoesNotMakeMoveFreeToUnoccupiedSite() {
        var scn = GetScenario();

        var sister = scn.GetDSCard("sister");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(marketplace, sister, trooper);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(trooper, docks);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
