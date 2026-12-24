package com.gempukku.swccgo.cards.set1100.dark;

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

public class Card_1100_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("worrt", "6_48");
                    put("center", "221_54");
                    put("mysite", "7_128");
                    put("unique", "4_87");
                }},
                new HashMap<>() {{
                    put("shield", "1100_14");
                    put("rancor", "6_139");
                    put("site", "7_284");
                    put("trooper", "1_194");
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
    public void NoEscapeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("No Escape", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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
    public void NoEscapePlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    /** Your deploy phase, one Force; the named site is on table with or without the named creature present. */
    private VirtualTableScenario yourDeployPhase(boolean withShield, String siteKey, String creatureKey) {
        var scn = GetScenario();
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        }
        var site = scn.GetLSCard(siteKey);
        scn.MoveLocationToTable(scn.GetDSCard("planet"));
        scn.MoveLocationToTable(site);
        if (creatureKey != null) {
            scn.MoveCardsToLocation(site, creatureKey.equals("rancor") ? scn.GetDSCard(creatureKey) : scn.GetLSCard(creatureKey));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    /** Whether your Stormtrooper may choose the site as its deploy target. */
    private boolean mayDeployTo(VirtualTableScenario scn, String siteKey) {
        scn.DSDeployCard(scn.GetDSCard("trooper"));
        return scn.DSHasCardChoiceAvailable(scn.GetLSCard(siteKey));
    }

    @Test
    public void NoEscapeYouMayDeployWithoutPresenceOrForceIconsWhereOpponentsCreatureIsPresent() {
        var scn = yourDeployPhase(true, "center", "worrt");
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("center")));
        assertTrue(mayDeployTo(scn, "center"));
        scn.DSChooseCard(scn.GetLSCard("center"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("center"), scn.GetDSCard("trooper"));
    }

    @Test
    public void NoEscapeYouMayNotDeployThereWithoutTheShield() {
        assertFalse(mayDeployTo(yourDeployPhase(false, "center", "worrt"), "center"));
    }

    @Test
    public void NoEscapeYouMayNotDeployThereWithoutACreature() {
        assertFalse(mayDeployTo(yourDeployPhase(true, "center", null), "center"));
    }

    @Test
    public void NoEscapeYourOwnCreatureDoesNotCount() {
        var scn = yourDeployPhase(true, "center", "rancor");
        assertFalse(mayDeployTo(scn, "center"));
    }

    @Test
    public void NoEscapeOpponentsUniqueSiteDoesNotCount() {
        assertFalse(mayDeployTo(yourDeployPhase(true, "unique", "worrt"), "unique"));
    }

    /** How much Force the player whose turn it is may activate. */
    private int forceGeneration(boolean darkSide, boolean withShield, String siteKey, String creatureKey) {
        var scn = GetScenario();
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        }
        var site = siteKey.equals("site") ? scn.GetDSCard(siteKey) : scn.GetLSCard(siteKey);
        scn.MoveLocationToTable(scn.GetDSCard("planet"));
        scn.MoveLocationToTable(site);
        if (creatureKey != null) {
            scn.MoveCardsToLocation(site, creatureKey.equals("rancor") ? scn.GetDSCard(creatureKey) : scn.GetLSCard(creatureKey));
        }
        scn.SkipToLSTurn();
        if (!darkSide) {
            return scn.LSActivateMaxForceAndPass();
        }
        scn.SkipToDSTurn();
        return scn.DSActivateMaxForceAndPass();
    }

    @Test
    public void NoEscapeYourForceGenerationIsOneHigherWhereOpponentsCreatureIsPresent() {
        assertEquals(forceGeneration(true, false, "mysite", "worrt") + 1, forceGeneration(true, true, "mysite", "worrt"));
    }

    @Test
    public void NoEscapeYourForceGenerationIsUnchangedElsewhere() {
        //test1: no creature
        assertEquals(forceGeneration(true, false, "mysite", null), forceGeneration(true, true, "mysite", null));
        //test2: your own creature
        assertEquals(forceGeneration(true, false, "mysite", "rancor"), forceGeneration(true, true, "mysite", "rancor"));
        //test3: your own generic site
        assertEquals(forceGeneration(true, false, "site", "worrt"), forceGeneration(true, true, "site", "worrt"));
        //test4: opponent's Force generation
        assertEquals(forceGeneration(false, false, "mysite", "worrt"), forceGeneration(false, true, "mysite", "worrt"));
    }
}
