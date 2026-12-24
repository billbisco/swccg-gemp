package com.gempukku.swccgo.cards.set1111.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1111_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("bay", "1_129");
                }},
                new HashMap<>() {{
                    put("control", "1111_20");
                    put("dsbay", "5_169");
                    put("coruscantbay", "7_276");
                    put("coruscant", "7_275");
                    put("fondor", "7_283");
                    put("corulag", "106_12");
                    put("other", "1_282");
                    put("points", "9_129");
                    put("vader", "1_168");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Whether the player may choose the card in the current decision; a searched pile also displays cards that may not be chosen. */
    private boolean selectable(VirtualTableScenario scn, String playerId, PhysicalCardImpl card) {
        String[] displayed = scn.GetADParam(playerId, "blueprintId");
        String[] selectable = scn.GetADParam(playerId, "selectable");
        if (displayed == null || selectable == null) {
            return scn.HasCardChoiceAvailable(playerId, card);
        }
        for (int i = 0; i < displayed.length; i++) {
            if (displayed[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void EstablishControlStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("control").getBlueprint();
        assertEquals("Establish Control", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void EstablishControlSitsOnTableImmuneToAlter() {
        var scn = GetScenario();
        var control = scn.GetDSCard("control");
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("corulag"), scn.GetDSCard("fondor"), scn.GetDSCard("other"));
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(control);
        assertInZone(Zone.SIDE_OF_TABLE, control);
        assertTrue(control.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    private static final String DEPLOY = "Deploy Corulag or Fondor from Reserve Deck";

    private VirtualTableScenario withEstablishControl() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("control"));
        return scn;
    }

    private float generation(VirtualTableScenario scn, PhysicalCardImpl site, String playerId) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), site, playerId);
    }

    @Test
    public void EstablishControlRaisesYourForceGenerationAtDockingBaysYouControl() {
        var scn = withEstablishControl();
        var bay = scn.GetLSCard("bay");
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(scn.GetDSCard("dsbay"));
        //test1: docking bays you do not control
        assertEquals(1, generation(scn, bay, scn.DS), scn.epsilon);
        float before = generation(scn, scn.GetDSCard("dsbay"), scn.DS);
        //test2: opponent's docking bay that you control
        scn.MoveCardsToLocation(bay, scn.GetDSCard("vader"));
        assertEquals(3, generation(scn, bay, scn.DS), scn.epsilon);
        assertEquals(1, generation(scn, bay, scn.LS), scn.epsilon);
        assertEquals(before, generation(scn, scn.GetDSCard("dsbay"), scn.DS), scn.epsilon);
        //test3: another site that you control
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(1, generation(scn, scn.GetDSStartingLocation(), scn.DS), scn.epsilon);
    }

    private boolean isBattleground(VirtualTableScenario scn, PhysicalCardImpl site) {
        return Filters.battleground.accepts(scn.game(), site);
    }

    @Test
    public void EstablishControlYourDockingBaysControlledByOpponentAreBattlegrounds() {
        var scn = withEstablishControl();
        var yours = scn.GetDSCard("coruscantbay");
        scn.MoveLocationToTable(yours);
        assertFalse(isBattleground(scn, yours));
        scn.MoveCardsToLocation(yours, scn.GetDSCard("vader"));
        assertFalse(isBattleground(scn, yours));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(yours, scn.GetLSCard("luke"));
        assertTrue(isBattleground(scn, yours));
    }

    @Test
    public void EstablishControlDeploysCorulagOrFondorOncePerGame() {
        var scn = withEstablishControl();
        var control = scn.GetDSCard("control");
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("corulag"), scn.GetDSCard("fondor"), scn.GetDSCard("other"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(control, DEPLOY);
        assertTrue(selectable(scn, scn.DS, scn.GetDSCard("corulag")));
        assertTrue(selectable(scn, scn.DS, scn.GetDSCard("fondor")));
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("other")));
        scn.DSChooseCard(scn.GetDSCard("fondor"));
        while (scn.GetDSCard("fondor").getZone() != Zone.LOCATIONS) {
            scn.DSChooseAnyCard();
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("fondor"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(control, DEPLOY));
    }

    @Test
    public void EstablishControlIsLostWithMobilizationPointsOnTable() {
        var scn = withEstablishControl();
        scn.MoveCardsToDSHand(scn.GetDSCard("points"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.DSPlayCard(scn.GetDSCard("points"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("points"));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("control")));
    }
}
