package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Theron Nett */
public class Card_7_046_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("theronNett", "7_46");
                    put("red10", "7_145"); // Red 10
                    put("xwing", "1_146"); // X-wing
                    put("mantell", "3_64"); // Ord Mantell
                    put("corvette", "1_140"); // Corellian Corvette
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("kessel", "1_288"); // Kessel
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
    public void TheronNettStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("theronNett").getBlueprint();
        
        assertEquals("Theron Nett", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.REBEL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void TheronNettAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var theronNett = scn.GetLSCard("theronNett");
        var mantell = scn.GetLSCard("mantell");
        var corvette = scn.GetLSCard("corvette");
        scn.StartGame();
        scn.MoveLocationToTable(mantell);
        scn.MoveCardsToLocation(mantell, corvette);
        int power = scn.GetPower(corvette);
        scn.BoardAsPilot(corvette, theronNett);
        assertEquals(power + 2, scn.GetPower(corvette));
    }

    /** Theron Nett's starship battles a TIE Fighter (power 1); returns the battle damage against Dark Side with a destiny of 4 on top of Light Side's Reserve Deck. */
    private int GetBattleDamage(String ship) {
        var scn = GetScenario();
        var theronNett = scn.GetLSCard("theronNett");
        var mantell = scn.GetLSCard("mantell");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(mantell);
        scn.MoveCardsToLocation(mantell, scn.GetLSCard(ship), tie);
        scn.BoardAsPilot(scn.GetLSCard(ship), theronNett);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(mantell);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(4);
        scn.SkipToDamageSegment(true);
        while (!(scn.AwaitingDSBattleDamagePayment())) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.GetUnpaidDSBattleDamage();
    }

    @Test
    public void TheronNettPilotingRedTenAddsOneDestinyToTotalPowerOnly() {
        var scn = GetScenario();
        //test1: Red 10: 3 + 2 + 4 against 1
        //test2: Millennium Falcon: 3 + 2 against 1
        assertEquals(3 + 2 + 4 - 1, GetBattleDamage("red10")); //test1
        assertEquals(3 + 2 - 1, GetBattleDamage("falcon")); //test2
    }

    @Test
    public void TheronNettAddsOneToYourForceDrainsAtOrdMantellSystemOnly() {
        var scn = GetScenario();
        var theronNett = scn.GetLSCard("theronNett");
        var red10 = scn.GetLSCard("red10");
        var mantell = scn.GetLSCard("mantell");
        scn.StartGame();
        scn.MoveLocationToTable(mantell);
        scn.MoveCardsToLocation(mantell, red10);
        scn.BoardAsPilot(red10, theronNett);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(mantell);
        scn.PassForceDrainStartResponses();
        assertEquals(scn.GetDSIconsOnLocation(mantell) + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void TheronNettDoesNotAddToForceDrainsAtAnotherSystem() {
        var scn = GetScenario();
        var theronNett = scn.GetLSCard("theronNett");
        var red10 = scn.GetLSCard("red10");
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, red10);
        scn.BoardAsPilot(red10, theronNett);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(kessel);
        scn.PassForceDrainStartResponses();
        assertEquals(scn.GetDSIconsOnLocation(kessel), scn.GetForceDrainTotal());
    }
}
