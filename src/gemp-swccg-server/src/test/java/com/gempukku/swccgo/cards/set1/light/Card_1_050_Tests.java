package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("eyes", "1_50");
                }},
                new HashMap<>() {{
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
    public void EyesInTheDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("eyes").getBlueprint();

        assertEquals("Eyes In The Dark", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private boolean IsHidden(VirtualTableScenario scn, ModifierFlag flag, String player) {
        return scn.game().getModifiersQuerying().hasFlagActive(scn.gameState(), flag, player);
    }

    private void DeployNextTo(VirtualTableScenario scn, PhysicalCardImpl topOfLostPile) {
        var eyes = scn.GetLSCard("eyes");
        scn.StartGame();
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(eyes);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(eyes);
        scn.LSChooseCard(topOfLostPile);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, eyes);
    }

    @Test
    public void EyesInTheDarkTurnsDarkSideLostPileFaceDown() {
        var scn = GetScenario();

        DeployNextTo(scn, scn.GetDSFiller(1));
        assertTrue(IsHidden(scn, ModifierFlag.LOST_PILE_FACE_DOWN, scn.DS));
        assertTrue(IsHidden(scn, ModifierFlag.LIFE_FORCE_HIDDEN_WHEN_LOST, scn.DS));
        assertFalse(IsHidden(scn, ModifierFlag.LOST_PILE_FACE_DOWN, scn.LS));
        assertFalse(IsHidden(scn, ModifierFlag.LIFE_FORCE_HIDDEN_WHEN_LOST, scn.LS));
    }

    @Test
    public void EyesInTheDarkTurnsLightSideLostPileFaceDown() {
        var scn = GetScenario();

        DeployNextTo(scn, scn.GetLSFiller(1));
        assertTrue(IsHidden(scn, ModifierFlag.LOST_PILE_FACE_DOWN, scn.LS));
        assertTrue(IsHidden(scn, ModifierFlag.LIFE_FORCE_HIDDEN_WHEN_LOST, scn.LS));
        assertFalse(IsHidden(scn, ModifierFlag.LOST_PILE_FACE_DOWN, scn.DS));
        assertFalse(IsHidden(scn, ModifierFlag.LIFE_FORCE_HIDDEN_WHEN_LOST, scn.DS));
    }
}
