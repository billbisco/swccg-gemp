package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_8_115_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("wallen", "8_115");
                    put("stormtrooper", "1_194");
                    put("warRoom", "1_287");
                }},
                20, 20,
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
    public void SergeantWallenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wallen").getBlueprint();

        assertEquals("Sergeant Wallen", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.STORMTROOPER);
        }});
    }

    @Test
    public void SergeantWallenDeploysFreeToABattleYouJustInitiatedAtABattlegroundSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var wallen = scn.GetDSCard("wallen");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, stormtrooper);
        scn.MoveCardsToDSHand(wallen);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(wallen);
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, wallen);
        assertTrue(scn.IsParticipatingInBattle(wallen));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void SergeantWallenMayNotDeployToABattleAtANonBattlegroundSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var wallen = scn.GetDSCard("wallen");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, trooper, stormtrooper);
        scn.MoveCardsToDSHand(wallen);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(warRoom);
        scn.PassForceUseResponses();
        assertFalse(scn.DSCardPlayAvailable(wallen));
    }

    @Test
    public void SergeantWallenMayNotDeployToABattleOpponentInitiated() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var wallen = scn.GetDSCard("wallen");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, stormtrooper);
        scn.MoveCardsToDSHand(wallen);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        while (!scn.AwaitingLSWeaponsSegmentActions()) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(wallen));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
