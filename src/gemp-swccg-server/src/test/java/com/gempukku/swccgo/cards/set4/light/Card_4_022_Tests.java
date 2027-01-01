package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("encampment", "4_22");
                    put("luke", "1_19");
                    put("teebo", "8_30");
                    put("threepio", "1_5");
                    put("trooper", "1_28");
                    put("rennek", "6_35");
                }},
                new HashMap<>() {{
                    put("landing", "11_92");
                    put("snowtrooper", "3_91");
                    put("bib", "6_98");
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
    public void EncampmentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("encampment").getBlueprint();

        assertEquals("Encampment", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void EncampmentDeploysForTwoForceOnExteriorPlanetSiteWhereYouHaveRebelOrAlien() {
        var scn = GetScenario();
        //test1: exterior planet site with a Rebel
        //test2: not an interior site with a Rebel
        //test3: 2 Force
        var encampment = scn.GetLSCard("encampment");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.MoveCardsToLSHand(encampment);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(encampment);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation())); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation())); //test2
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), encampment));
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test3
    }

    @Test
    public void EncampmentMayDeployWhereYouHaveAlien() {
        var scn = GetScenario();
        var encampment = scn.GetLSCard("encampment");
        var rennek = scn.GetLSCard("rennek");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rennek);
        scn.MoveCardsToLSHand(encampment);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(encampment));
    }

    @Test
    public void EncampmentCannotDeployWhereYouHaveOnlyDroidOrOpponentHasCharacters() {
        var scn = GetScenario();
        var encampment = scn.GetLSCard("encampment");
        var threepio = scn.GetLSCard("threepio");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), threepio, bib);
        scn.MoveCardsToLSHand(encampment);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSDeployAvailable(encampment));
    }

    @Test
    public void EncampmentLetsYouDeployCharacterWithoutPresenceOrForceIcons() {
        var scn = GetScenario();
        //test1: Desert Landing Site has no Light Side icon and no Light Side card but Encampment
        var encampment = scn.GetLSCard("encampment");
        var luke = scn.GetLSCard("luke");
        var landing = scn.GetDSCard("landing");

        scn.StartGame();
        scn.MoveLocationToTable(landing);
        scn.AttachCardsTo(landing, encampment);
        scn.MoveCardsToLSHand(luke);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(0, scn.GetLSIconsOnLocation(landing));
        scn.LSDeployCard(luke);
        assertTrue(scn.LSHasCardChoiceAvailable(landing)); //test1
    }

    @Test
    public void EncampmentCharacterCannotDeployWithoutPresenceOrForceIconsWithoutEncampment() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var landing = scn.GetDSCard("landing");

        scn.StartGame();
        scn.MoveLocationToTable(landing);
        scn.MoveCardsToLSHand(luke);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        assertFalse(scn.LSHasCardChoiceAvailable(landing));
    }

    @Test
    public void EncampmentLetsYouDeployCharacterRegardlessOfLocationDeploymentRestrictions() {
        var scn = GetScenario();
        //test1: Teebo ("Deploys only on Endor") may deploy to this Tatooine site, not to another site
        var encampment = scn.GetLSCard("encampment");
        var teebo = scn.GetLSCard("teebo");

        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), encampment);
        scn.MoveCardsToLSHand(teebo);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(teebo);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation())); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void EncampmentDoesNotHelpOpponentIgnoreLocationDeploymentRestrictions() {
        var scn = GetScenario();
        var encampment = scn.GetLSCard("encampment");
        var snowtrooper = scn.GetDSCard("snowtrooper");

        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), encampment);
        scn.MoveCardsToDSHand(snowtrooper);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(snowtrooper));
    }
}
