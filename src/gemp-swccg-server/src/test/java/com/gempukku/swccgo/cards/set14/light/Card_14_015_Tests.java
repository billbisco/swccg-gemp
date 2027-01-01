package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Lieutenant Arven Wendik */
public class Card_14_015_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lieutenantArvenWendik", "14_15");
                    put("bravo", "14_55"); // Bravo 3
                    put("corvette", "1_140"); // Corellian Corvette
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("naboo", "12_169"); // Naboo
                    put("battleship", "12_184"); // Trade Federation Battleship
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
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
    public void LieutenantArvenWendikStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lieutenantArvenWendik").getBlueprint();
        
        assertEquals("Lieutenant Arven Wendik", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BRAVO_SQUADRON);
        }});
    }

    @Test
    public void LieutenantArvenWendikAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var lieutenantArvenWendik = scn.GetLSCard("lieutenantArvenWendik");
        var corvette = scn.GetLSCard("corvette");
        var naboo = scn.GetDSCard("naboo");
        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, corvette);
        int power = scn.GetPower(corvette);
        scn.BoardAsPilot(corvette, lieutenantArvenWendik);
        assertEquals(power + 2, scn.GetPower(corvette));
    }

    /** Bravo 3 (2 + 2 power) and two X-wings (3 each) battle the starship; Light Side has a battle destiny of 2, then a destiny of 3 on Reserve Deck. Returns the attrition against Dark Side. */
    private int GetAttrition(String opponent, int opponentsPower) {
        var scn = GetScenario();
        var lieutenantArvenWendik = scn.GetLSCard("lieutenantArvenWendik");
        var bravo = scn.GetLSCard("bravo");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var naboo = scn.GetDSCard("naboo");
        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, bravo, xwing, xwing2, scn.GetDSCard(opponent));
        scn.BoardAsPilot(bravo, lieutenantArvenWendik);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(naboo);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(2);
        scn.SkipToDamageSegment(true);
        while (!(scn.AwaitingDSAttritionPayment() || scn.AwaitingDSBattleDamagePayment())) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(4 + 3 + 3 + 2 - opponentsPower, scn.GetUnpaidDSBattleDamage());
        return scn.GetUnpaidDSAttrition();
    }

    @Test
    public void LieutenantArvenWendikPilotingBravoThreeWithABattleshipAddsOneDestinyToAttritionOnly() {
        var scn = GetScenario();
        assertEquals(2 + 3, GetAttrition("battleship", 6));
        assertEquals(2, GetAttrition("destroyer", 8));
    }
}
