package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Zeb Orrelios */
public class Card_208_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "208_13"); // Zeb
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                    put("boshek", "1_4"); // BoShek
                    put("speeder", "3_66"); // Rogue 1
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("bike", "8_169"); // Speeder Bike
                    put("trample", "3_138"); // Trample
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ZebOrreliosStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Zeb Orrelios", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_8);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.LASAT, card.getSpecies());
    }

    @Test
    public void ZebOrreliosAddsOneToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("card"));
        assertEquals(3 + 1, scn.GetPower(scn.GetLSCard("speeder")));
    }

    private int GetAttritionAgainstDS(boolean bike, String...rebels) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"), scn.GetLSCard("boshek"));
        if (bike)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"));
        for (String rebel : rebels)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(rebel));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(0);
        scn.SkipToEndOfPowerSegment(true);
        return (int) scn.game().getGameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.DS);
    }

    @Test
    public void ZebOrreliosAddsTwoToAttritionAgainstOpponentWithOpponentsCombatVehicleOrTwoRebels() {
        assertEquals(3, GetAttritionAgainstDS(false, "trooper"));
        assertEquals(3 + 2, GetAttritionAgainstDS(false, "trooper", "trooper2"));
        assertEquals(3 + 2, GetAttritionAgainstDS(true, "trooper"));
    }

    @Test
    public void ZebOrreliosRebelsHereAreImmuneToTrample() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("trooper"), scn.GetLSCard("boshek"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("trooper"), Title.Trample));
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("boshek"), Title.Trample));
    }
}
