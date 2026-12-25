package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_062_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("path", "5_62");
                    put("trooper", "1_28");
                    put("leader", "1_19");
                }},
                new HashMap<>() {{
                    put("corridor", "1_286");
                    put("block", "1_284");
                    put("rite", "5_151");
                    put("opposing", "1_194");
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
    public void PathOfLeastResistanceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("path").getBlueprint();

        assertEquals("Path Of Least Resistance", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void PathOfLeastResistanceRelocatesYourCharacterToRelatedInteriorMobileSite() {
        var scn = GetScenario();
        var path = scn.GetLSCard("path");
        var trooper = scn.GetLSCard("trooper");
        var leader = scn.GetLSCard("leader");
        var corridor = scn.GetDSCard("corridor");
        var block = scn.GetDSCard("block");
        var opposing = scn.GetDSCard("opposing");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(block);
        scn.MoveCardsToLocation(corridor, trooper, opposing);
        scn.MoveCardsToLocation(dsSite, leader);
        scn.MoveCardsToLSHand(path);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(path);
        assertTrue(scn.LSHasCardChoicesNotAvailable(opposing, leader));
        scn.LSChooseCard(trooper);
        scn.LSChooseCard(block);
        scn.PassAllResponses();
        assertAtLocation(block, trooper);
        assertInZone(Zone.LOST_PILE, path);
    }

    @Test
    public void PathOfLeastResistanceNeedsARelatedInteriorMobileSite() {
        var scn = GetScenario();
        var path = scn.GetLSCard("path");
        var trooper = scn.GetLSCard("trooper");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, trooper);
        scn.MoveCardsToLSHand(path);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(path));
    }

    @Test
    public void PathOfLeastResistanceCancelsRiteOfPassage() {
        var scn = GetScenario();
        var path = scn.GetLSCard("path");
        var trooper = scn.GetLSCard("trooper");
        var corridor = scn.GetDSCard("corridor");
        var block = scn.GetDSCard("block");
        var rite = scn.GetDSCard("rite");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(block);
        scn.MoveCardsToLocation(corridor, trooper);
        scn.MoveCardsToLSHand(path);
        scn.MoveCardsToDSHand(rite);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PassBattleActions();
        scn.DSPlayCard(rite);
        scn.DSChooseCard(trooper);
        scn.DSChooseCard(block);
        scn.LSPlayCard(path);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, rite, path);
        assertAtLocation(corridor, trooper);
        assertTrue(scn.AwaitingLSMovePhaseActions());
    }
}
