package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_203_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("strong", "203_18");
                    put("luke", "1_19");
                    put("padawan", "11_6");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("thrawn", "10_40");
                    put("stormtrooper", "1_194");
                    put("have", "1_248");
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
    public void TheForceIsStrongWithThisOneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("strong").getBlueprint();

        assertEquals("The Force Is Strong With This One", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_3);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario Battle(String light, String dark) {
        var scn = GetScenario();
        var strong = scn.GetLSCard("strong");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(light), scn.GetDSCard(dark));
        scn.MoveCardsToLSHand(strong);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void TheForceIsStrongWithThisOneAddsBattleDestinyForSkywalkerOrPadawanWithDarkJediAndForLukeWithAbilityMoreThanThree() {
        for (var pair : List.of(List.of("luke", "vader"), List.of("padawan", "vader"), List.of("luke", "thrawn"))) {
            var scn = Battle(pair.get(0), pair.get(1));
            int draws = scn.GetLSBattleDestinyCount();
            scn.LSPlayCard(scn.GetLSCard("strong"), "Add one battle destiny");
            scn.PassAllResponses();
            assertEquals(draws + 1, scn.GetLSBattleDestinyCount());
        }
    }

    @Test
    public void TheForceIsStrongWithThisOneMayNotAddBattleDestinyOtherwise() {
        for (var pair : List.of(List.of("padawan", "thrawn"), List.of("luke", "stormtrooper"), List.of("trooper", "vader"))) {
            var scn = Battle(pair.get(0), pair.get(1));
            assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("strong")));
        }
    }

    @Test
    public void TheForceIsStrongWithThisOneCancelsIHaveYouNowWithSkywalkerAndDarkJediInBattle() {
        var scn = GetScenario();
        var strong = scn.GetLSCard("strong");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var have = scn.GetDSCard("have");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, vader);
        scn.MoveCardsToLSHand(strong);
        scn.MoveCardsToDSHand(have);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        int draws = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(have);
        scn.LSPlayCard(strong);
        scn.PassAllResponses();
        assertEquals(draws, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, have, strong);
    }
}
