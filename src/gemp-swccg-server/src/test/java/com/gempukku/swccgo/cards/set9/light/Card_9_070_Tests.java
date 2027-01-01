package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_9_070_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ship", "9_70");
                    put("telsij", "9_23");
                    put("karie", "9_18");
                    put("biggs", "1_3");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("tie", "1_303");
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
    public void GraySquadron2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ship").getBlueprint();

        assertEquals("Gray Squadron 2", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GRAY_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.Y_WING);
        }});
    }

    @Test
    public void GraySquadron2IsImmuneToAttritionWhileTelsijOrKarieNethPiloting() {
        for (String pilots : new String[]{"telsij", "karie", "biggs", "telsij karie"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ship"));
            for (String pilot : pilots.split(" "))
                scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard(pilot));
            assertEquals(pilots.equals("biggs") ? 0 : pilots.equals("telsij karie") ? 5 : 3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("ship")), scn.epsilon);
        }
    }

    /** Gray Squadron 2 battles a TIE Advanced and Light Side draws 4 for each destiny; returns its power added by them. */
    private float PowerAdded(String second) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ship"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("telsij"), scn.GetLSCard(second));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
        return scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false);
    }

    @Test
    public void GraySquadron2AddsOneDestinyToTotalPowerOnlyWhenBothPiloting() {
        assertEquals(1, PowerAdded("karie"), 0.001);
        assertEquals(0, PowerAdded("biggs"), 0.001);
    }
}
