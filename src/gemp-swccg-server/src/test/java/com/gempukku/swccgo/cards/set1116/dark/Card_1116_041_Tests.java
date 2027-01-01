package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1116_041_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "14_27");
                    put("revolution", "1_62");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("office", "1116_41");
                    put("sidious", "1116_46");
                    put("otherSidious", "12_111");
                    put("vader", "1_168");
                    put("st1", "1_194");
                }},
                30, 30,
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
    public void CoruscantChancellorsOfficeStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("office").getBlueprint();
        assertEquals("Coruscant: Chancellor's Office", bp.getTitle());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(0, bp.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("office"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("office"), Icon.LIGHT_FORCE));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    /** True if the shown card may be chosen (a Reserve Deck search shows every card, legal or not). */
    private boolean canSelect(VirtualTableScenario scn, PhysicalCardImpl card) {
        int index = scn.DSGetBPChoices().indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(scn.DSGetADParamAsList("selectable").get(index));
    }

    private static final String DEPLOY_SIDIOUS = "Deploy Sidious from Reserve Deck";

    private VirtualTableScenario withOffice() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("office"));
        return scn;
    }

    @Test
    public void ChancellorsOfficeDeploysVirtualSet16SidiousHereOncePerGame() {
        var scn = withOffice();
        var office = scn.GetDSCard("office");
        var sidious = scn.GetDSCard("sidious");
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(office, DEPLOY_SIDIOUS);
        assertTrue(canSelect(scn, sidious));
        assertFalse(canSelect(scn, scn.GetDSCard("otherSidious")));
        assertFalse(canSelect(scn, scn.GetDSCard("vader")));
        scn.DSChooseCard(sidious);
        scn.PassAllResponses();
        assertAtLocation(office, sidious);
        scn.MoveCardsToTopOfDSReserveDeck(sidious);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(office, DEPLOY_SIDIOUS));
    }

    private int lightDrain(String character) {
        var scn = withOffice();
        scn.MoveCardsToLocation(scn.GetDSCard("office"), scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("office"));
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void ChancellorsOfficeReducesLightSideForceDrainUnlessJediPresent() {
        assertEquals(1, lightDrain("trooper"));
        assertEquals(2, lightDrain("quigon"));
    }

    @Test
    public void ChancellorsOfficeIsImmuneToRevolution() {
        var scn = withOffice();
        scn.MoveCardsToLSHand(scn.GetLSCard("revolution"));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("revolution"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("office")));
    }

    private boolean lightMayCancelDrain(String darkCharacter) {
        var scn = withOffice();
        scn.MoveCardsToLocation(scn.GetDSCard("office"), scn.GetDSCard(darkCharacter));
        scn.SkipToPhase(Phase.CONTROL);
        return !scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.gameState(), scn.GetDSCard("office"), scn.GetLSCard("quigon"), scn.LS, scn.DS);
    }

    @Test
    public void ChancellorsOfficeForceDrainsMayNotBeCanceledWhileDarkJediPresent() {
        assertFalse(lightMayCancelDrain("vader"));
        assertTrue(lightMayCancelDrain("st1"));
    }
}
