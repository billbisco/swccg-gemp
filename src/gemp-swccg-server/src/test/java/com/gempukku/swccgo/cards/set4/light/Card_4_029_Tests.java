package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

/** Obi-Wan's Apparition */
public class Card_4_029_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_29"); // Obi-Wan's Apparition
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("lars", "1_294"); // Tatooine: Lars' Moisture Farm
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("vader", "1_168"); // Darth Vader
                    put("system", "1_289"); // Tatooine
                    put("city", "7_277"); // Coruscant: Imperial City
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("8_164"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ObiWansApparitionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Obi-Wan's Apparition", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void ObiWansApparitionUsesFourForceToDeployWhenOpponentGeneratesAtLeastThreeMoreForce() {
        var scn = GetDeployScenario(true);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("system")));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetLSCard("card")));
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    /** The opponent generates at least 3 Force more than you, or only 2 more. */
    private VirtualTableScenario GetDeployScenario(boolean threeMore) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        if (threeMore)
            scn.MoveLocationToTable(scn.GetDSCard("city")); // 1 Dark Side icon
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(threeMore ? 3 : 2, scn.gameState().getPlayersTotalForceGeneration(scn.DS) - scn.gameState().getPlayersTotalForceGeneration(scn.LS), VirtualTableScenario.epsilon);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void ObiWansApparitionMayNotDeployWhenOpponentGeneratesOnlyTwoMoreForce() {
        var scn = GetDeployScenario(false);
        assertTrue(scn.GetLSForcePileCount() >= 4);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    /**
     * What a player activates. Jawa Camp, Lars' Moisture Farm and Mos Eisley are next to each other in this order. The
     * Apparition, if wanted, is at Mos Eisley; Obi-Wan, if wanted, is at Endor: Forest Clearing.
     */
    private int GetForceActivated(boolean dark, boolean withEffect, boolean withObiWan, String presenceAt) {
        var scn = GetScenario();
        var eisley = scn.GetDSCard("eisley");
        var lars = scn.GetDSCard("lars");
        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveLocationToTable(lars);
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        assertTrue(scn.IsAdjacentTo(eisley, lars));
        assertFalse(scn.IsAdjacentTo(eisley, scn.GetDSCard("camp")));
        if (withEffect)
            scn.AttachCardsTo(eisley, scn.GetLSCard("card"));
        if (withObiWan)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"));
        if (presenceAt != null)
            scn.MoveCardsToLocation(scn.GetDSCard(presenceAt), dark ? scn.GetDSCard("vader") : scn.GetLSCard("han"));
        if (dark) {
            scn.SkipToDSTurn(Phase.ACTIVATE);
            return scn.DSActivateMaxForceAndPass();
        }
        scn.SkipToLSTurn(Phase.ACTIVATE);
        return scn.LSActivateMaxForceAndPass();
    }

    @Test
    public void ObiWansApparitionOpponentActivatesForceAtItsSiteAndAdjacentSitesOnlyWithPresence() {
        // Dark Side icons: Mos Eisley 2, Lars' Moisture Farm 1
        int all = GetForceActivated(true, false, false, null);
        assertEquals(all - 2 - 1, GetForceActivated(true, true, false, null));
        assertEquals(all - 1, GetForceActivated(true, true, false, "eisley"));
        assertEquals(all - 2, GetForceActivated(true, true, false, "lars"));
    }

    @Test
    public void ObiWansApparitionYouAlsoActivateForceThereOnlyWithPresence() {
        // Light Side icons: Mos Eisley 1, Lars' Moisture Farm 1
        int all = GetForceActivated(false, false, false, null);
        assertEquals(all - 1 - 1, GetForceActivated(false, true, false, null));
        assertEquals(all - 1, GetForceActivated(false, true, false, "eisley"));
    }

    @Test
    public void ObiWansApparitionAppliesToSameSiteAsObiWan() {
        // Endor: Forest Clearing has 2 Dark Side icons; Obi-Wan himself is your presence there
        assertEquals(GetForceActivated(true, true, false, null) - 2, GetForceActivated(true, true, true, null));
        assertEquals(GetForceActivated(false, true, false, null), GetForceActivated(false, true, true, null));
    }
}
