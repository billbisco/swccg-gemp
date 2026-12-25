package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_2_072_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red6", "2_72");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("problem", "1_253");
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
    public void Red6StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("red6").getBlueprint();

        assertEquals("Red 6", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    @Test
    public void Red6NeedsAPilotToUsePowerAndManeuver() {
        var scn = GetScenario();
        var red6 = scn.GetLSCard("red6");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, red6);
        assertEquals(0, scn.GetPower(red6));
        assertEquals(0, scn.GetManeuver(red6));
        scn.BoardAsPilot(red6, luke);
        assertEquals(6, scn.GetPower(red6));
        assertEquals(4, scn.GetManeuver(red6));
    }

    /** Dark Side draws destiny 3 for I've Got A Problem Here against a starfighter of maneuver 4. */
    private VirtualTableScenario GetProblem(String target) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        var starfighter = scn.GetLSCard(target);
        scn.StartGame();
        scn.MoveCardsToLocation(system, starfighter, scn.GetDSCard("tie"));
        if (target.equals("red6"))
            scn.BoardAsPilot(starfighter, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("problem"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        scn.SkipToDamageSegment();
        scn.PassAllResponses();
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(scn.GetDSCard("problem"));
        scn.DSChooseCard(starfighter);
        return scn;
    }

    @Test
    public void Red6LetsOpponentAddTwoToDestinyForIveGotAProblemHere() {
        var scn = GetProblem("red6");
        scn.PassResponses("Use 1 Force");
        scn.PassResponses("Playing");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        scn.DSUseCardAction(scn.GetLSCard("red6"), "Add 2 to destiny");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("red6"));
    }
}
