package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_190o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                    put("luke", "1_19");
                    put("saber", "1_155");
                }},
                new HashMap<>() {{
                    put("card", "1_190o");
                    put("ship", "1_299");
                    put("other", "1_302");
                    put("car", "5_178");
                    put("evazan", "1_172");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void PondaBabaPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ponda Baba", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void PondaBabaPrintedAddsPowerOnlyToStarshipHePilots() {
        for (String ship : new String[]{"ship", "other", "car"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            var card = scn.GetDSCard(ship);
            scn.MoveCardsToLocation(ship.equals("car") ? scn.GetDSStartingLocation() : scn.GetLSCard("tatooine"), card);
            scn.BoardAsPilot(card, scn.GetDSCard("card"));
            assertEquals(card.getBlueprint().getPower().intValue() + (ship.equals("car") ? 0 : 2), scn.GetPower(card));
        }
    }

    @Test
    public void PondaBabaPrintedIsPowerPlusThreeBattlingWithDrEvazanUnlessOpponentHasLightsaber() {
        for (String mode : new String[]{"evazan", "alone", "lightsaber"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
            if (!mode.equals("alone"))
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("evazan"));
            if (mode.equals("lightsaber"))
                scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
            assertEquals(2, scn.GetPower(scn.GetDSCard("card")));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(mode.equals("evazan") ? 5 : 2, scn.GetPower(scn.GetDSCard("card")));
        }
    }
}
