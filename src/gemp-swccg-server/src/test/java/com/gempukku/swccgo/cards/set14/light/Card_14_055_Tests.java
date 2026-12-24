package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_055_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bravo", "14_55");
                    put("arven", "14_15");
                    put("rya", "14_17");
                    put("naboo", "12_78");
                    put("corvette", "1_140");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("kessel", "1_288");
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
    public void Bravo3StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bravo").getBlueprint();

        assertEquals("Bravo 3", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.N_1_STARFIGHTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.STARSHIP);
            add(Icon.REPUBLIC);
            add(Icon.NAV_COMPUTER);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BRAVO_SQUADRON);
        }});
    }

    @Test
    public void Bravo3DeploysForOneLessToNaboo() {
        var scn = GetScenario();
        //Wedge, who deploys aboard with it, costs 2
        var bravo = scn.GetLSCard("bravo");
        var naboo = scn.GetLSCard("naboo");
        var wedge = scn.GetLSCard("wedge");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLSHand(bravo, wedge);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(bravo);
        scn.LSChooseCard(wedge);
        scn.LSChooseCard(naboo);
        scn.PassAllResponses();
        assertAtLocation(naboo, bravo);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void Bravo3CostsOneToDeployElsewhere() {
        var scn = GetScenario();
        //Wedge, who deploys aboard with it, costs 2
        var bravo = scn.GetLSCard("bravo");
        var wedge = scn.GetLSCard("wedge");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLSHand(bravo, wedge);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(bravo);
        scn.LSChooseCard(wedge);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertAtLocation(kessel, bravo);
        assertEquals(force - 1 - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void Bravo3IsImmuneToAttritionLessThanFourWhileArvenPiloting() {
        var scn = GetScenario();
        //test1: not with another pilot
        //test2: with Arven
        var bravo = scn.GetLSCard("bravo");
        var arven = scn.GetLSCard("arven");
        var rya = scn.GetLSCard("rya");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, bravo);
        scn.BoardAsPilot(bravo, rya);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), bravo), scn.epsilon); //test1
        scn.MoveCardsToLSHand(rya);
        scn.BoardAsPilot(bravo, arven);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), bravo), scn.epsilon); //test2
    }

    /** Dark Side battles at the system, drawing destiny 5 (and Light Side 3). */
    private void BattleAt(VirtualTableScenario scn, PhysicalCardImpl system) {
        var arven = scn.GetLSCard("arven");
        var corvette = scn.GetLSCard("corvette");
        var destroyer = scn.GetDSCard("destroyer");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(system, destroyer, corvette);
        scn.BoardAsPilot(destroyer, vader);
        scn.BoardAsPilot(corvette, arven);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
    }

    @Test
    public void Bravo3OpponentsBattleDestinyDrawsAreOneLessWhileAtNaboo() {
        var scn = GetScenario();
        //Vader adds 1 to his draw; yours is unchanged
        var bravo = scn.GetLSCard("bravo");
        var rya = scn.GetLSCard("rya");
        var naboo = scn.GetLSCard("naboo");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, bravo);
        scn.BoardAsPilot(bravo, rya);
        BattleAt(scn, naboo);
        assertEquals(5 + 1 - 1, scn.GetDSTotalDestiny());
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void Bravo3OpponentsBattleDestinyDrawsAreUnchangedAtAnotherSystem() {
        var scn = GetScenario();
        var bravo = scn.GetLSCard("bravo");
        var rya = scn.GetLSCard("rya");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, bravo);
        scn.BoardAsPilot(bravo, rya);
        BattleAt(scn, kessel);
        assertEquals(5 + 1, scn.GetDSTotalDestiny());
    }
}
