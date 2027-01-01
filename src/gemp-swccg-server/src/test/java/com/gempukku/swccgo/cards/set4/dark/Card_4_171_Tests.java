package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_171_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("punishingOne", "4_171");
                    put("dengar", "4_100");
                    put("bossk", "4_92");
                    put("vader", "1_168");
                    put("cannon", "1_313");
                    put("system", "1_289");
                    put("tie", "1_304");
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
    public void PunishingOneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("punishingOne").getBlueprint();

        assertEquals("Punishing One", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PunishingOneMayBePilotedByABountyHunterButNotByVader() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var punishingOne = scn.GetDSCard("punishingOne");
        var bossk = scn.GetDSCard("bossk");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, punishingOne);
        scn.MoveCardsToDSHand(bossk, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(bossk);
        scn.DSChooseCard(punishingOne);
        scn.DSExpectDecision("capacity slot");
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(punishingOne, bossk));
    }

    @Test
    public void PunishingOneIsImmuneToAttritionLessThanThreeOnlyIfDengarPiloting() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var punishingOne = scn.GetDSCard("punishingOne");
        var bossk = scn.GetDSCard("bossk");
        var dengar = scn.GetDSCard("dengar");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, punishingOne);
        scn.BoardAsPilot(punishingOne, bossk);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), punishingOne), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bossk);
        scn.BoardAsPilot(punishingOne, dengar);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), punishingOne), scn.epsilon);
    }

    @Test
    public void PunishingOneLetsBoostedTIECannonDeployAboard() {
        //test1: also on nothing else here
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var punishingOne = scn.GetDSCard("punishingOne");
        var tie = scn.GetDSCard("tie");
        var bossk = scn.GetDSCard("bossk");
        var cannon = scn.GetDSCard("cannon");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, punishingOne, tie);
        scn.BoardAsPilot(punishingOne, bossk);
        scn.MoveCardsToDSHand(cannon);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(2);
        scn.DSDeployCard(cannon);
        assertTrue(scn.DSHasCardChoiceNotAvailable(tie)); //test1
        scn.DSChooseCard(punishingOne);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(punishingOne, cannon));
    }

    @Test
    public void PunishingOneDeploysForFreeSimultaneouslyWithDengar() {
        //test1: 4 Force for Dengar, none for Punishing One (3 - 3)
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var punishingOne = scn.GetDSCard("punishingOne");
        var dengar = scn.GetDSCard("dengar");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToDSHand(punishingOne, dengar);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DrainDSForcePileTo(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(punishingOne);
        scn.DSChooseCard(dengar);
        scn.DSChooseCard(system);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(punishingOne, dengar));
        assertAtLocation(system, punishingOne);
        assertEquals(0, scn.GetDSForcePileCount()); //test1
    }
}
