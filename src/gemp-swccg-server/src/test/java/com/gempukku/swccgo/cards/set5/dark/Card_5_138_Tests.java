package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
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

public class Card_5_138_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("threepio", "1_5");
                    put("blaster", "1_153");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("echuta", "5_138");
                    put("e3po", "5_97");
                    put("trooper", "1_194");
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
    public void EChuTaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("echuta").getBlueprint();

        assertEquals("E Chu Ta", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }


    /** Marketplace holds E-3PO and the given cards; Dark Side has E Chu Ta in hand. */
    private void SetupProtocolDroid(VirtualTableScenario scn, Phase phase, PhysicalCardImpl... cards) {
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("echuta"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("e3po"));
        scn.MoveCardsToLocation(marketplace, cards);
        scn.SkipToPhase(phase);
    }

    @Test
    public void EChuTaCancelsGameTextOfCharacterPresentForRestOfTurn() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        SetupProtocolDroid(scn, Phase.CONTROL, luke);
        scn.DSPlayCard(scn.GetDSCard("echuta"), "Insult");
        scn.DSChooseCard(scn.GetDSCard("e3po"));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();

        assertTrue(luke.isGameTextCanceled());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("echuta"));
        for(int q=0;q<14;q++){System.out.println("ZZE"+scn.GetCurrentPhase()+scn.GetDecidingPlayer()+scn.GetCurrentDecision().getText()+scn.GetAvailableActions(scn.GetDecidingPlayer()));scn.PlayerPass(scn.GetDecidingPlayer());}
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(luke.isGameTextCanceled());
    }

    @Test
    public void EChuTaCannotInsultCharacterAtAnotherSite() {
        var scn = GetScenario();
        SetupProtocolDroid(scn, Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("echuta")));
    }

    @Test
    public void EChuTaStartsDroidBattleWithOneBattleDestinyEach() {
        var scn = GetScenario();
        var marketplace = scn.GetDSStartingLocation();
        SetupProtocolDroid(scn, Phase.BATTLE, scn.GetLSCard("threepio"));
        assertFalse(scn.DSCanInitiateBattle(marketplace));
        int forcePile = scn.GetDSForcePileCount();

        scn.DSPlayCard(scn.GetDSCard("echuta"), "Initiate battle");
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("e3po"), scn.GetLSCard("threepio")));
        assertEquals(forcePile - 1, scn.GetDSForcePileCount());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        scn.SkipToPowerSegment();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void EChuTaDoesNotStartBattleWherePresenceIs() {
        var scn = GetScenario();
        SetupProtocolDroid(scn, Phase.BATTLE, scn.GetLSCard("threepio"), scn.GetDSCard("trooper"));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("echuta"), "Initiate battle"));
    }

    @Test
    public void EChuTaDoesNotStartBattleOnOpponentsTurn() {
        var scn = GetScenario();
        SetupProtocolDroid(scn, Phase.BATTLE, scn.GetLSCard("threepio"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("echuta"), "Initiate battle"));
    }
}
