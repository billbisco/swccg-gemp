package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_7_085_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spin", "7_85");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("xwing3", "1_146");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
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
    public void DarklighterSpinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("spin").getBlueprint();

        assertEquals("Darklighter Spin", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetBattleDestinyDraw() {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"), scn.GetLSCard("xwing3"), scn.GetLSCard("corvette"), scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("spin"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareLSDestiny(1);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        return scn;
    }

    @Test
    public void DarklighterSpinSubstitutesManeuverOfYourStarfighterForBattleDestiny() {
        var scn = GetBattleDestinyDraw();
        scn.LSPlayCard(scn.GetLSCard("spin"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("corvette")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("tie")));
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertEquals(4, scn.GetLSTotalDestiny());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("spin"));
    }

    @Test
    public void DarklighterSpinIsOptional() {
        var scn = GetBattleDestinyDraw();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("spin")));
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSTotalDestiny());
        assertInHand(scn.GetLSCard("spin"));
    }
}
