package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** ISB Operations */
public class Card_7_299_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "7_299"); // ISB Operations
                    put("imperialCity", "7_277"); // Coruscant: Imperial City
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("yularen", "1_166"); // Colonel Wullf Yularen
                    put("derdram", "4_98"); // Corporal Derdram
                    put("vandolay", "4_99"); // Corporal Vandolay
                    put("treidum", "2_95"); // Lt. Pol Treidum
                    put("snowOfficer", "3_92"); // Snowtrooper Officer
                    put("northRidge", "3_149"); // Hoth: North Ridge (4th Marker)
                    put("echoCorridor", "3_146"); // Hoth: Echo Corridor
                    put("marketplace", "12_176"); // Tatooine: Marketplace
                    put("mosEisley", "1_295"); // Tatooine: Mos Eisley
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, ObjectiveSetup(),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ISBOperationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("ISB Operations", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.OBJECTIVE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private static StartingSetup ObjectiveSetup() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() { return new HashMap<>(); }

            @Override
            public void Setup(VirtualTableScenario scn) { }
        };
    }

    @Test
    public void EmpiresSinisterAgentsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("card");
        scn.StartGame();
        Flip(scn);
        var card = objective.getBlueprint();

        assertEquals("Empire's Sinister Agents", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(7, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.OBJECTIVE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void Flip(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        scn.MoveCardsToLocation(scn.GetDSCard("marketplace"), scn.GetDSCard("yularen"), scn.GetDSCard("derdram"), scn.GetDSCard("vandolay"), scn.GetDSCard("treidum"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("card").isFlipped());
    }

    @Test
    public void ISBOperationsDeploysACoruscantLocation() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("imperialCity"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        assertFalse(scn.GetDSCard("card").isFlipped());
    }

    @Test
    public void ISBOperationsMakesYourCharactersWithISBOrRebelInLoreISBAgentsAndSpies() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        scn.MoveCardsToLocation(scn.GetDSCard("marketplace"), scn.GetDSCard("yularen"), scn.GetDSCard("derdram"), scn.GetDSCard("tarkin"), scn.GetLSCard("leia"));
        for (var agent : new String[]{"yularen", "derdram"}) {
            assertTrue(scn.HasKeyword(scn.GetDSCard(agent), Keyword.ISB_AGENT));
            assertTrue(scn.HasKeyword(scn.GetDSCard(agent), Keyword.SPY));
        }
        assertFalse(scn.HasKeyword(scn.GetDSCard("tarkin"), Keyword.ISB_AGENT));
        assertFalse(scn.HasKeyword(scn.GetLSCard("leia"), Keyword.ISB_AGENT));
    }

    @Test
    public void ISBOperationsLetsISBAgentsDeployRegardlessOfDeploymentRestrictions() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        scn.MoveCardsToDSHand(scn.GetDSCard("snowOfficer"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("snowOfficer"), scn.GetDSCard("marketplace"));
        assertAtLocation(scn.GetDSCard("marketplace"), scn.GetDSCard("snowOfficer"));
    }

    @Test
    public void ISBOperationsFlipsWithFourISBAgentsOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        scn.MoveCardsToLocation(scn.GetDSCard("marketplace"), scn.GetDSCard("yularen"), scn.GetDSCard("derdram"), scn.GetDSCard("vandolay"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToDSHand(scn.GetDSCard("treidum"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetDSCard("card").isFlipped());
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("treidum"), scn.GetDSCard("marketplace"));
        assertTrue(scn.GetDSCard("card").isFlipped());
    }

    /** Agents control two Hoth sites, or one Hoth site and Marketplace; Tarkin may stand in for one of the agents. */
    private boolean FlipsWhenControlling(boolean bothOnHoth, String second, boolean contested) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        scn.MoveLocationToTable(scn.GetDSCard("northRidge"));
        scn.MoveLocationToTable(scn.GetDSCard("echoCorridor"));
        scn.MoveCardsToLocation(scn.GetDSCard("northRidge"), scn.GetDSCard("yularen"));
        var site = bothOnHoth ? scn.GetDSCard("echoCorridor") : scn.GetDSCard("marketplace");
        scn.MoveCardsToLocation(site, scn.GetDSCard(second));
        if (contested)
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.GetDSCard("card").isFlipped();
    }

    @Test
    public void ISBOperationsFlipsWhenISBAgentsControlTwoRebelBaseLocations() {
        assertTrue(FlipsWhenControlling(true, "derdram", false));
        assertFalse(FlipsWhenControlling(false, "derdram", false));
        assertFalse(FlipsWhenControlling(true, "tarkin", false));
        assertFalse(FlipsWhenControlling(true, "derdram", true));
    }

    @Test
    public void EmpiresSinisterAgentsMayRetrieveOneISBAgentDuringYourDrawPhase() {
        var scn = GetScenario();
        scn.StartGame();
        Flip(scn);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("snowOfficer"), scn.GetDSCard("tarkin"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.DRAW);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Retrieve an ISB Agent");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("snowOfficer"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("snowOfficer"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("tarkin"), scn.GetDSCard("trooper"));
        scn.LSPass();
        assertTrue(scn.AwaitingDSDrawPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    /** The Force drain by this player at Mos Eisley; four agents (or undercover agents) are at Marketplace, and the objective is flipped or not. */
    private int GetForceDrain(boolean darkDrains, boolean atMarketplace, boolean flipped, boolean undercover) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mosEisley"));
        if (flipped)
            Flip(scn);
        else {
            scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
            scn.MoveCardsToLocation(scn.GetDSCard("marketplace"), scn.GetDSCard("yularen"));
        }
        if (undercover) {
            for (var agent : new String[]{"yularen", "derdram", "vandolay", "treidum"})
                scn.MakeCardGoUndercover(scn.GetDSCard(agent));
        }
        var site = scn.GetDSCard(atMarketplace ? "marketplace" : "mosEisley");
        if (!atMarketplace)
            scn.MoveCardsToLocation(site, darkDrains ? scn.GetDSCard("tarkin") : scn.GetLSCard("luke"));
        if (darkDrains) {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSForceDrainAt(site);
        }
        else {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(site);
        }
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void EmpiresSinisterAgentsAddsOneToYourForceDrainsOnlyWhereYourISBAgentIs() {
        assertEquals(1, GetForceDrain(true, true, false, false));
        assertEquals(1 + 1, GetForceDrain(true, true, true, false));
        assertEquals(1, GetForceDrain(true, false, true, false));
    }

    @Test
    public void EmpiresSinisterAgentsOpponentsForceDrainsAreMinusOneAtRelatedLocations() {
        assertEquals(2, GetForceDrain(false, false, false, false));
        assertEquals(2 - 1, GetForceDrain(false, false, true, false));
        assertEquals(2, GetForceDrain(false, false, true, true));
    }

    @Test
    public void EmpiresSinisterAgentsFlipsBackWhenNoISBAgentsAreOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("yularen"), scn.GetDSCard("derdram"), scn.GetDSCard("vandolay"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetDSCard("card").isFlipped());
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("treidum"));
        scn.MoveCardsToLocation(scn.GetDSCard("marketplace"), scn.GetDSCard("tarkin"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.GetDSCard("card").isFlipped());
    }
}
