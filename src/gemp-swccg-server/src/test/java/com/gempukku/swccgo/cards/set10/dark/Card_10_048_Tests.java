package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("snoova", "10_48");
                    put("ax", "6_180");
                    put("stormtrooper", "1_194");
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
    public void SnoovaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("snoova").getBlueprint();

        assertEquals("Snoova", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.WOOKIEE, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.REFLECTIONS_II);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private void SnoovaExcludesLuke(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("snoova"), scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("snoova"), scn.GetDSCard("ax"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("ax"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 40 && !scn.GetDSAvailableActions().toString().contains("Capture"); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void SnoovaDeploysForThreeLessToSameSiteAsASmuggler() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var snoova = scn.GetDSCard("snoova");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        scn.MoveCardsToDSHand(snoova);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(snoova);
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), snoova);
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void SnoovaDeploysForFiveToASiteWithoutASmugglerOrBounty() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var snoova = scn.GetDSCard("snoova");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToDSHand(snoova);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(snoova);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), snoova);
        assertEquals(force - 5, scn.GetDSForcePileCount());
    }

    @Test
    public void SnoovaDeploysAVibroAxOnHimselfFromReserveDeckForFree() {
        //test1: free
        //test2: once during your deploy phase
        var scn = GetScenario();
        var snoova = scn.GetDSCard("snoova");
        var ax = scn.GetDSCard("ax");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), snoova);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(ax);
        scn.DSUseCardAction(snoova, "Deploy Vibro-Ax from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(ax);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(snoova, ax)); //test1
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(snoova, "Deploy Vibro-Ax")); //test2
    }

    @Test
    public void SnoovaMayCaptureATargetInsteadOfExcludingIt() {
        var scn = GetScenario();
        var snoova = scn.GetDSCard("snoova");
        var luke = scn.GetLSCard("luke");

        SnoovaExcludesLuke(scn);
        scn.DSUseCardAction(snoova, "Capture");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSExpectDecision("captur");
        scn.DSChoose("Seize");
        scn.PassAllResponses();
        assertTrue(luke.isCaptive());
    }

    @Test
    public void SnoovaMayExcludeATargetWithoutCapturingIt() {
        var scn = GetScenario();
        var snoova = scn.GetDSCard("snoova");
        var luke = scn.GetLSCard("luke");

        SnoovaExcludesLuke(scn);
        assertTrue(scn.DSCardActionAvailable(snoova, "Capture"));
        scn.PassAllResponses();
        assertFalse(luke.isCaptive());
        assertFalse(scn.IsParticipatingInBattle(luke));
    }
}
