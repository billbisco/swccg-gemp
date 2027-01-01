package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_118_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("kyneugh", "9_118");
                    put("emperor", "9_109");
                    put("throne", "9_147");
                    put("bay", "9_145");
                    put("city", "7_277");
                    put("pike", "9_179");
                    put("guard", "9_119");
                    put("guard2", "9_119");
                    put("trooper", "1_194");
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
    public void MynKyneughStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("kyneugh").getBlueprint();

        assertEquals("Myn Kyneugh", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROYAL_GUARD);
            add(Keyword.LEADER);
        }});
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void MynKyneughDeploysOnlyOnCoruscantOrToEmperorsSiteOrRelatedSite() {
        var scn = GetScenario();
        //test1: with Emperor on Death Star II: his site, a related site and Coruscant
        //test2: not the starting site
        var kyneugh = scn.GetDSCard("kyneugh");
        var emperor = scn.GetDSCard("emperor");
        var throne = scn.GetDSCard("throne");
        var bay = scn.GetDSCard("bay");
        var city = scn.GetDSCard("city");
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(city);
        scn.MoveCardsToLocation(throne, emperor);
        scn.MoveCardsToDSHand(kyneugh);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(kyneugh);
        assertTrue(scn.DSHasCardChoicesAvailable(throne, bay, city)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(market)); //test2
        scn.DSChooseCard(bay);
        scn.PassAllResponses();
        assertAtLocation(bay, kyneugh); //test1
    }

    @Test
    public void MynKyneughMayNotDeployToDeathStarIIWithoutEmperor() {
        var scn = GetScenario();
        var kyneugh = scn.GetDSCard("kyneugh");
        var throne = scn.GetDSCard("throne");
        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToDSHand(kyneugh);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(kyneugh));
    }

    @Test
    public void MynKyneughAddsOneBattleDestinyWhenArmedWithForcePike() {
        var scn = GetScenario();
        for (var armed : new boolean[] {false, true}) {
            scn = GetScenario();
        var kyneugh = scn.GetDSCard("kyneugh");
        var pike = scn.GetDSCard("pike");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), kyneugh, scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
            if (armed)
                scn.AttachCardsTo(kyneugh, pike);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
            scn.SkipToPowerSegment();
            assertEquals(armed ? 2 : 1, scn.GetDSBattleDestinyCount());
        }
    }

    @Test
    public void MynKyneughYourTroopersAndRoyalGuardsMayDeployHereAsReactForFree() {
        var scn = GetScenario();
        //test1: a stormtrooper, for free
        //test2: not another Imperial
        for (var name : new String[] {"trooper", "guard", "vader"}) {
            scn = GetScenario();
        var kyneugh = scn.GetDSCard("kyneugh");
        var city = scn.GetDSCard("city");
        var emperor = scn.GetDSCard("emperor");
            var card = scn.GetDSCard(name);
            scn.StartGame();
            scn.MoveLocationToTable(city);
            scn.MoveCardsToLocation(city, kyneugh, scn.GetLSCard("luke"));
            scn.MoveCardsToDSHand(card);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(3);
            scn.EnsureDSForcePile(8);
            scn.SkipToPhase(Phase.BATTLE);
            int force = scn.GetDSForcePileCount();
            scn.LSUseCardAction(city, "Initiate battle");
            boolean offered = Offered(scn, VirtualTableScenario.DS, kyneugh);
            assertEquals(!name.equals("vader"), offered); //test2
            if (offered) {
                scn.DSUseCardAction(kyneugh);
                scn.PassAllResponses();
                assertTrue(scn.IsParticipatingInBattle(card)); //test1
                assertEquals(force, scn.GetDSForcePileCount()); //test1
            }
        }
    }

    @Test
    public void MynKyneughAddsOneToDefenseValueOfOtherRoyalGuardsAtSameAndRelatedSites() {
        var scn = GetScenario();
        //test1: same and related site
        //test2: not himself
        //test3: not elsewhere
        //test4: not another Imperial
        var kyneugh = scn.GetDSCard("kyneugh");
        var guard = scn.GetDSCard("guard");
        var guard2 = scn.GetDSCard("guard2");
        var trooper = scn.GetDSCard("trooper");
        var throne = scn.GetDSCard("throne");
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(throne, guard, trooper);
        scn.MoveCardsToLocation(bay, guard2);
        int guardDefense = scn.GetDefense(guard);
        int trooperDefense = scn.GetDefense(trooper);
        scn.MoveCardsToLocation(throne, kyneugh);
        assertEquals(guardDefense + 1, scn.GetDefense(guard)); //test1
        assertEquals(guardDefense + 1, scn.GetDefense(guard2)); //test1
        assertEquals(3, scn.GetDefense(kyneugh)); //test2
        assertEquals(trooperDefense, scn.GetDefense(trooper)); //test4
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), guard);
        assertEquals(guardDefense, scn.GetDefense(guard)); //test3
    }
}
