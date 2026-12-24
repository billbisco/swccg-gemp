package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_073_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_73");
                    put("bow", "8_87");
                    put("forest", "8_72");
                    put("ewok", "8_12");
                    put("teebo", "8_30");
                    put("speeder", "1_151");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("bike", "8_169");
                    put("tempest", "8_171");
                }},
                60, 60,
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
    public void EwokVillageStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Endor: Ewok Village", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    @Test
    public void EwokVillageForceIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        assertEquals(1, scn.GetLSIconsOnLocation(card));
        assertEquals(1, scn.GetDSIconsOnLocation(card));
    }

    @Test
    public void EwokVillageAllowsNoVehiclesFromEitherSide() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var speeder = scn.GetLSCard("speeder");
        var bike = scn.GetDSCard("bike");
        var tempest = scn.GetDSCard("tempest");
        var dsite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLSHand(speeder);
        scn.MoveCardsToDSHand(bike, tempest);
        scn.DSActivateForceCheat(8);
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(bike);
        assertTrue(scn.DSHasCardChoiceAvailable(dsite));
        assertFalse(scn.DSHasCardChoiceAvailable(card));
        scn.DSChooseCard(dsite);
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSDeployCard(tempest);
        assertFalse(scn.DSHasCardChoiceAvailable(card));
        scn.DSChooseCard(dsite);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(speeder);
        assertTrue(scn.LSHasCardChoiceAvailable(dsite));
        assertFalse(scn.LSHasCardChoiceAvailable(card));
    }

    @Test
    public void EwokVillageEwokWeaponsDeployOneLessHereOnly() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var forest = scn.GetLSCard("forest");
        var ewok = scn.GetLSCard("ewok");
        var teebo = scn.GetLSCard("teebo");
        var bow = scn.GetLSCard("bow");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(card, ewok);
        scn.MoveCardsToLocation(forest, teebo);
        scn.MoveCardsToLSHand(bow);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(bow, ewok);
        assertTrue(scn.IsAttachedTo(ewok, bow));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void EwokVillageEwokWeaponsDeployForFullCostElsewhereOnEndor() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var forest = scn.GetLSCard("forest");
        var ewok = scn.GetLSCard("ewok");
        var teebo = scn.GetLSCard("teebo");
        var bow = scn.GetLSCard("bow");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(card, ewok);
        scn.MoveCardsToLocation(forest, teebo);
        scn.MoveCardsToLSHand(bow);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(bow, teebo);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void EwokVillageAddsOneToDarkForceDrainWhileNoEwokOnEndor() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var forest = scn.GetLSCard("forest");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(card, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(card);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void EwokVillageDoesNotAddToDarkForceDrainWithAnEwokElsewhereOnEndor() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var forest = scn.GetLSCard("forest");
        var trooper = scn.GetDSCard("trooper");
        var teebo = scn.GetLSCard("teebo");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(card, trooper);
        scn.MoveCardsToLocation(forest, teebo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(card);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void EwokVillageDoesNotAddToLightForceDrain() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var lsf1 = scn.GetLSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, lsf1);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(card);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }
}
