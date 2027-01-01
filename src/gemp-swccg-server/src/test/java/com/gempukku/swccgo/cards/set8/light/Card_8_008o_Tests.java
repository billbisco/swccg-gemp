package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_008o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("daughter", "8_8o");
                    put("tydirium", "8_79");
                    put("jungle", "4_86");
                    put("forest", "8_72");
                    put("throne", "1_138");
                }},
                new HashMap<>() {{
                    put("dantooine", "1_282");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void DaughterOfSkywalkerPrintedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("daughter").getBlueprint();

        assertEquals("Daughter Of Skywalker", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.LEADER);
            add(Keyword.FEMALE);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private int forceSpentDeploying(VirtualTableScenario scn, PhysicalCardImpl target) {
        var daughter = scn.GetLSCard("daughter");
        scn.MoveCardsToLSHand(daughter);
        scn.LSActivateForceCheat(9);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(daughter);
        scn.LSChooseCard(target);
        if (target == scn.GetLSCard("tydirium")) scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertInZone(target == scn.GetLSCard("tydirium") ? Zone.ATTACHED : Zone.AT_LOCATION, daughter);
        return force - scn.GetLSForcePileCount();
    }


    @Test
    public void DaughterOfSkywalkerPrintedDeploysForThreeLessOnEndor() {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        assertEquals(4, forceSpentDeploying(scn, forest));
    }

    @Test
    public void DaughterOfSkywalkerPrintedDeploysToDagobahForThreeLess() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        assertEquals(4, forceSpentDeploying(scn, jungle));
    }

    @Test
    public void DaughterOfSkywalkerPrintedDeploysOnTydiriumForThreeLess() {
        var scn = GetScenario();
        var tydirium = scn.GetLSCard("tydirium");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, tydirium);
        assertEquals(3, forceSpentDeploying(scn, tydirium)); //and 1 less for a scout aboard Tydirium
    }

    @Test
    public void DaughterOfSkywalkerPrintedDeploysForFullCostElsewhere() {
        var scn = GetScenario();

        scn.StartGame();
        assertEquals(7, forceSpentDeploying(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void DaughterOfSkywalkerPrintedAddsOneLightSideIconAtExteriorSitesOnly() {
        var scn = GetScenario();
        var daughter = scn.GetLSCard("daughter");
        var forest = scn.GetLSCard("forest");
        var throne = scn.GetLSCard("throne");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(forest, daughter);
        assertEquals(1, addedIcons(scn, Icon.LIGHT_FORCE, forest));
        assertEquals(0, addedIcons(scn, Icon.DARK_FORCE, forest));
        scn.MoveCardsToLocation(throne, daughter);
        assertEquals(0, addedIcons(scn, Icon.LIGHT_FORCE, throne));
        assertEquals(0, addedIcons(scn, Icon.LIGHT_FORCE, forest));
    }

    @Test
    public void DaughterOfSkywalkerPrintedIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var daughter = scn.GetLSCard("daughter");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), daughter);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), daughter), scn.epsilon);
    }

    private int addedIcons(VirtualTableScenario scn, Icon icon, PhysicalCardImpl location) {
        return scn.game().getModifiersQuerying().getIconCount(scn.gameState(), location, icon) - location.getBlueprint().getIconCount(icon);
    }


    @Test
    public void DaughterOfSkywalkerPrintedMayBeTargetedByMindWhatYouHaveLearnedInsteadOfLuke() {
        var scn = GetScenario();
        scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("daughter", "8_8o");
                    put("dagobah", "4_84");
                }},
                new HashMap<>(),
                40, 40,
                new StartingSetup.StartingLocation("7_138"),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
        var daughter = scn.GetLSCard("daughter");
        var dagobah = scn.GetLSCard("dagobah");
        var mwyhl = scn.GetLSCard("starting-location");
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, dagobah);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), daughter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(daughter, "Make Mind What You Have Learned target Leia");
        scn.PassAllResponses();
        assertTrue(Filters.hasGameTextModification(ModifyGameTextType.MIND_WHAT_YOU_HAVE_LEARNED_SAVE_YOU_IT_CAN__TARGETS_LEIA_INSTEAD_OF_LUKE).accepts(scn.game(), mwyhl));

        //for remainder of game, even after she leaves table
        scn.MoveCardsToTopOfOwnLostPile(daughter);
        scn.SkipToLSTurn();
        assertTrue(Filters.hasGameTextModification(ModifyGameTextType.MIND_WHAT_YOU_HAVE_LEARNED_SAVE_YOU_IT_CAN__TARGETS_LEIA_INSTEAD_OF_LUKE).accepts(scn.game(), mwyhl));
    }
}
