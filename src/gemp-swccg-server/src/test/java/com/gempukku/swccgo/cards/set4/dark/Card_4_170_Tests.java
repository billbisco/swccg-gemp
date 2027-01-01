package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Mist Hunter */
public class Card_4_170_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "4_170");
                    put("zuckuss", "4_107");
                    put("dengar", "4_100");
                    put("arnet", "8_101");
                    put("yavin", "1_296");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MistHunterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Mist Hunter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getPilotCapacity());
        assertEquals(3, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DAGOBAH);
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MIST_HUNTER);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BYBLOS_G1A_TRANSPORT);
        }});
    }

    @Test
    public void MistHunterFirstPilotMustBeSmugglerOrBountyHunter() {
        //test1: Arnet may not be the only pilot
        //test2: with Zuckuss, a bounty hunter, aboard he may
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("card"));
        assertFalse(Filters.hasAvailablePilotCapacity(scn.GetDSCard("arnet")).accepts(scn.game(), scn.GetDSCard("card"))); //test1
        assertTrue(Filters.hasAvailablePilotCapacity(scn.GetDSCard("zuckuss")).accepts(scn.game(), scn.GetDSCard("card")));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("zuckuss"));
        assertTrue(Filters.hasAvailablePilotCapacity(scn.GetDSCard("arnet")).accepts(scn.game(), scn.GetDSCard("card"))); //test2
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("arnet"));
        assertFalse(Filters.hasAvailablePilotCapacity(scn.GetDSCard("dengar")).accepts(scn.game(), scn.GetDSCard("card")));
    }

    @Test
    public void MistHunterIsImmuneToAttritionLessThanThreeOnlyIfZuckussPiloting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("dengar"));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetDSCard("card")), scn.epsilon);
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("zuckuss"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetDSCard("card")), scn.epsilon);
    }
}
