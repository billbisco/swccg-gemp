package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_208_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("mara", "208_58");
                    put("piett", "3_85");
                    put("ponda", "1_190");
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
    public void MaraJadeInVt49DecimatorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mara").getBlueprint();

        assertEquals("Mara Jade In VT-49 Decimator", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(1, card.getPilotCapacity());
        assertEquals(2, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_8);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario Battle(String pilot, boolean alone) {
        var scn = GetScenario();
        var mara = scn.GetDSCard("mara");
        var tie = scn.GetDSCard("tie");
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, mara, xwing);
        scn.BoardAsPilot(mara, scn.GetDSCard(pilot));
        if (!alone) scn.MoveCardsToLocation(system, tie);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        return scn;
    }

    @Test
    public void MaraJadeInVt49DecimatorAddsOneBattleDestinyWhileAloneAndPilotedByImperial() {
        assertEquals(2, Battle("piett", true).GetDSBattleDestinyCount());
        assertEquals(1, Battle("ponda", true).GetDSBattleDestinyCount());
        assertEquals(1, Battle("piett", false).GetDSBattleDestinyCount());
    }

    @Test
    public void MaraJadeInVt49DecimatorPermanentPilotProvidesAbilityFiveAndShipIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var mara = scn.GetDSCard("mara");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, mara);
        assertEquals(5, scn.GetDSAbilityAtLocation(system));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), mara), scn.epsilon);
    }
}
