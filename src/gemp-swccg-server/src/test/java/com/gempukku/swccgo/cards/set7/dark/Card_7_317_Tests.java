package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_317_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rogue", "2_76");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bantha", "7_317");
                    put("bantha2", "1_307");
                    put("rider", "2_108");
                    put("tusken", "12_124");
                    put("jawa", "1_182");
                    put("warrior", "1_194");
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
    public void URoRRuRRRsBanthaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bantha").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CREATURE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BANTHA);
        }});
    }

    @Test
    public void URoRRuRRRsBanthaCarriesTwoRiders() {
        var scn = GetScenario();
        var bantha = scn.GetDSCard("bantha");
        var rider = scn.GetDSCard("rider");
        var tusken = scn.GetDSCard("tusken");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bantha);
        scn.BoardAsPassenger(bantha, rider);
        scn.MoveCardsToDSHand(tusken, warrior);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(tusken);
        assertTrue(scn.DSHasCardChoiceAvailable(bantha));
        scn.DSChooseCard(bantha);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bantha, tusken));
        scn.LSPass();
        scn.DSDeployCard(warrior);
        assertFalse(scn.DSHasCardChoiceAvailable(bantha));
    }

    @Test
    public void URoRRuRRRsBanthaHasAbilityOneHalf() {
        var scn = GetScenario();
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bantha);
        assertEquals(0.5f, scn.game().getModifiersQuerying().getAbility(scn.gameState(), bantha), scn.epsilon);
    }

    @Test
    public void URoRRuRRRsBanthaAddsOneToPowerOfYourTuskenRaidersAndOtherBanthasPresent() {
        var scn = GetScenario();
        //test1: the Tusken Raider and the other bantha
        //test2: not itself, another alien, the opponent's bantha or a Tusken Raider at another site
        var rogue = scn.GetLSCard("rogue");
        var bantha = scn.GetDSCard("bantha");
        var bantha2 = scn.GetDSCard("bantha2");
        var rider = scn.GetDSCard("rider");
        var tusken = scn.GetDSCard("tusken");
        var jawa = scn.GetDSCard("jawa");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tusken, bantha2, jawa, rogue);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rider);
        int opponents = scn.GetPower(rogue);
        int elsewhere = scn.GetPower(rider);
        int raider = scn.GetPower(tusken);
        int other = scn.GetPower(bantha2);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bantha);
        assertEquals(raider + 1, scn.GetPower(tusken)); //test1
        assertEquals(other + 1, scn.GetPower(bantha2));
        assertEquals(2, scn.GetPower(bantha)); //test2
        assertEquals(1, scn.GetPower(jawa));
        assertEquals(opponents, scn.GetPower(rogue));
        assertEquals(elsewhere, scn.GetPower(rider));
    }

    private void CheckBattleDestinies(VirtualTableScenario scn, PhysicalCardImpl rides, int count) {
        var luke = scn.GetLSCard("luke");
        var bantha = scn.GetDSCard("bantha");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bantha, luke);
        scn.BoardAsPassenger(bantha, rides);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(count, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void URoRRuRRRsBanthaAddsOneBattleDestinyWhenRiddenByURoRRuRRR() {
        var scn = GetScenario();
        var rider = scn.GetDSCard("rider");

        scn.StartGame();
        CheckBattleDestinies(scn, rider, 1);
    }

    @Test
    public void URoRRuRRRsBanthaAddsNoBattleDestinyWhenRiddenByAnotherTuskenRaider() {
        var scn = GetScenario();
        var tusken = scn.GetDSCard("tusken");

        scn.StartGame();
        CheckBattleDestinies(scn, tusken, 0);
    }
}
