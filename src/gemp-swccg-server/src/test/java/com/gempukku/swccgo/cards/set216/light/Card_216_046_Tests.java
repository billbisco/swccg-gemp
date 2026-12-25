package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Wookiee Homestead */
public class Card_216_046_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "216_46"); // Wookiee Homestead
                    put("kachirho", "215_14"); // Kashyyyk: Kachirho
                    put("chewie", "1103_4"); // Chewbacca
                    put("wookiee", "1250_54"); // Wookiee
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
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
    public void WookieeHomesteadStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Wookiee Homestead", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_16);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void WookieeHomesteadDeploysOnKachirhoAndReducesDeployCostOfOwnersWookiees() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("chewie"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("kachirho"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("kachirho"), scn.GetLSCard("card")));
        assertEquals(scn.GetLSCard("chewie").getBlueprint().getDeployCost() - 1, scn.GetDeployCost(scn.GetLSCard("chewie")), scn.epsilon);
        assertEquals(3, scn.GetDeployCost(scn.GetLSCard("luke")));
    }

    /** Number of battle destiny draws of Light Side, with total ability less than 4, in a battle of Chewbacca and the given character. */
    private int GetBattleDestinyDraws(VirtualTableScenario scn, PhysicalCardImpl other) {
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.AttachCardsTo(scn.GetLSCard("kachirho"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"), other, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void WookieeHomesteadDrawsOneBattleDestinyWithTwoWookieesInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1, GetBattleDestinyDraws(scn, scn.GetLSCard("wookiee")));
    }

    @Test
    public void WookieeHomesteadDoesNotDrawBattleDestinyWithOnlyOneWookieeInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(0, GetBattleDestinyDraws(scn, scn.GetLSCard("trooper")));
    }

    @Test
    public void WookieeHomesteadCancelsDarkSideIconsHereWhileOwnersWookieeIsAlone() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.AttachCardsTo(scn.GetLSCard("kachirho"), scn.GetLSCard("card"));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("kachirho"), Icon.DARK_FORCE));
        scn.MoveCardsToLocation(scn.GetLSCard("kachirho"), scn.GetLSCard("chewie"));
        assertEquals(0, scn.GetIconCount(scn.GetLSCard("kachirho"), Icon.DARK_FORCE));
        scn.MoveCardsToLocation(scn.GetLSCard("kachirho"), scn.GetLSCard("luke"));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("kachirho"), Icon.DARK_FORCE));
    }
}
