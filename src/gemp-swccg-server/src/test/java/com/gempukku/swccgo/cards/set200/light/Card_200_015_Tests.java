package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Harc Seff */
public class Card_200_015_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_15"); // Harc Seff
                    put("speeder", "1_146"); // X-wing
                    put("kessel", "1_126"); // Kessel
                    put("hut", "4_89"); // Dagobah: Yoda's Hut
                    put("walls", "13_18"); // Energy Walls
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("warroom", "1_287"); // Death Star: War Room
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HarcSeffStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Harc Seff", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
        }});
        assertEquals(Species.ISHI_TIB, card.getSpecies());
    }

    @Test
    public void HarcSeffAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("speeder"));
        int power = scn.GetPower(scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("speeder")));
    }

    @Test
    public void HarcSeffAddsOneToForceGenerationForEachOfOpponentsNonBattlegroundLocations() {
        var scn = GetScenario();
        //test1: two such locations; test2: opponent's battleground and your non-battleground do not count
        scn.StartGame();
        var query = scn.game().getModifiersQuerying();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        float generation = query.getTotalForceGeneration(scn.gameState(), scn.LS);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(generation + 2, query.getTotalForceGeneration(scn.gameState(), scn.LS), scn.epsilon); //test1 //test2
    }

    @Test
    public void HarcSeffTakesImmediateEffectIntoHandFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("rebel"), scn.GetLSCard("walls"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take Immediate Effect");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("walls"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("walls"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
