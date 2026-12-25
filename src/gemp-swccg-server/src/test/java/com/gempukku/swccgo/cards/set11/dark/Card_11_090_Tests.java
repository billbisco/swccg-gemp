package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_11_090_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "11_90");
                    put("watto", "11_65");
                    put("vader", "1_168");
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
    public void WattosChanceCubeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Watto's Chance Cube", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side plays Watto's Chance Cube in a battle with Vader and Watto; the destiny drawn is given. */
    private VirtualTableScenario Play(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("watto"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void WattosChanceCubeAddsTwoBattleDestinyWhenDestinyIsEven() {
        var scn = Play(4);
        assertEquals(1 + 2, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void WattosChanceCubeMakesTotalBattleDestinyZeroWhenDestinyIsOdd() {
        var scn = Play(3);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.LSPass();
        scn.PrepareDSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void WattosChanceCubeRequiresWattoInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("watto"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
