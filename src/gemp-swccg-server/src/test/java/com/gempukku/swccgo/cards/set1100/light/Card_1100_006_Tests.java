package com.gempukku.swccgo.cards.set1100.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1100_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "1100_6");
                    put("dodonna", "1_10");
                    put("alien", "1_20");
                    put("mysite", "7_128");
                }},
                new HashMap<>() {{
                    put("forest", "7_284");
                    put("desert", "7_281");
                    put("unique", "1_291");
                    put("planet", "1_282");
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
    public void OuneeTaStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Ounee Ta", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void OuneeTaPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    private VirtualTableScenario onYourDeployPhase(boolean withShield, String siteKey, String cardKey, int force) {
        var scn = GetScenario();
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        }
        scn.MoveLocationToTable(scn.GetDSCard("planet"));
        scn.MoveLocationToTable(siteKey.equals("mysite") ? scn.GetLSCard(siteKey) : scn.GetDSCard(siteKey));
        scn.MoveCardsToLSHand(scn.GetLSCard(cardKey));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void OuneeTaYourRebelDeploysForTwoLessToOpponentsGenericSiteOnly() {
        var scn = onYourDeployPhase(true, "forest", "dodonna", 1);
        var dodonna = scn.GetLSCard("dodonna");
        assertTrue(scn.LSDeployAvailable(dodonna));
        scn.LSDeployCard(dodonna);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("forest")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetDSCard("forest"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("forest"), dodonna);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void OuneeTaRebelDeploysAtFullCostWithoutTheShield() {
        var scn = onYourDeployPhase(false, "forest", "dodonna", 2);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("dodonna")));
    }

    @Test
    public void OuneeTaRebelIsNotCheaperToYourOwnGenericSite() {
        var scn = onYourDeployPhase(true, "mysite", "dodonna", 2);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("dodonna")));
    }

    @Test
    public void OuneeTaRebelIsNotCheaperToOpponentsUniqueSite() {
        var scn = onYourDeployPhase(true, "unique", "dodonna", 2);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("dodonna")));
    }

    @Test
    public void OuneeTaAlienIsNotCheaper() {
        var scn = onYourDeployPhase(true, "forest", "alien", 1);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("alien")));
    }

    /** How much Force the player whose turn it is may activate. */
    private int forceGeneration(boolean lightSide, boolean withShield, String... sites) {
        var scn = GetScenario();
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        }
        scn.MoveLocationToTable(scn.GetDSCard("planet"));
        for (String site : sites) {
            scn.MoveLocationToTable(site.equals("mysite") ? scn.GetLSCard(site) : scn.GetDSCard(site));
        }
        if (lightSide) {
            scn.SkipToLSTurn();
            return scn.LSActivateMaxForceAndPass();
        }
        scn.SkipToDSTurn();
        scn.SkipToNextTurn();
        scn.SkipToDSTurn();
        return scn.DSActivateMaxForceAndPass();
    }

    @Test
    public void OuneeTaYourForceGenerationIsOneHigherAtEachOpponentsGenericSite() {
        //test1: one such site
        assertEquals(forceGeneration(true, false, "forest") + 1, forceGeneration(true, true, "forest"));
        //test2: two such sites
        assertEquals(forceGeneration(true, false, "forest", "desert") + 2, forceGeneration(true, true, "forest", "desert"));
        //test3: only your generic site and opponent's unique site
        assertEquals(forceGeneration(true, false, "mysite", "unique"), forceGeneration(true, true, "mysite", "unique"));
    }

    @Test
    public void OuneeTaDoesNotRaiseOpponentsForceGeneration() {
        assertEquals(forceGeneration(false, false, "forest"), forceGeneration(false, true, "forest"));
    }
}
