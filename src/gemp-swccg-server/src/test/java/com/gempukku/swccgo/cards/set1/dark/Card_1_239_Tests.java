package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_1_239_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("deployment", "1_61");
                    put("barrier", "1_105");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("collaboration", "1_239");
                    put("tarkin", "1_179");
                    put("tagge", "1_178");
                    put("motti", "1_164");
                    put("trooper", "1_194");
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
    public void DarkCollaborationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("collaboration").getBlueprint();

        assertEquals("Dark Collaboration", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    /** In a battle with these Imperials, may Dark Collaboration be played? */
    private boolean MayBePlayedInBattle(VirtualTableScenario scn, String first, String second) {
        var collaboration = scn.GetDSCard("collaboration");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(first), scn.GetDSCard(second), luke);
        scn.MoveCardsToDSHand(collaboration);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.DSCardPlayAvailable(collaboration);
    }

    @Test
    public void DarkCollaborationAddsTwoBattleDestinyIfTarkinAndTaggeOrMottiInBattleTogether() {
        var scn = GetScenario();
        //test1: with Tagge, with Motti
        //test2: not Tagge and Motti without Tarkin, nor Tarkin with another Imperial
        var collaboration = scn.GetDSCard("collaboration");
        assertTrue(MayBePlayedInBattle(GetScenario(), "tarkin", "motti")); //test1
        assertFalse(MayBePlayedInBattle(GetScenario(), "tagge", "motti")); //test2
        assertFalse(MayBePlayedInBattle(GetScenario(), "tarkin", "trooper")); //test2
        assertTrue(MayBePlayedInBattle(scn, "tarkin", "tagge")); //test1
        scn.DSPlayCard(collaboration);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, collaboration); //test1
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSBattleDestinyCount()); //test1
    }

    @Test
    public void DarkCollaborationCancelsRestrictedDeployment() {
        var scn = GetScenario();
        var collaboration = scn.GetDSCard("collaboration");
        var deployment = scn.GetLSCard("deployment");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(deployment);
        scn.MoveCardsToDSHand(collaboration);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(collaboration);
        scn.DSChooseCard(deployment);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, deployment);
    }

    @Test
    public void DarkCollaborationCancelsRebelBarrierBeingPlayed() {
        var scn = GetScenario();
        var collaboration = scn.GetDSCard("collaboration");
        var trooper = scn.GetDSCard("trooper");
        var barrier = scn.GetLSCard("barrier");
        scn.StartGame();
        scn.MoveCardsToDSHand(collaboration, trooper);
        scn.MoveCardsToLSHand(barrier);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        assertTrue(Offered(scn, VirtualTableScenario.LS, barrier));
        scn.LSPlayCard(barrier);
        if (scn.LSHasCardChoiceAvailable(trooper))
            scn.LSChooseCard(trooper);
        assertTrue(Offered(scn, VirtualTableScenario.DS, collaboration));
        scn.DSPlayCard(collaboration);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, barrier);
        assertInZone(Zone.LOST_PILE, collaboration);
    }
}
