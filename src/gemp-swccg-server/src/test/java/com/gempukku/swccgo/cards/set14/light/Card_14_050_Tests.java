package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("entrance", "14_50");
                    put("chambers", "14_49");
                    put("jarjar", "14_10");
                    put("luke", "1_19");
                    put("revolution", "1_62");
                    put("swamp", "12_80");
                }},
                new HashMap<>() {{
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("droid", "11_60");
                    put("presence", "1_227");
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
    public void OtohGungaEntranceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("entrance").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(Title.Naboo, card.getSystemName());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("entrance")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.UNDERWATER);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Light Side deploys the card; returns the Force used. */
    private int LSForceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(card, site);
        assertAtLocation(site, card);
        return force - scn.GetLSForcePileCount();
    }

    /** Dark Side deploys the card; returns the Force used. */
    private int DSForceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(card, site);
        assertAtLocation(site, card);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void OtohGungaEntranceYourGungansDeployForOneLessHere() {
        var scn = GetScenario();
        var entrance = scn.GetLSCard("entrance");
        var jarjar = scn.GetLSCard("jarjar");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        assertEquals(2 - 1, LSForceUsedToDeploy(scn, jarjar, entrance));
    }

    @Test
    public void OtohGungaEntranceYourGungansDeployForFullCostToAnotherUnderwaterSite() {
        var scn = GetScenario();
        var entrance = scn.GetLSCard("entrance");
        var chambers = scn.GetLSCard("chambers");
        var jarjar = scn.GetLSCard("jarjar");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        scn.MoveLocationToTable(chambers);
        assertEquals(2, LSForceUsedToDeploy(scn, jarjar, chambers));
    }

    @Test
    public void OtohGungaEntranceYourOtherCharactersDeployForFourMoreHere() {
        var scn = GetScenario();
        var entrance = scn.GetLSCard("entrance");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        assertEquals(3 + 4, LSForceUsedToDeploy(scn, luke, entrance));
    }

    @Test
    public void OtohGungaEntranceOpponentsCharactersDeployForFourMoreToAnotherUnderwaterSite() {
        var scn = GetScenario();
        var entrance = scn.GetLSCard("entrance");
        var chambers = scn.GetLSCard("chambers");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        scn.MoveLocationToTable(chambers);
        scn.MoveCardsToLocation(chambers, trooper1);
        assertEquals(1 + 4, DSForceUsedToDeploy(scn, trooper2, chambers));
    }

    @Test
    public void OtohGungaEntranceCardsWithoutAbilityDeployForNormalCostToUnderwaterSites() {
        var scn = GetScenario();
        var entrance = scn.GetLSCard("entrance");
        var trooper1 = scn.GetDSCard("trooper1");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        scn.MoveCardsToLocation(entrance, trooper1);
        assertEquals(1, DSForceUsedToDeploy(scn, droid, entrance));
    }

    @Test
    public void OtohGungaEntranceCharactersDeployForNormalCostToSitesThatAreNotUnderwater() {
        var scn = GetScenario();
        var entrance = scn.GetLSCard("entrance");
        var swamp = scn.GetLSCard("swamp");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        scn.MoveLocationToTable(swamp);
        assertEquals(3, LSForceUsedToDeploy(scn, luke, swamp));
    }

    @Test
    public void OtohGungaEntranceYourGungansMoveFromHereForFree() {
        var scn = GetScenario();
        //test1: a Gungan moves away from here for free
        //test2: moving back here costs the normal 1 Force
        var entrance = scn.GetLSCard("entrance");
        var chambers = scn.GetLSCard("chambers");
        var jarjar = scn.GetLSCard("jarjar");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        scn.MoveLocationToTable(chambers);
        scn.MoveCardsToLocation(entrance, jarjar);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(jarjar, chambers);
        scn.PassAllResponses();
        assertAtLocation(chambers, jarjar);
        assertEquals(force, scn.GetLSForcePileCount()); //test1
        scn.SkipToLSTurn(Phase.MOVE);
        force = scn.GetLSForcePileCount();
        scn.LSMoveCard(jarjar, entrance);
        scn.PassAllResponses();
        assertAtLocation(entrance, jarjar);
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void OtohGungaEntranceOtherCharactersPayToMoveFromHere() {
        var scn = GetScenario();
        var entrance = scn.GetLSCard("entrance");
        var chambers = scn.GetLSCard("chambers");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        scn.MoveLocationToTable(chambers);
        scn.MoveCardsToLocation(entrance, luke);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(luke, chambers);
        scn.PassAllResponses();
        assertAtLocation(chambers, luke);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void OtohGungaEntranceLightSideMayNotForceDrainHereButDarkSideMay() {
        var scn = GetScenario();
        //test1: with a Dark Side icon added here Light Side still may not Force drain
        //test2: Light Side may Force drain elsewhere
        //test3: Dark Side may Force drain here
        var entrance = scn.GetLSCard("entrance");
        var luke = scn.GetLSCard("luke");
        var jarjar = scn.GetLSCard("jarjar");
        var trooper1 = scn.GetDSCard("trooper1");
        var presence = scn.GetDSCard("presence");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        scn.AttachCardsTo(entrance, presence);
        scn.MoveCardsToLocation(entrance, luke);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jarjar);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, scn.GetIconCount(entrance, Icon.DARK_FORCE));
        assertFalse(scn.LSForceDrainAvailable(entrance)); //test1
        assertTrue(scn.LSForceDrainAvailable(scn.GetDSStartingLocation())); //test2
        scn.SkipToPhase(Phase.DRAW);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLocation(entrance, trooper1);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(entrance)); //test3
    }

    @Test
    public void OtohGungaEntranceIsImmuneToRevolution() {
        var scn = GetScenario();
        var entrance = scn.GetLSCard("entrance");
        var swamp = scn.GetLSCard("swamp");
        var revolution = scn.GetLSCard("revolution");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLSHand(revolution);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(revolution);
        assertTrue(scn.LSHasCardChoiceAvailable(swamp));
        assertFalse(scn.LSHasCardChoiceAvailable(entrance));
    }
}
