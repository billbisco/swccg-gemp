package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_076_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("facilities", "7_76");
                    put("roche", "7_124");
                    put("bwing", "7_140");
                    put("xwing", "1_146");
                    put("torpedoes", "1_158");
                    put("xcannon", "7_162");
                    put("corvette", "1_140");
                    put("quad", "1_159");
                    put("speeder", "3_69");
                    put("laser", "3_74");
                    put("luke", "1_19");
                    put("blaster", "1_156");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("destroyer", "1_302");
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("cloudcar", "5_178");
                    put("tielaser", "2_158");
                    put("trooper", "1_194");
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
    public void SlaynAndKorpilFacilitiesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("facilities").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

        /** Fires the weapon at the target with a destiny of 7 and finishes the 'hit'. */
        private void LSHits(VirtualTableScenario scn, PhysicalCardImpl location, PhysicalCardImpl weapon, PhysicalCardImpl target) {
            scn.LSActivateForceCheat(4);
            scn.LSStartBattleAndSkipToWeaponsSegment(location);
            scn.PrepareLSDestiny(7);
            scn.LSUseCardAction(weapon);
            scn.LSChooseCard(target);
            scn.PassAllResponses();
            assertTrue(target.isHit());
        }

    @Test
    public void SlaynAndKorpilFacilitiesDeploysOnRocheSystemOnly() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var roche = scn.GetLSCard("roche");

        scn.StartGame();
        scn.MoveCardsToLSHand(facilities);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(facilities));
        scn.MoveLocationToTable(roche);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(facilities);
        scn.LSChooseCard(roche);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(roche, facilities));
    }

    @Test
    public void SlaynAndKorpilFacilitiesDeploysStarshipWeaponFromReserveDeckOnYourBwingOncePerDeployPhase() {
        var scn = GetScenario();
        //test1: a starship weapon that may deploy on a B-wing is offered; one that may not is not
        //test2: it lands on the B-wing, not on the X-wing that could also carry it
        //test3: only once during the deploy phase
        var facilities = scn.GetLSCard("facilities");
        var roche = scn.GetLSCard("roche");
        var bwing = scn.GetLSCard("bwing");
        var xwing = scn.GetLSCard("xwing");
        var torpedoes = scn.GetLSCard("torpedoes");
        var xcannon = scn.GetLSCard("xcannon");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.AttachCardsTo(roche, facilities);
        scn.MoveCardsToLocation(roche, bwing, xwing);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(torpedoes, xcannon);

        assertTrue(scn.LSCardActionAvailable(facilities, "Deploy"));
        scn.LSUseCardAction(facilities, "Deploy");
        assertTrue(scn.LSHasCardChoiceAvailable(torpedoes));
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(torpedoes);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(bwing, torpedoes)); //test2
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(facilities, "Deploy")); //test3
    }

    @Test
    public void SlaynAndKorpilFacilitiesCannotDeployStarshipWeaponWithoutYourBwing() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var roche = scn.GetLSCard("roche");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.AttachCardsTo(roche, facilities);
        scn.MoveCardsToLocation(roche, xwing);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(facilities));
    }

    @Test
    public void SlaynAndKorpilFacilitiesRetrievesTwoForceWhenYourStarfighterHitsOpponentsStarship() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var roche = scn.GetLSCard("roche");
        var bwing = scn.GetLSCard("bwing");
        var torpedoes = scn.GetLSCard("torpedoes");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.AttachCardsTo(roche, facilities);
        scn.MoveCardsToLocation(roche, bwing, destroyer);
        scn.AttachCardsTo(bwing, torpedoes);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        LSHits(scn, roche, torpedoes, destroyer);

        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void SlaynAndKorpilFacilitiesRetrievesTwoForceWhenYourVehicleHitsOpponentsVehicle() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var roche = scn.GetLSCard("roche");
        var speeder = scn.GetLSCard("speeder");
        var laser = scn.GetLSCard("laser");
        var cloudcar = scn.GetDSCard("cloudcar");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(roche);
        scn.AttachCardsTo(roche, facilities);
        scn.MoveCardsToLocation(site, speeder, cloudcar);
        scn.AttachCardsTo(speeder, laser);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        LSHits(scn, site, laser, cloudcar);

        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void SlaynAndKorpilFacilitiesDoesNotRetrieveWhenYourCapitalStarshipHitsOpponentsStarship() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var roche = scn.GetLSCard("roche");
        var corvette = scn.GetLSCard("corvette");
        var quad = scn.GetLSCard("quad");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.AttachCardsTo(roche, facilities);
        scn.MoveCardsToLocation(roche, corvette, tie);
        scn.AttachCardsTo(corvette, quad);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        LSHits(scn, roche, quad, tie);

        assertEquals(3, scn.GetLSLostPileCount());
    }

    @Test
    public void SlaynAndKorpilFacilitiesDoesNotRetrieveWhenYourVehicleHitsACharacter() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var roche = scn.GetLSCard("roche");
        var speeder = scn.GetLSCard("speeder");
        var laser = scn.GetLSCard("laser");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(roche);
        scn.AttachCardsTo(roche, facilities);
        scn.MoveCardsToLocation(site, speeder, trooper);
        scn.AttachCardsTo(speeder, laser);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        LSHits(scn, site, laser, trooper);

        assertEquals(3, scn.GetLSLostPileCount());
    }

    @Test
    public void SlaynAndKorpilFacilitiesDoesNotRetrieveWhenYourCharacterHitsOpponentsVehicle() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var roche = scn.GetLSCard("roche");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var cloudcar = scn.GetDSCard("cloudcar");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(roche);
        scn.AttachCardsTo(roche, facilities);
        scn.MoveCardsToLocation(site, luke, cloudcar);
        scn.AttachCardsTo(luke, blaster);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        LSHits(scn, site, blaster, cloudcar);

        assertEquals(3, scn.GetLSLostPileCount());
    }

    @Test
    public void SlaynAndKorpilFacilitiesDoesNotRetrieveWhenOpponentsStarfighterHitsYourStarship() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var roche = scn.GetLSCard("roche");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        var tielaser = scn.GetDSCard("tielaser");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.AttachCardsTo(roche, facilities);
        scn.MoveCardsToLocation(roche, xwing, tie);
        scn.AttachCardsTo(tie, tielaser);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(roche);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(tielaser);
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();

        assertTrue(xwing.isHit());
        assertEquals(3, scn.GetLSLostPileCount());
    }

    @Test
    public void SlaynAndKorpilFacilitiesIsImmuneToAlter() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var roche = scn.GetLSCard("roche");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.AttachCardsTo(roche, facilities);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.SkipToDSTurn(Phase.DEPLOY);

        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
