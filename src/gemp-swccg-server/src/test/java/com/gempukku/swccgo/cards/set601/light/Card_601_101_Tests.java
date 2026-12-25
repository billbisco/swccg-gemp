package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Rycar Ryjerd */
public class Card_601_101_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_101"); // Rycar Ryjerd
                    put("luke", "1_19"); // Luke Skywalker
                    put("scanner", "7_53"); // Portable Scanner
                    put("mind", "1_43"); // Affect Mind
                    put("blaster", "1_152"); // Blaster
                    put("affect", "3_34"); // Echo Base Operations
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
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
    public void RycarRyjerdStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Rycar Ryjerd", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void RycarRyjerdTakesDeviceOrEffectThatDeploysOnCharacterIntoHandTwicePerGame() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var scanner = scn.GetLSCard("scanner");
        var mind = scn.GetLSCard("mind");
        var blaster = scn.GetLSCard("blaster");
        var affect = scn.GetLSCard("affect");

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        scn.PassAllResponses();
        scn.MoveCardsToTopOfOwnReserveDeck(scanner, mind, blaster, affect);
        scn.DSPass();
        scn.LSUseCardAction(card, "into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scanner);
        scn.PassAllResponses();
        assertInHand(scanner);
        scn.DSPass();
        scn.LSUseCardAction(card, "into hand");
        scn.PassAllResponses();
        scn.LSChooseCard(mind);
        scn.PassAllResponses();
        assertInHand(mind);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void RycarRyjerdMayPlaceDeviceOnLostCharacterInUsedPile() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var scanner = scn.GetLSCard("scanner");

        ForfeitLuke(scn);
        scn.LSUseCardAction(card, "Used Pile");
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(scanner));
        assertTrue(scn.GetLSLostPile().contains(luke));
    }

    private void ForfeitLuke(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var lsSite = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(lsSite, luke, scn.GetDSCard("vader"));
        scn.AttachCardsTo(luke, scn.GetLSCard("scanner"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(luke);
    }
}
