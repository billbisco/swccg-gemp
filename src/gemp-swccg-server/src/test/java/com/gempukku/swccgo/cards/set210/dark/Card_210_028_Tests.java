package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Black 3 (V) */
public class Card_210_028_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "210_28"); // Black 3
                    put("ds613", "1_174"); // DS-61-3
                    put("evax", "2_98"); // Officer Evax
                    put("black2", "1_299"); // Black 2
                    put("tie", "1_304"); // TIE Fighter
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Black3StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Black 3", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.BLACK_SQUADRON);
        }});
        assertEquals(1, card.getPilotCapacity());
    }

    @Test
    public void Black3AddsOneToForceDrainHereWhileWithBlackSquadronTIE() {
        for (String wingman : new String[]{"black2", "tie"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard(wingman));
            scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("evax"));
            if (wingman.equals("black2")) scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(scn.GetDSStartingLocation());
            scn.PassAllResponsesUntil("Choose Force to lose");
            assertEquals(wingman.equals("black2") ? 2 : 1, scn.GetForceDrainTotal());
        }
    }

    @Test
    public void Black3MakesPlayersDrawDestinyFromBottomOfReserveDeckWhileDS613Piloting() {
        for (String pilot : new String[]{"ds613", "evax"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
            scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard(pilot));
            boolean ds613 = pilot.equals("ds613");
            assertEquals(ds613 ? 4 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("black2"));
            scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("vader"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            scn.PrepareDSDestiny(5);
            var top = scn.GetTopOfDSReserveDeck();
            scn.SkipToEndOfPowerSegment(true);
            assertEquals(ds613, scn.GetTopOfDSReserveDeck() == top);
        }
    }
}
