package com.gempukku.swccgo.cards.set1210.dark;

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
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1210_073_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revolution", "1_062");
                    put("blaster", "1_152");
                    put("luke", "1_19");
                    put("blaster2", "1_152");
                }},
                new HashMap<>() {{
                    put("mos", "1210_73");
                    put("stormtrooper", "1_194");
                    put("craft", "7_307");
                    put("craft2", "7_307");
                    put("system", "1_289");
                    put("lost1", "1_194");
                    put("lost2", "1_194");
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

    @Test
    public void TatooineMosEisleyStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mos").getBlueprint();

        assertEquals("Tatooine: Mos Eisley", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        // PC-E1 (2014-03-27): the Interior icon is struck (the original is 2210_73)
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertTrue(card.isImmuneToCardTitle(Title.Revolution));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void TatooineMosEisleyRequiresTwoExtraForceToDeployWeaponsWhenStormtrooperHere() {
        var scn = GetScenario();
        var mos = scn.GetDSCard("mos");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var blaster = scn.GetLSCard("blaster");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, stormtrooper, luke);

        float extra = scn.game().getModifiersQuerying().getExtraForceRequiredToDeployToTarget(
                scn.gameState(), blaster, luke, null, blaster, false);
        assertEquals(2, extra, scn.epsilon);
    }

    /** Two Landing Craft and an ordinary starfighter at the Tatooine system, in your move phase. */
    private VirtualTableScenario beforeLanding() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveLocationToTable(scn.GetDSCard("mos"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("craft"), scn.GetDSCard("craft2"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"));
        scn.SkipToDSTurn();
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    private void land(VirtualTableScenario scn, String key) {
        scn.DSUseCardAction(scn.GetDSCard(key), "Land");
        scn.DSChooseCard(scn.GetDSCard("mos"));
    }

    private boolean retrievalOffered(VirtualTableScenario scn) {
        System.out.println("DBGL " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + scn.DSGetActionChoices());
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().toLowerCase().contains("response"); i++) {
            if (scn.LSDecisionAvailable("response")) {
                assertFalse(scn.LSActionAvailable("Retrieve 1 Force"));
            }
            if (scn.DSDecisionAvailable("response") && scn.DSActionAvailable("Retrieve 1 Force")) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
            System.out.println("DBGL2 " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText());
        }
        return false;
    }

    @Test
    public void TatooineMosEisleyPlayerMayRetrieveOneForceWhenTheirLandingCraftLandsHereOncePerTurn() {
        var scn = beforeLanding();
        land(scn, "craft");
        assertTrue(retrievalOffered(scn));
        scn.DSChooseAction("Retrieve 1 Force");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("mos"), scn.GetDSCard("craft"));
        assertEquals(1, scn.GetDSLostPileCount());
        scn.LSPass();
        land(scn, "craft2");
        assertFalse(retrievalOffered(scn));
        assertAtLocation(scn.GetDSCard("mos"), scn.GetDSCard("craft2"));
    }

    @Test
    public void TatooineMosEisleyPlayerMayRetrieveWhenTheirLandingCraftTakesOffFromHere() {
        var scn = beforeLanding();
        scn.MoveCardsToLocation(scn.GetDSCard("mos"), scn.GetDSCard("craft"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard("craft"), "Take off");
        assertTrue(retrievalOffered(scn));
    }

    @Test
    public void TatooineMosEisleyWeaponsDeployNormallyWithoutAStormtrooperHere() {
        var scn = GetScenario();
        var mos = scn.GetDSCard("mos");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, luke);
        scn.MoveCardsToLSHand(scn.GetLSCard("blaster2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("blaster2"));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, scn.GetLSCard("blaster2")));
        assertEquals(0, scn.GetLSForcePileCount());
    }
}
