package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_094_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("tempest", "8_170");
                    put("walker", "104_5");
                    put("blizzard", "3_154");
                    put("veers", "3_87");
                    put("tarkin", "1_179");
                    put("tie", "1_299");
                    put("card", "8_94");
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
    public void CommanderIgarStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();
        assertEquals("Commander Igar", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.ENDOR);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
        }});
    }


    @Test
    public void CommanderIgarAdds3ToPowerOfCombatVehicleHePilots() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("walker"));
        int power = scn.GetPower(scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("card"));
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("walker")));
    }

    private int battleDestinyDrawsWhilePiloting(String vehicle) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(vehicle), scn.GetDSCard("tarkin"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard(vehicle), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void CommanderIgarAddsOneBattleDestinyWhenPilotingTempest1OrNonUniqueAtAt() {
        var scn = GetScenario();
        int usual = battleDestinyDrawsWhilePiloting("blizzard");
        assertEquals(usual + 1, battleDestinyDrawsWhilePiloting("tempest"));
        assertEquals(usual + 1, battleDestinyDrawsWhilePiloting("walker"));
    }

    private VirtualTableScenario destinyJustDrawnWith(String companion, int force) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetDSCard(companion), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.EnsureDSForcePile(2);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(1);
        scn.DSChooseYes();
        return scn;
    }

    @Test
    public void CommanderIgarWithVeersMayUse2ForceToCancelAndRedrawBattleDestinyOnce() {
        var scn = GetScenario();
        scn = destinyJustDrawnWith("veers", 2);
        assertTrue(offered(scn, scn.DS, scn.GetDSCard("card")));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Cancel destiny");
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
        assertEquals(5, scn.GetDSTotalDestiny());
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void CommanderIgarMayNotRedrawWithoutVeersOrTagge() {
        var scn = GetScenario();
        scn = destinyJustDrawnWith("tarkin", 2);
        assertFalse(offered(scn, scn.DS, scn.GetDSCard("card")));
    }

    @Test
    public void CommanderIgarMayNotRedrawWithOnly1Force() {
        var scn = GetScenario();
        scn = destinyJustDrawnWith("veers", 1);
        assertFalse(offered(scn, scn.DS, scn.GetDSCard("card")));
    }
    /** Passes responses until the player is offered an action of the card, and returns if that happened. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision() != null && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, null)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
