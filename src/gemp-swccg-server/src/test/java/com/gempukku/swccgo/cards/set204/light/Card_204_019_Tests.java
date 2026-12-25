package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("good", "204_19");
                    put("finn", "204_6");
                    put("rey", "204_9");
                    put("poe", "204_8");
                    put("luke", "1_19");
                    put("falcon", "206_8");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void ImGettingPrettyGoodAtThisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("good").getBlueprint();

        assertEquals("I'm Getting Pretty Good At This", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario FinnBattlesWith(String partner) {
        var scn = GetScenario();
        var good = scn.GetLSCard("good");
        var finn = scn.GetLSCard("finn");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, finn, scn.GetLSCard(partner), vader);
        scn.MoveCardsToLSHand(good);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void ImGettingPrettyGoodAtThisAddsTwoBattleDestinyWithFinnAndReyOrPoe() {
        for (var partner : List.of("rey", "poe")) {
            var scn = FinnBattlesWith(partner);
            int draws = scn.GetLSBattleDestinyCount();
            scn.LSPlayCard(scn.GetLSCard("good"), "Add two battle destiny");
            scn.PassAllResponses();
            assertEquals(draws + 2, scn.GetLSBattleDestinyCount());
        }
    }

    @Test
    public void ImGettingPrettyGoodAtThisMayNotAddBattleDestinyWithFinnAndAnotherCharacter() {
        var scn = FinnBattlesWith("luke");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("good"), "Add two battle destiny"));
    }

    @Test
    public void ImGettingPrettyGoodAtThisDeploysFinnAboardStarshipFromReserveDeck() {
        var scn = GetScenario();
        var good = scn.GetLSCard("good");
        var finn = scn.GetLSCard("finn");
        var falcon = scn.GetLSCard("falcon");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), falcon);
        scn.MoveCardsToLSHand(good);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.MoveCardsToTopOfLSReserveDeck(finn);
        scn.LSPlayCard(good, "Deploy Finn");
        scn.PassAllResponses();
        scn.LSChooseCard(finn);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(falcon, finn));
    }
}
