package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_4_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quickdraw", "4_32");
                    put("blaster", "1_152");
                    put("rifle", "1_153");
                    put("saber", "1_155");
                    put("luke", "1_19");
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
    public void QuickDrawStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("quickdraw").getBlueprint();

        assertEquals("Quick Draw", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void QuickDrawDeploysBlasterFromLostPileForTwoForceOnceDuringYourDrawPhase() {
        var scn = GetScenario();
        var quickdraw = scn.GetLSCard("quickdraw");
        var blaster = scn.GetLSCard("blaster");
        var rifle = scn.GetLSCard("rifle");
        var saber = scn.GetLSCard("saber");
        var luke = scn.GetLSCard("luke");
        //test1: only a blaster
        //test2: 2 Force, the blaster itself is free
        //test3: once per draw phase
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(quickdraw);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToTopOfLSLostPile(blaster, rifle, saber);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(quickdraw));
        scn.SkipToPhase(Phase.DRAW);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(quickdraw, "Deploy blaster from Lost Pile");
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, blaster));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, saber)); //test1
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, blaster));
        assertEquals(2, force - scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSDrawPhaseActions());
        assertFalse(scn.LSCardActionAvailable(quickdraw)); //test3
    }

    @Test
    public void QuickDrawNeedsTwoForce() {
        var scn = GetScenario();
        var quickdraw = scn.GetLSCard("quickdraw");
        var blaster = scn.GetLSCard("blaster");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(quickdraw);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToTopOfLSLostPile(blaster);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.AwaitingLSDrawPhaseActions());
        assertFalse(scn.LSCardActionAvailable(quickdraw));
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
