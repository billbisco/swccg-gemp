package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("florn", "6_13");
                    put("florn2", "6_13");
                    put("dice", "1_7");
                    put("chamber", "6_81");
                    put("forest", "8_74");
                    put("jungle", "1_137");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");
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
    public void FlornLamproidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("florn").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side starts a battle there against Luke while Light Side holds a Florn Lamproid. */
    private void DSStartsBattle(VirtualTableScenario scn, PhysicalCardImpl where) {
        var florn = scn.GetLSCard("florn");
        var luke = scn.GetLSCard("luke");
        var tarkin = scn.GetDSCard("tarkin");
        scn.MoveCardsToLocation(where, luke, tarkin);
        scn.MoveCardsToLSHand(florn);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(where, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("ptional responses");
    }

    private void LSReacts(VirtualTableScenario scn, PhysicalCardImpl where) {
        var florn = scn.GetLSCard("florn");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(florn);
        scn.LSChooseCard(where);
        scn.PassAllResponses();
        assertAtLocation(where, florn);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void FlornLamproidDeploysAsAReactToForestSite() {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        DSStartsBattle(scn, forest);
        LSReacts(scn, forest);
    }

    @Test
    public void FlornLamproidDeploysAsAReactToJungleSite() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        DSStartsBattle(scn, jungle);
        LSReacts(scn, jungle);
    }

    @Test
    public void FlornLamproidCannotDeployAsAReactToOtherSites() {
        var scn = GetScenario();
        var florn = scn.GetLSCard("florn");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSStartsBattle(scn, site);
        assertFalse(scn.LSCardActionAvailable(florn));
    }

    @Test
    public void FlornLamproidPowerAndForfeitPlusTwoWhileDiceIbegonAtAudienceChamber() {
        var scn = GetScenario();
        //test1: not while Dice Ibegon is elsewhere
        var florn = scn.GetLSCard("florn");
        var dice = scn.GetLSCard("dice");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(site, florn, dice);
        assertEquals(1, scn.GetPower(florn)); //test1
        assertEquals(2, scn.GetForfeit(florn));
        scn.MoveCardsToLocation(chamber, dice);
        assertEquals(3, scn.GetPower(florn));
        assertEquals(4, scn.GetForfeit(florn));
    }

    /** Luke battles Tarkin at the Marketplace, draws 3 and Dark Side has to face this attrition. */
    private void LSBattles(VirtualTableScenario scn, int attrition) {
        var luke = scn.GetLSCard("luke");
        var tarkin = scn.GetDSCard("tarkin");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, tarkin);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("");
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(attrition, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void FlornLamproidCumulativelyAddsOneToAttritionInBattlesAtSameSite() {
        var scn = GetScenario();
        //test1: two of them, 3 + 2
        var florn = scn.GetLSCard("florn");
        var florn2 = scn.GetLSCard("florn2");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, florn, florn2);
        LSBattles(scn, 5); //test1
    }

    @Test
    public void FlornLamproidAddsNothingToAttritionInBattleElsewhere() {
        var scn = GetScenario();
        var florn = scn.GetLSCard("florn");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, florn);
        LSBattles(scn, 3);
    }
}
