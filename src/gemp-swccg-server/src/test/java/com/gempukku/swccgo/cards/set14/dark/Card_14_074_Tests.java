package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_14_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("pilot", "14_74");
                    put("battleship", "12_184");
                    put("tie", "9_164");
                    put("naboo", "12_169");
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
    public void BattleDroidPilotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("pilot").getBlueprint();

        assertEquals("Battle Droid Pilot", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BATTLE);
        }});
    }

    @Test
    public void BattleDroidPilotAddsTwoToPowerOrThreeWhilePilotingBattleship() {
        for (String ship : new String[]{"battleship", "tie"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("naboo"));
            scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard(ship));
            int power = scn.GetDSCard(ship).getBlueprint().getPower().intValue();
            scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("pilot"));
            assertEquals(power + (ship.equals("battleship") ? 3 : 2), scn.GetPower(scn.GetDSCard(ship)));
        }
    }

    @Test
    public void BattleDroidPilotDrawsOneBattleDestinyWhilePilotingBattleship() {
        for (String ship : new String[]{"battleship", "tie"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("naboo"));
            scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard(ship), scn.GetLSCard("xwing"));
            scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("pilot"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("naboo"));
            assertEquals(ship.equals("battleship") ? 1 : 0, scn.GetDSBattleDestinyCount());
        }
    }
}
