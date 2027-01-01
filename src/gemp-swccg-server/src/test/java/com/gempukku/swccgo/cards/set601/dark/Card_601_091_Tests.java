package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_091_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("revolution", "1_62");
                    put("goo", "7_62");
                    put("farm", "1_132");
                    put("bespin", "5_76");
                    put("carbon", "5_82");
                }},
                new HashMap<>()
                {{
                    put("effect", "601_91");
                    put("precautions", "8_132");
                    put("vader", "1_168");
                    put("bespinds", "5_164");
                    put("dstrooper", "1_194");
                }},
                10,
                10,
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
    public void NiChubaNaStatsAndKeywordsAreCorrect() {
        /**
         * Title: Ni Chuba Na??
         * Side: Dark
         * Type: Effect
         * Uniqueness: Unique
         * Destiny: 4
         * Icons: Episode I Tatooine
         * Lore: “Your buddy here was about to be turned into orange goo. He picked a fight with a Dug. An especially dangerous Dug called Sebulba.”
         * Game Text: Deploy on table. Your Force generation is +1. Once per game, may relocate this Effect to a
         *              site. At same and related locations, Revolution is canceled and your cards may not have their
         *              deploy costs modified by Goo Nee Tay. Security Precautions is canceled. [Immune to Alter]
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("effect").getBlueprint();

        assertEquals("Ni Chuba Na??", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EFFECT, card.getCardCategory());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void NiChubaNaAddsOneToYourForceGeneration() {
        var scn = GetScenario();

        var effect = scn.GetDSCard("effect");

        scn.StartGame();

        var modifiers = scn.game().getModifiersQuerying();
        float yours = modifiers.getTotalForceGeneration(scn.gameState(), scn.DS);
        float opponents = modifiers.getTotalForceGeneration(scn.gameState(), scn.LS);
        scn.MoveCardsToDSSideOfTable(effect);
        assertEquals(yours + 1, modifiers.getTotalForceGeneration(scn.gameState(), scn.DS), scn.epsilon);
        assertEquals(opponents, modifiers.getTotalForceGeneration(scn.gameState(), scn.LS), scn.epsilon);
    }

    @Test
    public void NiChubaNaRelocatesToSiteOncePerGame() {
        var scn = GetScenario();

        var effect = scn.GetDSCard("effect");
        var bespin = scn.GetLSCard("bespin");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSSideOfTable(effect);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(effect);
        assertFalse(scn.DSHasCardChoiceAvailable(bespin));
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(marketplace, effect));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(effect));
    }

    @Test
    public void NiChubaNaCancelsRevolutionAtSameAndRelatedLocations() {
        var scn = GetScenario();

        var effect = scn.GetDSCard("effect");
        var revolution = scn.GetLSCard("revolution");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(farm);
        scn.AttachCardsTo(farm, revolution);
        scn.AttachCardsTo(marketplace, effect);
        scn.DSPass();
        scn.DSChooseYes();
        scn.LSPass();
        scn.DSChooseAction("Cancel Revolution");
        scn.PassAllResponses();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, revolution);
    }

    @Test
    public void NiChubaNaDoesNotCancelRevolutionElsewhereOrFromSideOfTable() {
        var scn = GetScenario();

        var effect = scn.GetDSCard("effect");
        var revolution = scn.GetLSCard("revolution");
        var marketplace = scn.GetDSCard("starting-location");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.AttachCardsTo(chasm, revolution);
        scn.MoveCardsToDSSideOfTable(effect);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(chasm, revolution));
        scn.AttachCardsTo(marketplace, effect);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(chasm, revolution));
    }

    private int CostToDeployVaderTo(VirtualTableScenario scn, PhysicalCardImpl site) {
    var vader = scn.GetDSCard("vader");
    scn.AttachCardsTo(scn.GetDSCard("starting-location"), scn.GetDSCard("effect"));
    scn.MoveCardsToSideOfTable(scn.DS, scn.GetLSCard("goo"));
    scn.MoveCardsToDSHand(vader);
    scn.DSActivateForceCheat(12);
    scn.SkipToPhase(Phase.DEPLOY);
    int force = scn.GetDSForcePileCount();
    scn.DSDeployCard(vader);
    scn.DSChooseCard(site);
    scn.PassAllResponses();
    assertAtLocation(site, vader);
    return force - scn.GetDSForcePileCount();
    }

    @Test
    public void NiChubaNaStopsGooNeeTayModifyingYourDeployCostsHere() {
        var scn = GetScenario();

        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        //Vader costs 6, and Goo Nee Tay makes it 8
        assertEquals(6, CostToDeployVaderTo(scn, marketplace));
    }

    @Test
    public void NiChubaNaLetsGooNeeTayModifyYourDeployCostsElsewhere() {
        var scn = GetScenario();

        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        assertEquals(8, CostToDeployVaderTo(scn, chasm));
    }

    @Test
    public void NiChubaNaCancelsSecurityPrecautionsOnTable() {
        var scn = GetScenario();

        var effect = scn.GetDSCard("effect");
        var precautions = scn.GetDSCard("precautions");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.AttachCardsTo(marketplace, precautions);
        scn.MoveCardsToDSSideOfTable(effect);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, precautions);
    }

    @Test
    public void NiChubaNaCancelsSecurityPrecautionsBeingDeployed() {
        var scn = GetScenario();

        var effect = scn.GetDSCard("effect");
        var precautions = scn.GetDSCard("precautions");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToDSHand(precautions);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(precautions);
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, precautions);
    }
}
