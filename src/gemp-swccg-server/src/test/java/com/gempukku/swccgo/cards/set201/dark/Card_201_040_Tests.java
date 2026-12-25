package com.gempukku.swccgo.cards.set201.dark;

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

public class Card_201_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                }},
                new HashMap<>() {{
                    put("slave", "201_40");
                    put("boba", "5_91");
                    put("tarkin", "1_179");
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
    public void SlaveISymbolOfFearStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("slave").getBlueprint();

        assertEquals("Slave I, Symbol Of Fear", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getPilotCapacity());
        assertEquals(2, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_1);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SlaveISymbolOfFearIsPowerPlusOneForEachOpponentsStarshipHere() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var slave = scn.GetDSCard("slave");
        var tarkin = scn.GetDSCard("tarkin");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, slave);
        scn.BoardAsPilot(slave, tarkin);
        int power = scn.GetPower(slave);
        scn.MoveCardsToLocation(lsSite, xwing2);
        assertEquals(power, scn.GetPower(slave));
        scn.MoveCardsToLocation(dsSite, xwing, xwing2);
        assertEquals(power + 2, scn.GetPower(slave));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), slave), scn.epsilon);
    }

    @Test
    public void SlaveISymbolOfFearIsImmuneToAttritionLessThanFiveWhileAFettPilots() {
        var scn = GetScenario();
        var slave = scn.GetDSCard("slave");
        var boba = scn.GetDSCard("boba");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, slave);
        scn.BoardAsPilot(slave, boba);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), slave), scn.epsilon);
    }
}
