package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_200_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("panno", "9_27");
                    put("panno2", "2_18");
                }},
                new HashMap<>() {{
                    put("rystall", "7_200");
                    put("techmor", "2_105");
                    put("stormtrooper", "1_194");
                    put("dock", "12_166");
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
    public void RystallStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rystall").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void RystallPowerAndForfeitPlusTwoAtCoruscantSite() {
        var scn = GetScenario();
        var rystall = scn.GetDSCard("rystall");
        var dock = scn.GetDSCard("dock");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(dock);
        scn.MoveCardsToLocation(site, rystall);
        assertEquals(1, scn.GetPower(rystall));
        assertEquals(3, scn.GetForfeit(rystall));
        scn.MoveCardsToLocation(dock, rystall);
        assertEquals(3, scn.GetPower(rystall));
        assertEquals(5, scn.GetForfeit(rystall));
    }

    /** With Rystall at the Marketplace and 3 cards lost Dark Side deploys the card. */
    private void DSDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where) {
        var rystall = scn.GetDSCard("rystall");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, rystall);
        scn.MoveCardsToDSHand(card);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(where);
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("ptional responses") && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(rystall)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void RystallMayRetrieveOneForceEachTimeYouDeployAMusicianToSameSite() {
        var scn = GetScenario();
        var rystall = scn.GetDSCard("rystall");
        var techmor = scn.GetDSCard("techmor");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSDeploys(scn, techmor, site);
        scn.DSUseCardAction(rystall);
        scn.PassAllResponsesUntil("Choose Deploy action");
        assertEquals(2, scn.GetDSLostPileCount());
    }

    @Test
    public void RystallMayDeclineToRetrieveForce() {
        var scn = GetScenario();
        var techmor = scn.GetDSCard("techmor");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSDeploys(scn, techmor, site);
        scn.PassAllResponsesUntil("Choose Deploy action");
        assertEquals(3, scn.GetDSLostPileCount());
    }

    @Test
    public void RystallRetrievesNothingForAMusicianDeployedElsewhere() {
        var scn = GetScenario();
        var techmor = scn.GetDSCard("techmor");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        DSDeploys(scn, techmor, chasm);
        scn.LSExpectDecision("Choose Deploy action");
    }

    @Test
    public void RystallRetrievesNothingForAnotherCharacterDeployedToSameSite() {
        var scn = GetScenario();
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSDeploys(scn, stormtrooper, site);
        scn.LSExpectDecision("Choose Deploy action");
    }

    @Test
    public void RystallCharmsOneMaleOfAbilityLessThanThreePresentForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: not a female or a male of ability 3 or more
        //test2: uses 1 Force, once per turn
        //test3: forfeit back to normal next turn
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var panno = scn.GetLSCard("panno");
        var panno2 = scn.GetLSCard("panno2");
        var rystall = scn.GetDSCard("rystall");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, rystall, panno, panno2, leia, luke);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(rystall, "Charm");
        assertTrue(scn.DSHasCardChoicesAvailable(panno, panno2));
        assertTrue(scn.DSHasCardChoicesNotAvailable(leia, luke)); //test1
        scn.DSChooseCard(panno);
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(panno));
        assertEquals(3, scn.GetForfeit(panno2));
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardActionAvailable(rystall, "Charm"));
        scn.SkipToLSTurn();
        assertEquals(4, scn.GetForfeit(panno)); //test3
    }

    @Test
    public void RystallCannotCharmWithoutForceOrDuringOpponentsTurn() {
        var scn = GetScenario();
        var panno = scn.GetLSCard("panno");
        var rystall = scn.GetDSCard("rystall");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, rystall, panno);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardActionAvailable(rystall, "Charm"));
    }
}
