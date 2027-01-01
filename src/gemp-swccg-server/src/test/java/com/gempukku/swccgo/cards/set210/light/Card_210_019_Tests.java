package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("kit", "210_19");
                    put("docks", "12_74");
                    put("chambers", "14_49");
                    put("cruiser", "12_90");
                    put("card", "1_28");
                    put("naboo", "12_78");
                    put("bravo", "14_58");
                }},
                new HashMap<>()
                {{
                    put("trooper", "1_194");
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
    public void KitFistoStatsAndKeywordsAreCorrect() {
        /**
         * Title: Kit Fisto
         * Side: Light
         * Type: Character
         * Subtype: Jedi Master
         * Uniqueness: Unique
         * Destiny: 1
         * Deploy: 6
         * Power: 5
         * Ability: 7
         * Landspeed: 1
         * Forfeit: 7
         * Icons: Pilot Warrior
         * Lore: Nautolan Jedi Council member.
         * Game Text: [Pilot] 2. Deploys -1 to an [Episode I] site (-2 if underwater). Landspeed = 2. Once per turn,
         *              may use 1 Force (or place your combat card here in Used Pile) to draw top card of Reserve
         *              Deck. Immune to attrition < 5.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("kit").getBlueprint();

        assertEquals("Kit Fisto", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.JEDI_MASTER);
            add(Icon.VIRTUAL_SET_10);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>());
        assertEquals(Species.NAUTOLAN, card.getSpecies());
    }

    private int CostToDeployKitTo(VirtualTableScenario scn, PhysicalCardImpl site) {
        var kit = scn.GetLSCard("kit");
        scn.MoveCardsToLSHand(kit);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(kit);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, kit);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void KitFistoDeploysForOneLessToEpisodeOneSite() {
        var scn = GetScenario();

        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        assertEquals(5, CostToDeployKitTo(scn, marketplace));
    }

    @Test
    public void KitFistoDeploysForTwoLessToUnderwaterEpisodeOneSite() {
        var scn = GetScenario();

        var chambers = scn.GetLSCard("chambers");

        scn.StartGame();

        scn.MoveLocationToTable(chambers);
        assertEquals(4, CostToDeployKitTo(scn, chambers));
    }

    @Test
    public void KitFistoDeploysForFullCostToOtherSite() {
        var scn = GetScenario();

        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        assertEquals(6, CostToDeployKitTo(scn, chasm));
    }

    @Test
    public void KitFistoDeploysForFullCostToEpisodeOneSystem() {
        var scn = GetScenario();

        var kit = scn.GetLSCard("kit");
        var naboo = scn.GetLSCard("naboo");
        var cruiser = scn.GetLSCard("cruiser");

        scn.StartGame();

        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, cruiser);
        scn.MoveCardsToLSHand(kit);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(kit);
        scn.LSChooseCard(cruiser);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(cruiser, kit));
        //only a site makes Kit cost less
        assertEquals(force - 6, scn.GetLSForcePileCount());
        //2 of its own, +1 at Naboo, and [Pilot] 2
        assertEquals(5, scn.GetPower(cruiser));
    }

    @Test
    public void KitFistoHasLandspeedTwoAndImmunityToAttritionLessThanFive() {
        var scn = GetScenario();

        var kit = scn.GetLSCard("kit");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), kit);
        assertEquals(2, scn.GetLandspeed(kit));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), kit), scn.epsilon);
    }

    @Test
    public void KitFistoUsesOneForceToDrawTopCardOfReserveDeckOncePerTurn() {
        var scn = GetScenario();

        var kit = scn.GetLSCard("kit");
        var card = scn.GetLSCard("card");
        var naboo = scn.GetLSCard("naboo");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), kit);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(naboo);
        int force = scn.GetLSForcePileCount();
        assertFalse(scn.LSCardActionAvailable(kit, "Combat Card"));
        scn.LSUseCardAction(kit, "Use 1 Force");
        scn.PassAllResponses();
        assertInHand(naboo);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(kit));
    }

    @Test
    public void KitFistoPlacesCombatCardInUsedPileToDrawTopCardOfReserveDeck() {
        var scn = GetScenario();

        var kit = scn.GetLSCard("kit");
        var card = scn.GetLSCard("card");
        var naboo = scn.GetLSCard("naboo");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), kit);
        scn.StackCardsFaceDownOn(kit, card);
        card.setCombatCard(true);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(naboo);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(kit, "Combat Card");
        scn.LSChooseCard(card);
        scn.PassAllResponses();
        assertInHand(naboo);
        assertInZone(Zone.USED_PILE, card);
        assertEquals(force, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(kit));
    }
}
