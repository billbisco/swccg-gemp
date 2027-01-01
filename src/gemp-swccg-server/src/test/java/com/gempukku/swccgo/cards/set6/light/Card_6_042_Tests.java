package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

/** Tamtel Skreej */
public class Card_6_042_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("undercover", "2_40"); // Undercover
                    put("kessel", "1_126"); // Kessel
                    put("luke", "1_19"); // Luke Skywalker
                    put("falcon", "1_143"); // Millennium Falcon
                    put("card", "6_42"); // Tamtel Skreej
                }},
                new HashMap<>() {{
                    put("nsp", "6_157"); // None Shall Pass
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TamtelSkreejStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tamtel Skreej", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.SPY);
        }});
    }

    @Test
    public void TamtelSkreejUndercoverDeploysOnHimFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        var tamtel = scn.GetLSCard("card");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tamtel);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(tamtel, "Undercover");
        scn.LSChooseCard(scn.GetLSCard("undercover"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tamtel, scn.GetLSCard("undercover")));
        assertTrue(tamtel.isUndercover());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(tamtel, "Undercover from Reserve"));
    }

    @Test
    public void TamtelSkreejAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        var falcon = scn.GetLSCard("falcon");
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), falcon);
        assertEquals(0, scn.GetPower(falcon));
        scn.BoardAsPilot(falcon, scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(3 + 2, scn.GetPower(falcon));
    }

    @Test
    public void TamtelSkreejRebelsAreImmuneToNoneShallPassAtASiteYouControl() {
        for (boolean control : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard("luke"));
            if (!control)
                scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
            assertEquals(control, scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("luke"), Title.None_Shall_Pass));
        }
    }
}
