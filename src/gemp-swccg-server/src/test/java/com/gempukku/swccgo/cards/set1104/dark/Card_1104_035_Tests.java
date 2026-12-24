package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1104_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("atgar", "3_72");
                    put("golan", "3_75");
                    put("sense", "1_109");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("debris", "1104_35");
                    put("crash", "3_120");
                    put("malfunction", "3_114");
                    put("other", "1_227");
                    put("walker", "3_155");
                    put("empty", "3_157");
                    put("ridge", "3_149");
                    put("plains", "3_148");
                    put("corridor", "3_146");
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
    public void DebrisZoneStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("debris").getBlueprint();

        assertEquals("Debris Zone", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DebrisZoneTakesCrashLandingIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var debris = scn.GetDSCard("debris");
        var crash = scn.GetDSCard("crash");

        scn.StartGame();
        scn.MoveCardsToDSHand(debris);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(crash);

        assertTrue(scn.DSCardPlayAvailable(debris, "Take Crash Landing or Weapon Malfunction into hand"));
        scn.DSPlayCard(debris, "Take Crash Landing or Weapon Malfunction into hand");
        scn.PassAllResponses();
        scn.PassCardAndForceUseResponses();
        scn.DSChooseCard(crash);
        scn.PassAllResponses();
        assertInHand(crash);
        assertInZone(Zone.USED_PILE, debris);
    }

    private VirtualTableScenario Search() {
        var scn = GetScenario();
        var debris = scn.GetDSCard("debris");
        scn.StartGame();
        scn.MoveCardsToDSHand(debris);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("other"), scn.GetDSCard("malfunction"), scn.GetDSCard("crash"));
        scn.DSPlayCard(debris, "into hand");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DebrisZoneTakesWeaponMalfunctionAndNothingElseIntoHand() {
        var scn = Search();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("malfunction"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("malfunction"));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("crash"));
    }

    @Test
    public void DebrisZoneSearchesOnlyOncePerTurn() {
        var scn = Search();
        var debris = scn.GetDSCard("debris");
        scn.DSChooseCard(scn.GetDSCard("crash"));
        scn.PassAllResponses();
        scn.MoveCardsToDSHand(debris);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(debris, "into hand"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(debris, "into hand"));
    }

    private VirtualTableScenario OnHoth(String walker, String artilleryAt) {
        var scn = GetScenario();
        var ridge = scn.GetDSCard("ridge");
        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        var site = artilleryAt.equals("elsewhere") ? scn.GetDSStartingLocation() : scn.GetDSCard(artilleryAt);
        scn.MoveCardsToLocation(ridge, scn.GetDSCard(walker));
        scn.MoveCardsToLocation(site, scn.GetLSCard("atgar"));
        scn.MoveCardsToDSHand(scn.GetDSCard("debris"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void DebrisZoneMakesArtilleryWeaponAtRelatedSiteLostAndCannotBeSensed() {
        var scn = OnHoth("walker", "plains");
        var debris = scn.GetDSCard("debris");
        scn.DSPlayCard(debris, "artillery");
        scn.DSChooseCard(scn.GetLSCard("atgar"));
        assertTrue(scn.LSDecisionAvailable("Optional responses"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("atgar"));
        assertInZone(Zone.USED_PILE, debris);
    }

    @Test
    public void DebrisZoneDoesNotReachArtilleryAtUnrelatedSite() {
        var scn = OnHoth("walker", "elsewhere");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("debris"), "artillery"));
    }

    @Test
    public void DebrisZoneNeedsThatAtAtToBePiloted() {
        var scn = OnHoth("empty", "plains");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("debris"), "artillery"));
    }
}
