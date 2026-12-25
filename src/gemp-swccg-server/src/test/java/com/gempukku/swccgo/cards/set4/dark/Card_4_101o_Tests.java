package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

/** IG-88 */
public class Card_4_101o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("bolt", "1_38"); // Restraining Bolt
                }},
                new HashMap<>() {{
                    put("card", "4_101o"); // IG-88
                    put("ship", "4_169"); // IG-2000
                    put("tatooine", "1_289"); // Tatooine
                    put("blaster", "1_317"); // Imperial Blaster
                    put("cannon", "4_178"); // IG-88's Pulse Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void IG88PrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("IG-88", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.DAGOBAH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.IG88);
        }});
        assertEquals(2, card.getIconCount(Icon.WARRIOR));
        assertEquals(5, card.getArmor(), scn.epsilon);
    }

    @Test
    public void IG88PrintedAddsTwoToPowerOfStarshipHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("ship"));
        scn.BoardAsPilot(scn.GetDSCard("ship"), scn.GetDSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetDSCard("ship")));
    }

    /** IG-88, alone with two different weapons, initiates battle against Luke. */
    private VirtualTableScenario GetBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("blaster"), scn.GetDSCard("cannon"));
        scn.DSActivateForceCheat(8);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }
    @Test
    public void IG88PrintedInitiatesBattleAndMayUseTwoDifferentWeapons() {
        var scn = GetBattle();
        assertTrue(scn.IsActiveBattle());
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("cannon"), "Fire"));
    }
    @Test
    public void IG88PrintedMayBeBattledAndIsImmuneToRestrainingBolt() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("bolt"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("bolt")));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(scn.GetDSStartingLocation()));
    }

    @Test
    public void IG88PrintedMayAssassinateCharacterHeHits() {
        var scn = GetBattle();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses") && !(scn.DSDecisionAvailable("esponses") && scn.DSCardActionAvailable(scn.GetDSCard("card"), "ssassinate")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "ssassinate");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("luke"));
    }
}
