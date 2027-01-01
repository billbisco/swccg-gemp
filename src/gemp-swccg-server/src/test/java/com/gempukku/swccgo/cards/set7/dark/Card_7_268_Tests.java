package com.gempukku.swccgo.cards.set7.dark;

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

public class Card_7_268_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("back", "7_268");
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("destroyer", "1_302");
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
    public void WatchYourBackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("back").getBlueprint();

        assertEquals("Watch Your Back!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
        scn.MoveCardsToLocation(system, scn.GetDSCard("tie"), scn.GetDSCard("tie2"), scn.GetDSCard("tie3"), scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("back"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareDSDestiny(1);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        return scn;
    }

    @Test
    public void WatchYourBackSubstitutesManeuverOfYourStarfighterForBattleDestiny() {
        var scn = GetBattleDestinyDraw();
        scn.DSPlayCard(scn.GetDSCard("back"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("destroyer")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("xwing")));
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSTotalDestiny());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("back"));
    }

    @Test
    public void WatchYourBackIsOptional() {
        var scn = GetBattleDestinyDraw();
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("back")));
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSTotalDestiny());
        assertInHand(scn.GetDSCard("back"));
    }
}
