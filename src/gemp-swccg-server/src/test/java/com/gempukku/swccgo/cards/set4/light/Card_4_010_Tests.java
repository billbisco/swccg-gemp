package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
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

public class Card_4_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("toolkit", "4_10");
                    put("falcon", "1_143");
                    put("xwing", "1_146");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("chasm", "5_79");
                }},
                new HashMap<>() {{
                    put("lateral", "1_222");
                    put("problem", "1_253");
                    put("tie", "1_304");
                }},
                15,
                15,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HansToolkitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("toolkit").getBlueprint();

        assertEquals("Han's Toolkit", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void HansToolkitDeploysForOneForceOnYourStarshipAndFreeOnFalcon() {
        var scn = GetScenario();
        var toolkit = scn.GetLSCard("toolkit");
        var xwing = scn.GetLSCard("xwing");
        var falcon = scn.GetLSCard("falcon");
        var tie = scn.GetDSCard("tie");

        //test1: not on opponent's starship
        //test2: 1 Force on X-wing
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, xwing, falcon, tie);
        scn.MoveCardsToLSHand(toolkit);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(toolkit);
        assertFalse(scn.LSHasCardChoiceAvailable(tie)); //test1
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(xwing, toolkit)); //test2
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void HansToolkitDeploysFreeOnFalconWithoutForce() {
        var scn = GetScenario();
        var toolkit = scn.GetLSCard("toolkit");
        var xwing = scn.GetLSCard("xwing");
        var falcon = scn.GetLSCard("falcon");

        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, xwing, falcon);
        scn.MoveCardsToLSHand(toolkit);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        scn.LSDeployCard(toolkit);
        assertFalse(scn.LSHasCardChoiceAvailable(xwing));
        scn.LSChooseCard(falcon);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(falcon, toolkit));
    }

    @Test
    public void HansToolkitDeploysFreeOnHanWithoutForce() {
        var scn = GetScenario();
        var toolkit = scn.GetLSCard("toolkit");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var chasm = scn.GetLSCard("chasm");

        scn.StartGame();
        scn.MoveLocationToTable(chasm);
        scn.MoveCardsToLocation(chasm, han, luke);
        scn.MoveCardsToLSHand(toolkit);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        scn.LSDeployCard(toolkit);
        assertFalse(scn.LSHasCardChoiceAvailable(luke));
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(han, toolkit));
    }

    private void LateralDamageOn(VirtualTableScenario scn, PhysicalCardImpl target) {
        var lateral = scn.GetDSCard("lateral");
        scn.AttachCardsTo(scn.GetDSStartingLocation(), lateral);
        lateral.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, null, target, Filters.sameCardId(target));
    }

    @Test
    public void HansToolkitCancelsEffectTargetingStarshipForOneForce() {
        var scn = GetScenario();
        var toolkit = scn.GetLSCard("toolkit");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var xwing = scn.GetLSCard("xwing");
        var lateral = scn.GetDSCard("lateral");

        //test1: works while on a character aboard
        //test2: costs 1 Force
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), falcon, xwing);
        scn.BoardAsPilot(falcon, han);
        scn.AttachCardsTo(han, toolkit);
        LateralDamageOn(scn, falcon);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(toolkit);
        scn.LSChooseCard(lateral);
        scn.PassAllResponses();

        assertTrue(scn.GetDSLostPile().contains(lateral)); //test1
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void HansToolkitMayNotCancelEffectTargetingAnotherStarship() {
        var scn = GetScenario();
        var toolkit = scn.GetLSCard("toolkit");
        var falcon = scn.GetLSCard("falcon");
        var xwing = scn.GetLSCard("xwing");
        var lateral = scn.GetDSCard("lateral");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), falcon, xwing);
        scn.AttachCardsTo(falcon, toolkit);
        LateralDamageOn(scn, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);

        assertFalse(scn.LSCardActionAvailable(toolkit));
    }

    @Test
    public void HansToolkitMayNotCancelWithoutForce() {
        var scn = GetScenario();
        var toolkit = scn.GetLSCard("toolkit");
        var falcon = scn.GetLSCard("falcon");
        var lateral = scn.GetDSCard("lateral");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), falcon);
        scn.AttachCardsTo(falcon, toolkit);
        LateralDamageOn(scn, falcon);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);

        assertFalse(scn.LSCardActionAvailable(toolkit));
    }

    @Test
    public void HansToolkitCancelsInterruptTargetingStarship() {
        var scn = GetScenario();
        var toolkit = scn.GetLSCard("toolkit");
        var xwing = scn.GetLSCard("xwing");
        var problem = scn.GetDSCard("problem");
        var tie = scn.GetDSCard("tie");

        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, xwing, tie);
        scn.AttachCardsTo(xwing, toolkit);
        scn.MoveCardsToDSHand(problem);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassDamageSegmentActions();
        scn.DSPlayCard(problem);
        scn.DSChooseCard(xwing);
        scn.PassForceUseResponses();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(toolkit);
        scn.PassAllResponses();

        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(scn.GetDSLostPile().contains(problem));
        assertAtLocation(system, xwing);
    }
}
