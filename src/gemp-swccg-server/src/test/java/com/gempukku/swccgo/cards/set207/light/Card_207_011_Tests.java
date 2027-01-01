package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_207_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hope", "207_11");
                    put("bay", "1_129");
                    put("dantooine", "1_122");
                    put("yavin", "1_135");
                    put("profundity", "207_18");
                    put("kessel", "1_126");
                    put("areas", "9_40");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("imperial", "1_194");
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
    public void RebellionsAreBuiltOnHopeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hope").getBlueprint();

        assertEquals("Rebellions Are Built On Hope", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_7);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RebellionsAreBuiltOnHopeAddsOneToForceGenerationAtDockingBaysYouOccupy() {
        var scn = GetScenario();
        var hope = scn.GetLSCard("hope");
        var bay = scn.GetLSCard("bay");
        var trooper = scn.GetLSCard("trooper");
        var imperial = scn.GetDSCard("imperial");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLSSideOfTable(hope);
        float force = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), bay, scn.LS);
        scn.MoveCardsToLocation(bay, trooper, imperial);
        assertEquals(force + 1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), bay, scn.LS), scn.epsilon);
    }

    @Test
    public void RebellionsAreBuiltOnHopeTakesASystemOrProfundityIntoHandOncePerGame() {
        var scn = GetScenario();
        var hope = scn.GetLSCard("hope");
        var dantooine = scn.GetLSCard("dantooine");
        var yavin = scn.GetLSCard("yavin");
        var profundity = scn.GetLSCard("profundity");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(hope);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(yavin, dantooine, profundity, kessel);
        scn.LSUseCardAction(hope, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(profundity);
        scn.PassAllResponses();
        assertInHand(profundity);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(hope));
    }

    @Test
    public void RebellionsAreBuiltOnHopeCancelsStagingAreas() {
        var scn = GetScenario();
        var hope = scn.GetLSCard("hope");
        var areas = scn.GetLSCard("areas");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(hope);
        scn.MoveCardsToLSHand(areas);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(areas);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, areas);
    }
}
