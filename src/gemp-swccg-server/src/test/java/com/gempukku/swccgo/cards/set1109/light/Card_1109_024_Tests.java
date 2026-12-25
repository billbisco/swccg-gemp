package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.legacy.WatchYourStepTestSupport;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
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

public class Card_1109_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    putAll(WatchYourStepTestSupport.pulledCards());
                    put("luke", "1_19");
                    put("filler", "1_19");
                    put("filler2", "1_20");
                    put("corellian", "2_6");
                    put("corellian2", "2_6");
                    put("boshek", "1_4");
                    put("forest", "7_121");
                    put("jungle", "1_137");
                    put("saber", "1_155");
                    put("cloudcar", "5_88");
                    put("palejo", "6_31");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("vader", "1_168");
                    put("walker", "8_171");
                }},
                10, 10,
                WatchYourStepTestSupport.startWith("1109_24"),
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
    public void WatchYourStepStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wys").getBlueprint();
        assertEquals("Watch Your Step", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.OBJECTIVE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertFalse(card.isLegacy());
    }

    @Test
    public void WatchYourStepNonCorellianWithAbilityPlacesCardFromHandToDeployToCorellia() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var filler = scn.GetLSCard("filler");
        var filler2 = scn.GetLSCard("filler2");
        var city = scn.GetLSCard("city");

        scn.StartGame();
        scn.MoveCardsToLSHand(luke, filler, filler2);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.LSDeployAvailable(luke));
        scn.LSDeployCard(luke);
        scn.LSChooseCard(city);
        assertTrue(selectable(scn, scn.LS, filler));
        assertTrue(selectable(scn, scn.LS, filler2));
        assertFalse(selectable(scn, scn.LS, luke));
        scn.LSChooseCard(filler);
        scn.PassAllResponses();

        assertAtLocation(city, luke);
        assertEquals(Zone.USED_PILE, filler.getZone());
        assertInHand(filler2);
    }

    @Test
    public void WatchYourStepCorellianDeploysToCorelliaWithoutPlacingCard() {
        var scn = GetScenario();
        var corellian = scn.GetLSCard("corellian");
        var filler = scn.GetLSCard("filler");
        var city = scn.GetLSCard("city");

        scn.StartGame();
        scn.MoveCardsToLSHand(corellian, filler);
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSDeployCard(corellian);
        scn.LSChooseCard(city);
        scn.PassAllResponses();

        assertAtLocation(city, corellian);
        assertInHand(filler);
    }

    @Test
    public void WatchYourStepNonCorellianDeploysOutsideCorelliaWithoutPlacingCard() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var filler = scn.GetLSCard("filler");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(luke, filler);
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSDeployCard(luke);
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();

        assertAtLocation(dsSite, luke);
        assertInHand(filler);
    }

    @Test
    public void WatchYourStepNonCorellianMayNotDeployToCorelliaWithNoOtherCardInHand() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var city = scn.GetLSCard("city");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        for (var card : new ArrayList<>(scn.GetLSHand())) {
            scn.MoveCardsToTopOfLSUsedPile((PhysicalCardImpl) card);
        }
        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn(Phase.DEPLOY);

        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(luke);
        scn.LSChooseCard(city);
        assertInHand(luke);
        assertEquals(force, scn.GetLSForcePileCount());

        scn.LSDeployCard(luke);
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, luke);
    }

    @Test
    public void ThisPlaceCanBeALittleRoughAddsOneToYourForceGenerationAtCorelliaSpaceportSites() {
        var scn = GetScenario();
        scn.StartGame();
        var city = scn.GetLSCard("city");
        float before = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), city, scn.LS);
        scn.gameState().flipCard(scn.game(), scn.GetLSCard("wys"), true);
        float after = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), city, scn.LS);
        assertEquals(before + 1, after, scn.epsilon);
    }

    @Test
    public void WatchYourStepDeploysCorelliaWithAFreighterAndCorellianPilotAndSpaceportCity() {
        var scn = GetScenario();
        scn.StartGame();
        var corellia = scn.GetLSCard("corellia");
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("wys"));
        assertInZone(Zone.LOCATIONS, corellia, scn.GetLSCard("city"));
        assertAtLocation(corellia, scn.GetLSCard("falcon"));
        assertTrue(scn.IsAboard(scn.GetLSCard("falcon"), scn.GetLSCard("han")));
    }

    @Test
    public void WatchYourStepOpponentAlsoPlacesACardFromHandToDeployToCorellia() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var city = scn.GetLSCard("city");
        scn.StartGame();
        scn.MoveCardsToDSHand(trooper, trooper2);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(city);
        scn.PassAllResponses();
        assertAtLocation(city, trooper);
        assertTrue(scn.GetDSUsedPile().contains(trooper2));
    }

    @Test
    public void WatchYourStepYouMayNotForceDrainAtCorelliaSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(scn.GetLSCard("corellia")));
    }

    @Test
    public void WatchYourStepDeploysAGenericSiteOnceInYourDeployPhase() {
        var scn = GetScenario();
        var wys = scn.GetLSCard("wys");
        scn.StartGame();
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("forest"), scn.GetLSCard("jungle"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(wys, "Deploy a <> site");
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("forest")));
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("jungle")));
        scn.LSChooseCard(scn.GetLSCard("forest"));
        while (scn.GetLSCard("forest").getZone() != Zone.LOCATIONS) {
            scn.LSDecided(0);
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("forest"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(wys, "Deploy a <> site"));
    }

    /** Han at Corellia system and Corellians in control of one or two Corellia battleground sites, one phase later. */
    private VirtualTableScenario withCorelliansAt(boolean twoSites) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("city"), scn.GetLSCard("corellian"));
        if (twoSites) {
            scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("corellian2"));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void WatchYourStepFlipsWhenCorelliansControlTwoCorelliaBattlegroundSites() {
        assertEquals("This Place Can Be A Little Rough", withCorelliansAt(true).GetLSCard("wys").getTitle());
    }

    @Test
    public void WatchYourStepDoesNotFlipWithOneSite() {
        assertEquals("Watch Your Step", withCorelliansAt(false).GetLSCard("wys").getTitle());
    }

    @Test
    public void WatchYourStepDoesNotFlipWhenANonCorellianControlsTheSecondSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("city"), scn.GetLSCard("corellian"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals("Watch Your Step", scn.GetLSCard("wys").getTitle());
    }

    @Test
    public void ThisPlaceCanBeALittleRoughKeepsTheCostToDeployToCorellia() {
        var scn = withCorelliansAt(true);
        var luke = scn.GetLSCard("luke");
        var filler = scn.GetLSCard("filler");
        scn.MoveCardsToLSHand(luke, filler);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(scn.GetLSCard("city"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("city"), luke);
        assertTrue(scn.GetLSUsedPile().contains(filler));
    }

    @Test
    public void ThisPlaceCanBeALittleRoughDeploysBoShekOrACorellianOfAbilityLessThanThreeOncePerDeployPhase() {
        var scn = withCorelliansAt(true);
        var wys = scn.GetLSCard("wys");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("boshek"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("filler"));
        scn.LSUseCardAction(wys, "Deploy a character");
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("boshek")));
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("boshek"));
        scn.LSChooseCard(scn.GetLSCard("city"));
        scn.PassAllResponses();
        //BoShek is no Corellian, so a card from hand goes to Used Pile
        assertAtLocation(scn.GetLSCard("city"), scn.GetLSCard("boshek"));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("filler")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(wys, "Deploy a character"));
    }

    @Test
    public void ThisPlaceCanBeALittleRoughDrawsTheBottomCardOfReserveDeckForOneForceAtTheEndOfATurn() {
        var scn = withCorelliansAt(true);
        var wys = scn.GetLSCard("wys");
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.DRAW);
        scn.LSPass();
        scn.DSPass();
        for (int i = 0; i < 20 && !scn.LSActionAvailable("Draw bottom card of Reserve Deck"); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        var bottom = scn.GetLSReserveDeck().get(scn.GetLSReserveDeckCount() - 1);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(wys, "Draw bottom card of Reserve Deck");
        scn.PassForceUseResponses();
        assertTrue(scn.GetLSHand().contains(bottom));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void ThisPlaceCanBeALittleRoughFlipsBackWhenYouDoNotOccupyTwoBattlegrounds() {
        var scn = withCorelliansAt(true);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("corellian2"), scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals("Watch Your Step", scn.GetLSCard("wys").getTitle());
    }

    /** Whether Luke's weapon hits Vader (ability 6) at Spaceport City with destinies of 4. */
    private boolean hitsVader(boolean backUp) {
        var scn = backUp ? withCorelliansAt(true) : withCorelliansAt(false);
        var city = scn.GetLSCard("city");
        var saber = scn.GetLSCard("saber");
        scn.MoveCardsToLocation(city, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), saber);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(4);
        scn.PrepareLSDestiny(4);
        scn.LSInitiateBattle(city);
        scn.PassAllResponses();
        scn.LSUseCardAction(saber);
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn.GetDSCard("vader").isHit();
    }

    @Test
    public void ThisPlaceCanBeALittleRoughNonBlasterCharacterWeaponDestinyDrawsAreTwoLowerAtCorelliaSites() {
        assertTrue(hitsVader(false));
        assertFalse(hitsVader(true));
    }

    @Test
    public void ThisPlaceCanBeALittleRoughYourCombatVehicleDeploysOnlyToACorelliaSiteWithOpponentsVehicle() {
        var scn = withCorelliansAt(true);
        var car = scn.GetLSCard("cloudcar");
        //the car's pilot is no Corellian, so another card in hand is needed
        scn.MoveCardsToLSHand(car, scn.GetLSCard("filler"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetDSCard("walker"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(car);
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("forest")));
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("city")));
    }

    @Test
    public void ThisPlaceCanBeALittleRoughPalejoReshadWorksOnCorellia() {
        for (boolean backUp : new boolean[]{true, false}) {
            var scn = withCorelliansAt(backUp);
            var corellian = scn.GetLSCard("corellian");
            int before = scn.GetPower(corellian);
            scn.MoveCardsToLocation(scn.GetLSCard("city"), scn.GetLSCard("palejo"));
            //a non-unique Corellian is power +2
            assertEquals(backUp ? before + 2 : before, scn.GetPower(corellian));
        }
    }

    @Test
    public void ThisPlaceCanBeALittleRoughDrawsNoCardFromAnEmptyReserveDeck() {
        var scn = withCorelliansAt(true);
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.DRAW);
        while (scn.GetLSReserveDeckCount() > 0)
            scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        scn.LSPass();
        scn.DSPass();
        for (int i = 0; i < 20 && scn.gameState().getCurrentPlayerId().equals(scn.LS); i++) {
            assertFalse(scn.LSActionAvailable("Draw bottom card of Reserve Deck"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
