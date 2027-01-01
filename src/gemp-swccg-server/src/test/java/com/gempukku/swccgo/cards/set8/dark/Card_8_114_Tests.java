package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_114_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("alter", "1_071");
                    put("noble", "1_99");
                    put("luke", "1_19");
                }},
                new HashMap<>()
                {{
                    put("tarl", "8_114"); //Sergeant Tarl
                    put("spice", "2_125"); //Spice Mines Of Kessel
                    put("kessel", "1_288");
                    put("destroyer", "1_302");
                    put("trooper", "1_194");
                    put("lando", "5_99");
                    put("tatooine", "1_289");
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
    public void SergeantTarlStatsAndKeywordsAreCorrect() {
        /**
         * Title: Sergeant Tarl
         * Uniqueness: Unique
         * Side: Dark
         * Type: Character
         * Subtype: Imperial
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 3
         * Icons: Imperial, Endor, Warrior
         * Species: Corellian
         * Keywords: Stormtrooper
         * Game Text: While Tarl is the trooper targeted by Spice Mines of Kessel, that Utinni Effect is
         *      immune to Alter and Tarl adds 4 to Force retrieved when completed. Subtracts 3 from Force opponent
         *      retrieves with Noble Sacrifice.
         * Lore: Took part in the capture of the Rebel Blockade Runner Tantive IV. Stormtrooper trained on Corulag.
         *      Corellia native.
         * Set: Endor
         * Rarity: U
         */

        var scn = GetScenario();

        var card = scn.GetDSCard("tarl").getBlueprint();

        assertEquals("Sergeant Tarl", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        assertEquals(Species.CORELLIAN,card.getSpecies());
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.STORMTROOPER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
        }});
        assertEquals(ExpansionSet.ENDOR,card.getExpansionSet());
        assertEquals(Rarity.U,card.getRarity());
    }

    @Test
    public void SergeantTarlMakesSpiceMinesOfKesselTargetingSelfImmuneToAlter() {
        //tests immunity both during initial play and after Spice Mines Of Kessel is deployed (active on table)
        var scn = GetScenario();

        var alter = scn.GetLSCard("alter");
        var rebelTrooper1 = scn.GetLSFiller(1);
        var rebelTrooper2 = scn.GetLSFiller(2);

        var tarl = scn.GetDSCard("tarl");
        var spice = scn.GetDSCard("spice");
        var kessel = scn.GetDSCard("kessel");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToDSHand(spice);
        scn.MoveCardsToLSHand(alter);

        scn.MoveLocationToTable(kessel);

        scn.MoveCardsToLocation(site,tarl,rebelTrooper1,rebelTrooper2);
        scn.CaptureCardWith(tarl,rebelTrooper1);

        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(spice);
        scn.DSChooseCard(kessel);
        scn.DSChooseCard(rebelTrooper1);
        scn.DSChooseCard(tarl);

        assertTrue(scn.LSDecisionAvailable("Deploying")); //Deploying Spice Mines Of Kessel - Optional responses

        assertFalse(scn.LSCardPlayAvailable(alter));
        scn.PassAllResponses();

        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertTrue(scn.IsAttachedTo(kessel,spice));
        assertFalse(scn.LSCardPlayAvailable(alter));
    }

    @Test
    public void SergeantTarlMakesSpiceMinesOfKesselTargetingNonSelfImmuneToAlter() {
        //tests immunity both during initial play and after Spice Mines Of Kessel is deployed (active on table)
        var scn = GetScenario();

        var alter = scn.GetLSCard("alter");
        var rebelTrooper1 = scn.GetLSFiller(1);
        var rebelTrooper2 = scn.GetLSFiller(2);

        var tarl = scn.GetDSCard("tarl");
        var spice = scn.GetDSCard("spice");
        var kessel = scn.GetDSCard("kessel");
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();

        scn.MoveCardsToDSHand(spice);
        scn.MoveCardsToLSHand(alter);

        scn.MoveLocationToTable(kessel);

        scn.MoveCardsToLocation(site,tarl,trooper,rebelTrooper1,rebelTrooper2);
        scn.CaptureCardWith(trooper,rebelTrooper1);

        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(spice);
        scn.DSChooseCard(kessel);
        scn.DSChooseCard(rebelTrooper1);
        scn.DSChooseCard(trooper);

        assertTrue(scn.LSDecisionAvailable("Deploying")); //Deploying Spice Mines Of Kessel - Optional responses

        assertTrue(scn.LSCardPlayAvailable(alter));
        scn.PassAllResponses();

        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertTrue(scn.IsAttachedTo(kessel,spice));
        assertTrue(scn.LSCardPlayAvailable(alter));
    }

    /** The captive and his trooper escort reach Spice Mines Of Kessel aboard a ship; returns the Force retrieved. */
    private int ForceRetrievedBySpiceMines(VirtualTableScenario scn, String escort) {
        var captive = scn.GetLSFiller(1);
        var spice = scn.GetDSCard("spice");
        var kessel = scn.GetDSCard("kessel");
        var destroyer = scn.GetDSCard("destroyer");
        var trooper = scn.GetDSCard(escort);
        var tatooine = scn.GetDSCard("tatooine");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(spice);
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        scn.BoardAsPassenger(destroyer, trooper);
        scn.MoveCardsToLocation(site, captive);
        scn.CaptureCardWith(trooper, captive);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4),
                scn.GetDSFiller(5), scn.GetDSFiller(6), scn.GetDSFiller(7), scn.GetDSFiller(8));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(spice);
        scn.DSChooseCard(kessel);
        scn.DSChooseCard(captive);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(destroyer, kessel);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, captive);
        // Spice Mines Of Kessel itself is lost too
        return 9 - scn.GetDSLostPileCount();
    }

    @Test
    public void SergeantTarlAddsFourToForceRetrievedBySpiceMinesOfKessel() {
        //test1: any other trooper retrieves the captive's forfeit of 2
        //test2: Tarl retrieves 4 more
        assertEquals(2, ForceRetrievedBySpiceMines(GetScenario(), "trooper")); //test1
        assertEquals(6, ForceRetrievedBySpiceMines(GetScenario(), "tarl")); //test2
    }

    /** Light Side sacrifices Luke (power 3, forfeit 7) after Dark Side deploys Lando (power 3); returns the Force retrieved. */
    private int ForceRetrievedWithNobleSacrifice(VirtualTableScenario scn, boolean tarlOnTable) {
        var lando = scn.GetDSCard("lando");
        var noble = scn.GetLSCard("noble");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(lando);
        scn.MoveCardsToLSHand(noble);
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(tarlOnTable ? "tarl" : "trooper"));
        for (int i = 1; i <= 9; ++i)
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(i));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(lando);
        scn.DSChooseCard(site);
        scn.PassResponses("Use 2 Force");
        scn.PassResponses("Deploying");
        scn.LSPlayCard(noble);
        scn.LSChooseCard(lando);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.LSExpectDecision("Do you want to retrieve");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, luke);
        return 9 - scn.GetLSLostPileCount();
    }

    @Test
    public void SergeantTarlSubtractsThreeFromForceOpponentRetrievesWithNobleSacrifice() {
        int without = ForceRetrievedWithNobleSacrifice(GetScenario(), false);
        int with = ForceRetrievedWithNobleSacrifice(GetScenario(), true);
        assertEquals(without - 3, with);
    }
}
