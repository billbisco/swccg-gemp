package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertFalse;

/** I Have You Now */
public class Card_1_248_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("biggs", "1_3"); // Biggs Darklighter
                }},
                new HashMap<>() {{
                    put("card", "1_248"); // I Have You Now
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "15_162"); // Governor Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IHaveYouNowStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("I Have You Now", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetBattle(String imperial, String... rebels) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(imperial));
        for (String rebel : rebels) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(rebel));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void IHaveYouNowAddsOneBattleDestinyWithDarkJediAndRebelOfAbilityAboveTwo() {
        var scn = GetBattle("vader", "leia");
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void IHaveYouNowAddsTwoBattleDestinyWhenRebelIsLuke() {
        var scn = GetBattle("vader", "luke");
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1 + 2, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void IHaveYouNowNeedsDarkJediAndRebelOfAbilityAboveTwo() {
        var scn = GetBattle("tarkin", "luke");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn = GetBattle("vader", "biggs");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
