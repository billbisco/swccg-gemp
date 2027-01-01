package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_3_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("officer", "3_7");
                    put("trooper", "3_6");
                    put("plaintrooper", "2_18");
                    put("luke", "1_19");
                    put("corridor", "3_61");
                    put("snowtrench", "3_63");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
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
    public void EchoBaseTrooperOfficerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("officer").getBlueprint();

        assertEquals("Echo Base Trooper Officer", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ECHO_BASE_TROOPER);
        }});
    }

    /** Two adjacent Hoth sites are on table. */
    private void Setup(VirtualTableScenario scn) {
        var corridor = scn.GetLSCard("corridor");
        var snowtrench = scn.GetLSCard("snowtrench");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(snowtrench);
    }

    @Test
    public void EchoBaseTrooperOfficerDeploysOnlyOnHoth() {
        var scn = GetScenario();
        var officer = scn.GetLSCard("officer");
        var corridor = scn.GetLSCard("corridor");
        var snowtrench = scn.GetLSCard("snowtrench");

        Setup(scn);
        scn.MoveCardsToLSHand(officer);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(officer);
        assertTrue(scn.LSHasCardChoicesAvailable(corridor, snowtrench));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    /** Force used to deploy the card to the officer's site or to the other Hoth site. */
    private int DeployCostOf(VirtualTableScenario scn, String card, boolean toOfficersSite) {
        var officer = scn.GetLSCard("officer");
        var corridor = scn.GetLSCard("corridor");
        var snowtrench = scn.GetLSCard("snowtrench");
        Setup(scn);
        scn.MoveCardsToLocation(corridor, officer);
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard(card), toOfficersSite ? corridor : snowtrench);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void EchoBaseTrooperOfficerEchoBaseTroopersDeployForOneLessToSameSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        //test1: an Echo Base Trooper to his site
        //test2: to another site
        //test3: another trooper to his site
        assertEquals(2 - 1, DeployCostOf(scn, "trooper", true)); //test1
        assertEquals(2, DeployCostOf(GetScenario(), "trooper", false)); //test2
        assertEquals(2, DeployCostOf(GetScenario(), "plaintrooper", true)); //test3
    }

    /** Dark Side battles the officer; can the card at the adjacent site move there as a 'react'? */
    private boolean MayReact(VirtualTableScenario scn, String card) {
        var officer = scn.GetLSCard("officer");
        var corridor = scn.GetLSCard("corridor");
        var snowtrench = scn.GetLSCard("snowtrench");
        var vader = scn.GetDSCard("vader");
        Setup(scn);
        scn.MoveCardsToLocation(corridor, officer, vader);
        scn.MoveCardsToLocation(snowtrench, scn.GetLSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(corridor, "Initiate battle");
        return Offered(scn, VirtualTableScenario.LS, officer);
    }

    @Test
    public void EchoBaseTrooperOfficerYourTroopersMayMoveToSameHothSiteAsReact() {
        var scn = GetScenario();
        var officer = scn.GetLSCard("officer");
        var trooper = scn.GetLSCard("trooper");
        var plaintrooper = scn.GetLSCard("plaintrooper");
        //test1: a trooper
        //test2: not another Rebel
        assertTrue(MayReact(scn, "plaintrooper")); //test1
        scn.LSUseCardAction(officer);
        scn.LSChooseCard(plaintrooper);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(plaintrooper));
        assertFalse(MayReact(GetScenario(), "luke")); //test2
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
