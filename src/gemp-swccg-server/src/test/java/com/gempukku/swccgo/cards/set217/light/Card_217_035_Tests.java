package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Everything We Need */
public class Card_217_035_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "217_35"); // Everything We Need
                    put("parents", "217_41"); // My Parents Were Strong
                    put("course", "217_27"); // Ajan Kloss: Training Course
                    put("wreckage", "217_39"); // Kef Bir: Oceanic Wreckage
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EverythingWeNeedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Everything We Need", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetTable(boolean parents) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("course"));
        if (parents) scn.AttachCardsTo(scn.GetLSCard("course"), scn.GetLSCard("parents"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void EverythingWeNeedTakesKefBirSiteIntoHand() {
        var scn = GetTable(true);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("wreckage"), scn.GetLSCard("leia"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("wreckage"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("wreckage"));
    }

    private int GetPowerAdded(String... outOfPlay) {
        var scn = GetTable(true);
        for (String card : outOfPlay) scn.MoveOutOfPlay(scn.GetLSCard(card));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int power = scn.GetLSTotalPower();
        scn.LSPlayCard(scn.GetLSCard("card"), "to power");
        scn.PassAllResponses();
        return scn.GetLSTotalPower() - power;
    }

    @Test
    public void EverythingWeNeedAddsOneToTotalPowerForEachOfYourCardsOutOfPlay() {
        assertEquals(GetPowerAdded() + 2, GetPowerAdded("leia", "han"));
    }

    @Test
    public void EverythingWeNeedNeedsMyParentsWereStrong() {
        var scn = GetTable(false);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
