package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_13");
                    put("falcon", "1_143");
                    put("red1", "1_144");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                }},
                15, 15,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GeneralCalrissianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasPowerAttribute());
        assertEquals(4, card.getPower(), scn.epsilon);
        assertTrue(card.hasAbilityAttribute());
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
            add(Keyword.GAMBLER);
        }});
    }

    private int ForceSpentToDeployAsPilot(VirtualTableScenario scn, PhysicalCardImpl starship, boolean hasPassengerSeat) {
        var lando = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), starship);
        scn.MoveCardsToLSHand(lando);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCard(lando);
        scn.LSChooseCard(starship);
        if (hasPassengerSeat) {
            scn.LSChoose("Pilot");
        }
        scn.PassAllResponses();
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void GeneralCalrissianDeploysForTwoLessAboardFalcon() {
        var scn = GetScenario();
        assertEquals(4 - 2, ForceSpentToDeployAsPilot(scn, scn.GetLSCard("falcon"), true));
    }

    @Test
    public void GeneralCalrissianDeploysAtFullCostAboardAnotherStarship() {
        var scn = GetScenario();
        assertEquals(4, ForceSpentToDeployAsPilot(scn, scn.GetLSCard("red1"), false));
    }

    private int BattleDestiniesWhenPiloting(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, starship, scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(starship, scn.GetLSCard("card"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToPowerSegment();
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void GeneralCalrissianAddsPowerToAnyStarshipAndManeuverAndBattleDestinyToFreighterOnly() {
        //test1: Falcon power 3 + 3, maneuver 4 + 1, one battle destiny with ability 3 alone
        //test2: Red 1 power 3 + 3, maneuver 4, no battle destiny
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        assertEquals(1, BattleDestiniesWhenPiloting(scn, falcon)); //test1
        assertEquals(6, scn.GetPower(falcon));
        assertEquals(5, scn.GetManeuver(falcon));
        var scn2 = GetScenario();
        var red1 = scn2.GetLSCard("red1");
        assertEquals(0, BattleDestiniesWhenPiloting(scn2, red1)); //test2
        assertEquals(6, scn2.GetPower(red1));
        assertEquals(4, scn2.GetManeuver(red1));
    }
}
