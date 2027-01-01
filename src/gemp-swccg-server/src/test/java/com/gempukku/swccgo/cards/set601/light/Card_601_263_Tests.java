package com.gempukku.swccgo.cards.set601.light;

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

/** Ellorrs Madak (V) */
public class Card_601_263_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_263"); // Ellorrs Madak
                    put("ishi", "6_19"); // Ishi Tib
                    put("gran", "6_17"); // Gran
                    put("kitonak", "6_23"); // Kitonak
                    put("baragwin", "6_6"); // Baragwin
                    put("ortolan", "6_30"); // Ortolan
                    put("luke", "1_19"); // Luke Skywalker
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
    public void EllorrsMadakVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ellorrs Madak", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EllorrsMadakVMakesTripleDotAliensDeployForOneLess() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("ishi"), scn.GetLSCard("luke"));
        int cost = scn.GetDeployCost(scn.GetLSCard("ishi"));
        int other = scn.GetDeployCost(scn.GetLSCard("luke"));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        assertEquals(cost - 1, scn.GetDeployCost(scn.GetLSCard("ishi")));
        assertEquals(other, scn.GetDeployCost(scn.GetLSCard("luke")));
    }

    @Test
    public void EllorrsMadakVAddsOneToForceDrainsWithFiveAlienSpeciesOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ishi"), scn.GetLSCard("gran"), scn.GetLSCard("kitonak"), scn.GetLSCard("baragwin"));
        float drain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.LS);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ortolan"));
        assertEquals(drain + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.LS), VirtualTableScenario.epsilon);
    }
}
