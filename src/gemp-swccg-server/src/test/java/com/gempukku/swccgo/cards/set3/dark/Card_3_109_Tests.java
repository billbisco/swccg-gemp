package com.gempukku.swccgo.cards.set3.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_109_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("trooperL", "1_28");
                    put("dodonna", "1_10");
                    put("talz", "1_31");
                }},
                new HashMap<>() {{
                    put("dsAlly", "1_168");
                    put("responsibility", "3_109");
                    put("warRoom", "3_145");
                    put("corridor", "3_146");
                    put("trooper", "1_194");
                    put("dsWarRoom", "1_287");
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
    public void ResponsibilityOfCommandStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("responsibility").getBlueprint();

        assertEquals("Responsibility Of Command", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ResponsibilityOfCommandCostsTwoForceAndTargetsRebelWithForfeitAboveFourOrLeader() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var trooperL = scn.GetLSCard("trooperL");
        var talz = scn.GetLSCard("talz");
        var responsibility = scn.GetDSCard("responsibility");
        var warRoom = scn.GetDSCard("warRoom");
        var dsWarRoom = scn.GetDSCard("dsWarRoom");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(dsWarRoom);
        scn.MoveCardsToLocation(dsSite, han, trooperL, talz);
        scn.MoveCardsToDSHand(responsibility);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(responsibility);
        assertTrue(scn.DSHasCardChoiceNotAvailable(dsWarRoom));
        scn.DSChooseCard(warRoom);
        assertTrue(scn.DSHasCardChoicesNotAvailable(trooperL, talz));
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(warRoom, responsibility));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void ResponsibilityOfCommandStopsOpponentFromBattlingAndDrainingWhereTargetIs() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var dodonna = scn.GetLSCard("dodonna");
        var dsAlly = scn.GetDSCard("dsAlly");
        var responsibility = scn.GetDSCard("responsibility");
        var warRoom = scn.GetDSCard("warRoom");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(dsSite, han);
        scn.MoveCardsToLocation(lsSite, dodonna);
        scn.MoveCardsToDSHand(responsibility);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(responsibility);
        scn.DSChooseCard(warRoom);
        assertTrue(scn.DSHasCardChoicesAvailable(han, dodonna));
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(dsSite));
        assertTrue(scn.LSForceDrainAvailable(lsSite));
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.MoveCardsToLocation(lsSite, dsAlly);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(dsSite));
        assertTrue(scn.LSCanInitiateBattle(lsSite));
        scn.SkipToDSTurn(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(dsSite));
    }

    @Test
    public void ResponsibilityOfCommandIsCanceledWhenReachedByTarget() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var responsibility = scn.GetDSCard("responsibility");
        var warRoom = scn.GetDSCard("warRoom");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(warRoom);
        assertTrue(scn.IsAdjacentTo(corridor, warRoom));
        scn.MoveCardsToLocation(corridor, han);
        scn.MoveCardsToDSHand(responsibility);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(responsibility);
        scn.DSChooseCard(warRoom);
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(warRoom, responsibility));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(han, warRoom);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, responsibility);
    }
}
