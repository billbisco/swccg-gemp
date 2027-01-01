package com.gempukku.swccgo.cards.set107.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_107_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("alter", "1_71");
                    put("yoda", "4_2");
                }},
                new HashMap<>() {{
                    put("flagship", "107_4");
                    put("executor", "4_167");
                    put("destroyer", "1_302");
                    put("destroyer2", "1_302");
                    put("comm", "4_159");
                    put("control", "4_160");
                    put("holo", "4_161");
                    put("corridor", "4_162");
                    put("chamber", "4_163");
                    put("tie", "1_304");
                    put("dantooine", "1_282");
                    put("kessel", "1_288");
                    put("fighter", "9_156");
                }},
                30, 30,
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
    public void FlagshipOperationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("flagship").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SECOND_ANTHOLOGY, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** Executor at Dantooine with its five sites deployed. */
        private void SetUpExecutor(VirtualTableScenario scn) {
            scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("executor"));
            for (String site : new String[]{"comm", "control", "holo", "corridor", "chamber"})
                scn.MoveLocationToTable(scn.GetDSCard(site));
        }

    @Test
    public void FlagshipOperationsDeploysOnlyOnAStarDestroyerWithFiveExecutorSitesOnTable() {
        var scn = GetScenario();
        //test1: four Executor sites are not enough
        //test2: with five it deploys on a Star Destroyer, not on a starfighter
        var flagship = scn.GetDSCard("flagship");
        var dantooine = scn.GetDSCard("dantooine");
        var executor = scn.GetDSCard("executor");
        var comm = scn.GetDSCard("comm");
        var control = scn.GetDSCard("control");
        var holo = scn.GetDSCard("holo");
        var corridor = scn.GetDSCard("corridor");
        var chamber = scn.GetDSCard("chamber");
        var tie = scn.GetDSCard("tie");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, executor, tie, destroyer);
        scn.MoveLocationToTable(comm);
        scn.MoveLocationToTable(control);
        scn.MoveLocationToTable(holo);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToDSHand(flagship);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(flagship)); //test1

        scn.MoveLocationToTable(chamber);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(flagship);
        assertTrue(scn.DSHasCardChoicesAvailable(executor, destroyer)); //test2
        assertTrue(scn.DSHasCardChoiceNotAvailable(tie));
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(destroyer, flagship));
    }

    @Test
    public void FlagshipOperationsMakesYourTIEsForfeitAndDestinyPlusTwo() {
        var scn = GetScenario();
        //test1: TIE Fighter forfeit 2 and destiny 1
        //test2: opponent's X-wing and your other starfighter are unchanged
        var xwing = scn.GetLSCard("xwing");
        var flagship = scn.GetDSCard("flagship");
        var executor = scn.GetDSCard("executor");
        var tie = scn.GetDSCard("tie");
        var dantooine = scn.GetDSCard("dantooine");
        var fighter = scn.GetDSCard("fighter");

        scn.StartGame();
        SetUpExecutor(scn);
        scn.MoveCardsToLocation(dantooine, tie, xwing, fighter);
        scn.AttachCardsTo(executor, flagship);
        assertEquals(4, scn.GetForfeit(tie)); //test1
        assertEquals(3, scn.GetDestiny(tie));
        assertEquals(4, scn.GetForfeit(xwing)); //test2
        assertEquals(5, scn.GetForfeit(fighter));
        assertEquals(3, scn.GetDestiny(fighter));
    }

    @Test
    public void FlagshipOperationsMakesYourTIEsDeployMinusOne() {
        var scn = GetScenario();
        //test1: a TIE Fighter (1) deploys free to a system without a capital starship
        var flagship = scn.GetDSCard("flagship");
        var executor = scn.GetDSCard("executor");
        var tie = scn.GetDSCard("tie");
        var kessel = scn.GetDSCard("kessel");
        var fighter = scn.GetDSCard("fighter");

        scn.StartGame();
        SetUpExecutor(scn);
        scn.MoveLocationToTable(kessel);
        scn.AttachCardsTo(executor, flagship);
        scn.MoveCardsToDSHand(tie, fighter);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        assertEquals(0, scn.GetDeployCost(tie)); //test1
        assertEquals(3, scn.GetDeployCost(fighter));
    }

    @Test
    public void FlagshipOperationsMakesYourImperialCapitalStarshipsDeployMinusThreeWhereYouHaveATIE() {
        var scn = GetScenario();
        //test1: at the system with your TIE
        //test2: at a system without one
        var flagship = scn.GetDSCard("flagship");
        var executor = scn.GetDSCard("executor");
        var tie = scn.GetDSCard("tie");
        var dantooine = scn.GetDSCard("dantooine");
        var destroyer = scn.GetDSCard("destroyer");
        var destroyer2 = scn.GetDSCard("destroyer2");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        SetUpExecutor(scn);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetDSCard("fighter"));
        scn.AttachCardsTo(executor, flagship);
        scn.MoveCardsToLocation(dantooine, tie);
        scn.MoveCardsToDSHand(destroyer, destroyer2);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(14);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(destroyer);
        scn.DSChooseCard(dantooine);
        scn.PassAllResponses();
        assertAtLocation(dantooine, destroyer);
        assertEquals(force - 5, scn.GetDSForcePileCount()); //test1

        scn.LSPass();
        force = scn.GetDSForcePileCount();
        scn.DSDeployCard(destroyer2);
        scn.DSChooseCard(kessel);
        scn.PassAllResponses();
        assertAtLocation(kessel, destroyer2);
        assertEquals(force - 7, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void FlagshipOperationsAddsOneToEachOfYourBattleDestinyDrawsAtSystemsWhereYouHaveATIE() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var flagship = scn.GetDSCard("flagship");
        var executor = scn.GetDSCard("executor");
        var tie = scn.GetDSCard("tie");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        SetUpExecutor(scn);
        scn.MoveCardsToLocation(dantooine, tie, xwing);
        scn.AttachCardsTo(executor, flagship);
        scn.DSStartBattleAndSkipToWeaponsSegment(dantooine);
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(4, scn.GetDSTotalDestiny());
    }

    @Test
    public void FlagshipOperationsIsImmuneToAlterOnlyOnExecutor() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        var yoda = scn.GetLSCard("yoda");
        var flagship = scn.GetDSCard("flagship");
        var executor = scn.GetDSCard("executor");
        var destroyer = scn.GetDSCard("destroyer");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        SetUpExecutor(scn);
        scn.MoveCardsToLocation(dantooine, destroyer);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), yoda);
        scn.AttachCardsTo(executor, flagship);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(alter));

        scn.AttachCardsTo(destroyer, flagship);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(alter));
    }
}
