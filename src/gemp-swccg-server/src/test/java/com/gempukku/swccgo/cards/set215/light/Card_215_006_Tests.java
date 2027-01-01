package com.gempukku.swccgo.cards.set215.light;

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
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Death Star: Central Core */
public class Card_215_006_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "215_6"); // Death Star: Central Core
                    put("luke", "1_19"); // Luke Skywalker
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("blast", "2_45"); // Blast The Door, Kid!
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "15_162"); // Governor Tarkin
                    put("evax", "2_98"); // Officer Evax
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarCentralCoreStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Death Star: Central Core", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.VIRTUAL_SET_15);
        }});
        assertEquals(List.of(1, 2), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private boolean MayPlayBlastTheDoorKid(boolean opponentOccupies, boolean onDeathStar) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        if (opponentOccupies) scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("tarkin"));
        var site = onDeathStar ? scn.GetDSCard("corridor") : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("blast"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        return scn.LSCardPlayAvailable(scn.GetLSCard("blast"));
    }

    @Test
    public void DeathStarCentralCoreStopsBlastTheDoorKidInDeathStarBattlesWhileOpponentOccupies() {
        assertFalse(MayPlayBlastTheDoorKid(true, true));
        assertTrue(MayPlayBlastTheDoorKid(false, true));
        assertTrue(MayPlayBlastTheDoorKid(true, false));
    }

    private int GetDarkDraws(String light, String... dark) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard(light));
        for (String character : dark) scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard(character));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("card"));
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void DeathStarCentralCoreMakesDarkSideNeedAbilityOfSixForBattleDestinyWhileObiWanHere() {
        assertEquals(0, GetDarkDraws("obiwan", "tarkin", "evax"));
        assertEquals(1, GetDarkDraws("obiwan", "vader"));
        assertEquals(1, GetDarkDraws("luke", "tarkin", "evax"));
    }
}
