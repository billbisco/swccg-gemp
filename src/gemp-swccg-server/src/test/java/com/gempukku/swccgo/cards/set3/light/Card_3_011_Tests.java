package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_3_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("webb", "3_011"); // Jeroen Webb (spy pilot)
                    put("falcon", "1_143"); // Millennium Falcon (empty starfighter, no permanent pilot)
                    put("leader", "1_29");
                    put("luke", "1_19");
                    put("site", "5_79");
                }},
                new HashMap<>() {{
                    put("deathStar", "2_143"); // Death Star system (no Light Force icons)
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void JeroenWebbStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("webb").getBlueprint();
        
        assertEquals("Jeroen Webb", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.REBEL);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    @Test
    public void JeroenWebbMayDeployWithUnpilotedStarshipToSystemWithoutPresenceOrForceIcons() {
        // AR, Spy: a spy deploying simultaneously with another card lets both deploy without presence or Force icons.
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var webb = scn.GetLSCard("webb");
        var deathStar = scn.GetDSCard("deathStar");

        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        scn.MoveCardsToLSHand(falcon, webb);
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.LSDeployAvailable(falcon));
        scn.LSDeployCard(falcon);
        assertTrue(scn.LSHasCardChoiceAvailable(webb));
        scn.LSChooseCard(webb);
        assertTrue(scn.LSHasCardChoiceAvailable(deathStar));
        scn.LSChooseCard(deathStar);
        scn.PassAllResponses();

        assertTrue(scn.CardsAtLocation(deathStar, falcon));
        assertTrue(scn.IsAboardAsPilot(falcon, webb));
    }

    @Test
    public void JeroenWebbAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        //test1: piloting adds 2
        //test2: riding as passenger adds nothing

        var webb = scn.GetLSCard("webb");
        var luke = scn.GetLSCard("luke");
        var falcon = scn.GetLSCard("falcon");
        var system = scn.GetLSStartingLocation();
        float printed = falcon.getBlueprint().getPower();

        scn.StartGame();
        scn.MoveCardsToLocation(system, falcon);
        scn.BoardAsPilot(falcon, webb);
        assertEquals(printed + 2, scn.GetPower(falcon), scn.epsilon); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("leader"));
        float withLeader = scn.GetPower(scn.GetLSCard("falcon"));
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("webb"));
        assertEquals(withLeader, scn.GetPower(scn.GetLSCard("falcon")), scn.epsilon); //test2
    }

    /** Dark Side battles with Tarkin and draws a battle destiny of 4; returns Dark Side's total battle destiny. */
    private int OpponentsTotalBattleDestiny(VirtualTableScenario scn, String... rebels) {
        var site = scn.GetLSCard("site");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        for (String rebel : rebels)
            scn.MoveCardsToLocation(site, scn.GetLSCard(rebel));
        scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(4);
        scn.PrepareLSDestiny(4);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void JeroenWebbInBattleWithARebelLeaderSubtractsOneFromOpponentsTotalBattleDestiny() {
        //test1: with a Rebel leader, 4 - 1; your own total is not reduced
        //test2: with a Rebel that is not a leader, 4
        //test3: a Rebel leader without Webb, 4
        var scn = GetScenario();
        assertEquals(3, OpponentsTotalBattleDestiny(scn, "webb", "leader")); //test1
        assertEquals(4, scn.GetLSTotalDestiny()); //test1

        assertEquals(4, OpponentsTotalBattleDestiny(GetScenario(), "webb", "luke")); //test2
        assertEquals(4, OpponentsTotalBattleDestiny(GetScenario(), "leader", "luke")); //test3
    }
}
