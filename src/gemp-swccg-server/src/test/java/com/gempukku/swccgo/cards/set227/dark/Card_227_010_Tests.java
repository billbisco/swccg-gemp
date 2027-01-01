package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Geonosis: Petranaki Arena */
public class Card_227_010_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("dice", "1_84"); // Han's Dice
                }},
                new HashMap<>() {{
                    put("card", "227_10"); // Geonosis: Petranaki Arena
                    put("dooku", "200_76"); // Count Dooku
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GeonosisPetranakiArenaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Geonosis: Petranaki Arena", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_I);
            add(Icon.SEPARATIST);
            add(Icon.VIRTUAL_SET_27);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void GeonosisPetranakiArenaAddsOneToDarkSideForceDrainWithSeparatistLeaderHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        float drain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.DS);
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("dooku"));
        assertEquals(drain + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.DS), VirtualTableScenario.epsilon);
    }

    @Test
    public void GeonosisPetranakiArenaMakesLightSideUseOneForceToPlayInterruptDuringBattleHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("dice"));
        assertEquals(0, scn.game().getModifiersQuerying().getExtraForceRequiredToPlayInterrupt(scn.gameState(), scn.GetLSCard("dice")), VirtualTableScenario.epsilon);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("card"));
        assertEquals(1, scn.game().getModifiersQuerying().getExtraForceRequiredToPlayInterrupt(scn.gameState(), scn.GetLSCard("dice")), VirtualTableScenario.epsilon);
    }
}
