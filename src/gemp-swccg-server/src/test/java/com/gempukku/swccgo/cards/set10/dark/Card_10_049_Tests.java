package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_10_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("card", "10_49");
                    put("guri", "10_41");
                    put("scout", "7_195");
                    put("tie", "1_304");
                    put("punishing", "4_171");
                }},
                15, 15,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void StingerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasPowerAttribute());
        assertEquals(3, card.getPower(), scn.epsilon);
        assertTrue(card.hasManeuverAttribute());
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertTrue(card.hasHyperspeedAttribute());
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertFalse(card.hasArmorAttribute());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.REFLECTIONS_II);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.SURRONIAN_CONQUEROR);
        }});
    }

    @Test
    public void StingerLetsOnlyGuriDeployAboardForFreeAsPilot() {
        var scn = GetScenario();
        //test1: Guri is free
        //test2: another pilot may not board
        var stinger = scn.GetDSCard("card");
        var guri = scn.GetDSCard("guri");
        var scout = scn.GetDSCard("scout");
        var punishing = scn.GetDSCard("punishing");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stinger);
        scn.MoveCardsToDSHand(guri, scout);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), punishing);
        scn.DSDeployCard(scout);
        assertTrue(scn.DSHasCardChoiceAvailable(punishing));
        assertFalse(scn.DSHasCardChoiceAvailable(stinger)); //test2
        scn.DSPass();
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(guri);
        scn.DSChooseCard(stinger);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(stinger, guri));
        assertEquals(before, scn.GetDSForcePileCount()); //test1
    }

    @Test
    public void StingerAddsBattleDestinyAndImmunityOnlyWhenGuriPiloting() {
        var scn = GetScenario();
        //test1: one more battle destiny and immunity to attrition < 5 with Guri
        //test2: neither with the permanent pilot alone, which has ability 1
        var stinger = scn.GetDSCard("card");
        var guri = scn.GetDSCard("guri");
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, stinger, scn.GetLSCard("xwing"));
        assertEquals(1, scn.GetDSAbilityAtLocation(system)); //test2
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), stinger), scn.epsilon);
        scn.BoardAsPilot(stinger, guri);
        assertEquals(0, scn.GetDSAbilityAtLocation(system)); // Guri is a droid without ability
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), stinger), scn.epsilon); //test1
        scn.MoveCardsToLocation(system, scn.GetDSCard("tie"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToPowerSegment();
        assertEquals(1, scn.GetDSBattleDestinyCount()); //test1
    }

    @Test
    public void StingerDrawsNoBattleDestinyWithoutGuri() {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("card"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToPowerSegment();
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }
}
