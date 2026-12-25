package com.gempukku.swccgo.cards.set12.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tatooine: Watto's Junkyard */
public class Card_12_087_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_87"); // Wattos Junkyard
                    put("trooper", "1_28"); // Rebel Trooper
                    put("luke", "1_19"); // Luke Skywalker
                    put("revolution", "1_62"); // Revolution
                }},
                new HashMap<>() {{
                    put("watto", "11_65"); // Watto
                    put("stormtrooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WattosJunkyardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: Watto's Junkyard", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetForceActivated(boolean occupied, boolean contested) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        if (occupied)
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("trooper"));
        if (contested)
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("stormtrooper"));
        scn.SkipToLSTurn();
        return scn.LSActivateMaxForceAndPass();
    }

    @Test
    public void WattosJunkyardAddsTwoToYourForceGenerationWhileYouOccupy() {
        int force = GetForceActivated(false, false);
        assertEquals(force + 2, GetForceActivated(true, false));
        assertEquals(force + 2, GetForceActivated(true, true));
    }

    @Test
    public void WattosJunkyardIsImmuneToRevolution() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("revolution"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
        scn.LSDeployCard(scn.GetLSCard("revolution"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("card")));
    }

    private int GetDrainWith(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard(character));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("card"));
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void WattosJunkyardAddsOneToDarkSideForceDrainWhenWattoPresent() {
        assertEquals(1, GetDrainWith("stormtrooper"));
        assertEquals(2, GetDrainWith("watto"));
    }

    private int GetLightBattleDestinyAgainst(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard(character), scn.GetLSCard("luke"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetLSCard("card"));
        scn.PrepareLSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void WattosJunkyardSubtractsTwoFromLightSideBattleDestinyDrawsWhenWattoPresent() {
        assertEquals(5, GetLightBattleDestinyAgainst("stormtrooper"));
        assertEquals(5 - 2, GetLightBattleDestinyAgainst("watto"));
    }
}
