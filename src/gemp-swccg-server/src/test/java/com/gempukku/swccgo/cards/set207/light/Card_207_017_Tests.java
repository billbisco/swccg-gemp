package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_207_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ghost", "207_17");
                    put("hera", "204_3");
                    put("phantom", "208_27");
                    put("lothal", "219_38");
                    put("yavin", "1_135");
                    put("xwing", "1_146");
                }},
                new HashMap<>(),
                20,
                20,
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
    public void GhostStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ghost").getBlueprint();

        assertEquals("Ghost", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_7);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PHOENIX_SQUADRON);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MODIFIED_VCX_FREIGHTER);
        }});
    }

    private int DeployCostTo(String system) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveCardsToLSHand(scn.GetLSCard("ghost"), scn.GetLSCard("hera"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("ghost"));
        scn.LSChooseCard(scn.GetLSCard("hera"));
        scn.LSChooseCard(scn.GetLSCard(system));
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void GhostDeploysMinusTwoToLothal() {
        assertEquals(DeployCostTo("yavin") - 2, DeployCostTo("lothal"));
    }

    @Test
    public void GhostDeploysPhantomHereFromReserveDeck() {
        var scn = GetScenario();
        var ghost = scn.GetLSCard("ghost");
        var hera = scn.GetLSCard("hera");
        var phantom = scn.GetLSCard("phantom");
        var yavin = scn.GetLSCard("yavin");
        var xwing = scn.GetLSCard("xwing");

        //test1: Phantom aboard; test2: only Phantom
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, ghost);
        scn.BoardAsPilot(ghost, hera);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(phantom, xwing);
        scn.LSUseCardAction(ghost, "Phantom");
        assertEquals(1, scn.LSGetSelectableCount()); //test2
        scn.LSChooseCard(phantom);
        scn.PassAllResponses();
        assertTrue(phantom.isInCargoHoldAsStarfighterOrTIE()); //test1
    }

    @Test
    public void GhostImmunityToAttritionWhileHeraPiloting() {
        var scn = GetScenario();
        var ghost = scn.GetLSCard("ghost");
        var hera = scn.GetLSCard("hera");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, ghost);
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(0, modifiers.getImmunityToAttritionLessThan(scn.gameState(), ghost), scn.epsilon);
        scn.BoardAsPilot(ghost, hera);
        assertEquals(5, modifiers.getImmunityToAttritionLessThan(scn.gameState(), ghost), scn.epsilon);
        assertEquals(3, scn.GetPassengerCapacity(ghost));
    }
}
