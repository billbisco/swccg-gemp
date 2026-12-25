package com.gempukku.swccgo.cards.set109.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_109_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("slave", "109_8");
                    put("tk1", "1_194");
                    put("tk2", "1_194");
                    put("tk3", "1_194");
                    put("tatooine", "1_289");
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
    public void BobaFettInSlaveIStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("slave").getBlueprint();

        assertEquals("Boba Fett In Slave I", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENHANCED_CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.SLAVE_I);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.FIRESPRAY_CLASS_ATTACK_SHIP);
        }});
    }

    @Test
    public void BobaFettInSlaveIPermanentPilotAddsPowerManeuverAndAbility() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("slave"));
        assertEquals(7, scn.GetPower(scn.GetDSCard("slave")));
        assertEquals(6, scn.GetManeuver(scn.GetDSCard("slave")));
        assertEquals(3, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetDSCard("slave"), true), scn.epsilon);
        assertEquals(3, scn.GetPassengerCapacity(scn.GetDSCard("slave")));
        scn.BoardAsPassenger(scn.GetDSCard("slave"), scn.GetDSCard("tk1"), scn.GetDSCard("tk2"), scn.GetDSCard("tk3"));
        assertTrue(scn.IsAboardAsPassenger(scn.GetDSCard("slave"), scn.GetDSCard("tk1"), scn.GetDSCard("tk2"), scn.GetDSCard("tk3")));
    }

    private VirtualTableScenario Battle(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("slave"), scn.GetLSCard("xwing"), scn.GetLSCard("luke"), scn.GetLSCard("xwing2"));
        scn.BoardAsPilot(scn.GetLSCard("xwing2"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("tatooine"));
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.PrepareLSDestiny(destiny);
        scn.PrepareDSDestiny(0);
        scn.SkipToDamageSegment(true);
        return scn;
    }

    @Test
    public void BobaFettInSlaveIDrawsOneBattleDestinyAndIsImmuneToAttritionLessThanFive() {
        var scn = Battle(4);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.DSExpectDecision("Choose a card from battle to forfeit (if desired)");
        scn.DSPass();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("slave"));
    }

    @Test
    public void BobaFettInSlaveIIsNotImmuneToAttritionOfFive() {
        var scn = Battle(5);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertTrue(scn.AwaitingDSAttritionPayment());
    }
}
