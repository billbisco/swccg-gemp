package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.CardType;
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

/** Sim Aloo (V) */
public class Card_205_015_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "205_15"); // Sim Aloo
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "15_162"); // Governor Tarkin
                    put("evax", "2_98"); // Officer Evax
                    put("emperor", "15_160"); // Emperor
                    put("throne", "9_147"); // Death Star II: Throne Room
                    put("rebellion", "9_127"); // Insignificant Rebellion
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SimAlooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sim Aloo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.VIRTUAL_SET_5);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.IMPERIAL_COUNCIL_MEMBER);
        }});
    }

    private int GetDestinyOfBattleElsewhere(boolean atThroneRoom, boolean withVader, int stacked) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveCardsToLocation(atThroneRoom ? scn.GetDSCard("throne") : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        if (withVader) scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("rebellion"));
        for (int i = 1; i <= stacked; ++i) scn.StackCardsFaceDownOn(scn.GetDSCard("rebellion"), scn.GetDSFiller(i));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"), scn.GetDSCard("evax"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void SimAlooAddsNumberOfDarkJediHereToTotalBattleDestiny() {
        assertEquals(3 + 1, GetDestinyOfBattleElsewhere(true, true, 0));
        assertEquals(3, GetDestinyOfBattleElsewhere(true, false, 0));
    }

    @Test
    public void SimAlooAddsNumberOfCardsStackedOnInsignificantRebellionToTotalBattleDestiny() {
        assertEquals(3 + 2, GetDestinyOfBattleElsewhere(true, false, 2));
    }

    @Test
    public void SimAlooAddsNothingAwayFromThroneRoom() {
        assertEquals(3, GetDestinyOfBattleElsewhere(false, true, 2));
    }

    @Test
    public void SimAlooIsDestinyPlusTwoWhenDrawnWithEmperorOnTable() {
        for (boolean emperor : new boolean[]{false, true}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"), scn.GetDSCard("evax"), scn.GetLSCard("leia"));
            if (emperor) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("emperor"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("card"));
            scn.SkipToEndOfPowerSegment(true);
            assertEquals(emperor ? 1 + 2 : 1, scn.GetDSTotalDestiny());
        }
    }
}
