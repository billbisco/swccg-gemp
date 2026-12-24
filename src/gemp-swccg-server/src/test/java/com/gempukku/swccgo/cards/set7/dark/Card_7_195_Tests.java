package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_195_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sanctuary", "4_17");
                }},
                new HashMap<>() {{
                    put("card", "7_195");
                    put("punishing", "4_171");
                    put("tie", "1_304");
                    put("stinger", "10_49");
                    put("anoat", "4_154");
                    put("field", "4_155");
                    put("field2", "4_155");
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
    public void OuterRimScoutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasPowerAttribute());
        assertEquals(2, card.getPower(), scn.epsilon);
        assertTrue(card.hasAbilityAttribute());
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.SCOUT);
        }});
    }

    /** Deploys the card, passes the opponent's action, and returns how much Force that used. */
    private int DSForceSpentToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        if (scn.DSHasCardChoiceAvailable(target)) {
            scn.DSChooseCard(target);
        }
        scn.PassAllResponses();
        scn.LSPass();
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void OuterRimScoutDeploysForOneLessToYourIndependentStarship() {
        var scn = GetScenario();
        //test1: 2 - 1 aboard Punishing One
        //test2: 2 aboard a TIE fighter
        var scout = scn.GetDSCard("card");
        var punishing = scn.GetDSCard("punishing");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), punishing, tie);
        scn.MoveCardsToDSHand(scout);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(scout);
        scn.DSChooseCard(punishing);
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(punishing, scout));
        assertEquals(1, before - scn.GetDSForcePileCount()); //test1
        scn.MoveCardsToDSHand(scout);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(2, DSForceSpentToDeploy(scn, scout, tie)); //test2
    }

    @Test
    public void OuterRimScoutAddsThreeToPowerOfIndependentStarshipAndTwoToOthers() {
        var scn = GetScenario();
        //test1: Punishing One 2 + 3
        //test2: TIE fighter 1 + 2
        var scout = scn.GetDSCard("card");
        var punishing = scn.GetDSCard("punishing");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), punishing, tie);
        scn.BoardAsPilot(punishing, scout);
        assertEquals(2 + 3, scn.GetPower(punishing)); //test1
        scn.BoardAsPilot(tie, scout);
        assertEquals(1 + 2, scn.GetPower(tie)); //test2
    }
}
