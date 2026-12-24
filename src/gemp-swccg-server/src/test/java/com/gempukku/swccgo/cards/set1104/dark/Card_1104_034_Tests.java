package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

public class Card_1104_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("haven", "5_24");
                    put("fleetAction", "9_2");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("squadron", "1104_34");
                    put("yavin", "1_296");
                    put("hoth", "3_143");
                    put("dantooine", "1_282");
                    put("devastator", "1_301");
                    put("executor", "4_167");
                    put("pilot", "1_165");
                    put("alienPilot", "6_103");
                }},
                60, 60,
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
    public void DeathSquadronStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("squadron").getBlueprint();

        assertEquals("Death Squadron", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private int forceSpentDeploying(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        scn.DSChooseCard(target);
        if (card.getBlueprint().getCardCategory() == CardCategory.CHARACTER) scn.DSChoose("Pilot");
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    private void readyToDeploy(VirtualTableScenario scn, PhysicalCardImpl... hand) {
        var yavin = scn.GetDSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.AttachCardsTo(yavin, scn.GetDSCard("squadron"));
        scn.MoveCardsToDSHand(hand);
        scn.DSActivateForceCheat(25);
        scn.SkipToPhase(Phase.DEPLOY);
    }


    @Test
    public void DeathSquadronDeploysOnlyOnARebelBaseSystem() {
        var scn = GetScenario();
        var squadron = scn.GetDSCard("squadron");
        var yavin = scn.GetDSCard("yavin");
        var hoth = scn.GetDSCard("hoth");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToDSHand(squadron);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(squadron);
        assertTrue(scn.DSHasCardChoicesAvailable(yavin, hoth));
        assertFalse(scn.DSHasCardChoiceAvailable(dantooine));
    }

    @Test
    public void DeathSquadronReducesStarDestroyerDeployCostHere() {
        var scn = GetScenario();
        var devastator = scn.GetDSCard("devastator");
        var yavin = scn.GetDSCard("yavin");
        readyToDeploy(scn, devastator);
        assertEquals(7, forceSpentDeploying(scn, devastator, yavin)); //8 printed
    }

    @Test
    public void DeathSquadronDoesNotReduceStarDestroyerDeployCostElsewhere() {
        var scn = GetScenario();
        var devastator = scn.GetDSCard("devastator");
        var dantooine = scn.GetDSCard("dantooine");
        readyToDeploy(scn, devastator);
        assertEquals(8, forceSpentDeploying(scn, devastator, dantooine));
    }

    @Test
    public void DeathSquadronDoesNotReduceExecutorDeployCost() {
        var scn = GetScenario();
        var executor = scn.GetDSCard("executor");
        var yavin = scn.GetDSCard("yavin");
        readyToDeploy(scn, executor);
        int printed = Math.round(executor.getBlueprint().getDeployCost());
        assertEquals(printed, forceSpentDeploying(scn, executor, yavin));
    }

    @Test
    public void DeathSquadronReducesImperialPilotDeployCostHere() {
        var scn = GetScenario();
        var devastator = scn.GetDSCard("devastator");
        var pilot = scn.GetDSCard("pilot");
        var yavin = scn.GetDSCard("yavin");
        readyToDeploy(scn, pilot);
        scn.MoveCardsToLocation(yavin, devastator);
        assertEquals(1, forceSpentDeploying(scn, pilot, devastator)); //2 printed
    }

    @Test
    public void DeathSquadronDoesNotReduceAlienPilotDeployCostHere() {
        var scn = GetScenario();
        var devastator = scn.GetDSCard("devastator");
        var alienPilot = scn.GetDSCard("alienPilot");
        var yavin = scn.GetDSCard("yavin");
        readyToDeploy(scn, alienPilot);
        scn.MoveCardsToLocation(yavin, devastator);
        assertEquals(2, forceSpentDeploying(scn, alienPilot, devastator));
    }

    @Test
    public void DeathSquadronKeepsStarDestroyerPilotedByAUniqueImperialFromHavingPowerReduced() {
        var scn = GetScenario();
        var squadron = scn.GetDSCard("squadron");
        var yavin = scn.GetDSCard("yavin");
        var dantooine = scn.GetDSCard("dantooine");
        var devastator = scn.GetDSCard("devastator");
        var pilot = scn.GetDSCard("pilot");
        var fleetAction = scn.GetLSCard("fleetAction");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, devastator);
        int power = scn.GetPower(devastator);
        scn.MoveCardsToLSSideOfTable(fleetAction);
        assertEquals(power - 2, scn.GetPower(devastator));

        //test1: no unique Imperial pilot aboard
        scn.AttachCardsTo(yavin, squadron);
        assertEquals(power - 2, scn.GetPower(devastator)); //test1

        //test2: piloted by a unique Imperial (who adds 2)
        scn.BoardAsPilot(devastator, pilot);
        assertEquals(power + 2, scn.GetPower(devastator)); //test2

        //test3: without Death Squadron it is reduced again
        scn.MoveCardsToTopOfOwnLostPile(squadron);
        assertEquals(power, scn.GetPower(devastator)); //test3
    }

    @Test
    public void DeathSquadronCancelsHavenHere() {
        var scn = GetScenario();
        var squadron = scn.GetDSCard("squadron");
        var yavin = scn.GetDSCard("yavin");
        var haven = scn.GetLSCard("haven");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.AttachCardsTo(yavin, haven);
        scn.MoveCardsToDSHand(squadron);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(squadron);
        scn.DSChooseCard(yavin);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(yavin, squadron));
        assertInZone(Zone.LOST_PILE, haven);
    }

    @Test
    public void DeathSquadronDoesNotCancelHavenAtAnotherSystem() {
        var scn = GetScenario();
        var squadron = scn.GetDSCard("squadron");
        var yavin = scn.GetDSCard("yavin");
        var hoth = scn.GetDSCard("hoth");
        var haven = scn.GetLSCard("haven");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(hoth);
        scn.AttachCardsTo(hoth, haven);
        scn.MoveCardsToDSHand(squadron);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(squadron);
        scn.DSChooseCard(yavin);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(hoth, haven));
    }

    @Test
    public void DeathSquadronIsLostWhenOpponentControlsTheSystem() {
        var scn = GetScenario();
        var squadron = scn.GetDSCard("squadron");
        var yavin = scn.GetDSCard("yavin");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.AttachCardsTo(yavin, squadron);
        scn.MoveCardsToLSHand(xwing);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(yavin, squadron));
        scn.LSDeployCardAndPassResponses(xwing, yavin);
        assertInZone(Zone.LOST_PILE, squadron);
    }
}
