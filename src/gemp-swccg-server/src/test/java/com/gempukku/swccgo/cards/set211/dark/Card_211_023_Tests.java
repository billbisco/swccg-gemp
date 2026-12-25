package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Invisible Hand */
public class Card_211_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("grievous", "203_27"); // General Grievous
                    put("droid", "12_181"); // Droid Starfighter
                    put("tie", "1_304"); // TIE Fighter
                    put("card", "211_23"); // Invisible Hand
                }},
                20, 20,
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
    public void InvisibleHandStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Invisible Hand", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.SEPARATIST);
            add(Icon.STARSHIP);
            add(Icon.TRADE_FEDERATION);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.PROVIDENCE_CLASS_DREADNAUGHT);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.INVISIBLE_HAND);
        }});
    }
    private int BattleDestinies(boolean grievousOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        if (grievousOnTable) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("grievous"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        return scn.GetDSBattleDestinyCount();
    }
    @Test
    public void InvisibleHandAddsOneBattleDestinyIfGrievousOnTable() {
        assertEquals(1, BattleDestinies(true));
        assertEquals(0, BattleDestinies(false));
    }

    @Test
    public void InvisibleHandHasAbilityThreeImmunityToAttritionAndCarriesTradeFederationStarfighters() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(3, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
        assertEquals(5, scn.GetPassengerCapacity(scn.GetDSCard("card")));
        scn.MoveCardsToDSHand(scn.GetDSCard("droid"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("droid"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("card")));
        scn.DSDecided("");
        scn.DSDeployCard(scn.GetDSCard("tie"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("card")));
    }
}
