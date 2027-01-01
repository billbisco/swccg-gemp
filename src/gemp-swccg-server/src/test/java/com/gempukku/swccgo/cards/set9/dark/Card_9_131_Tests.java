package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

/** Royal Escort */
public class Card_9_131_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "9_131"); // Royal Escort
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("trooper3", "1_194"); // Stormtrooper
                    put("sergeant", "8_114"); // Sergeant Tarl
                    put("motti", "1_164"); // Admiral Motti
                    put("scout", "8_92"); // Biker Scout Trooper
                    put("bike", "8_169"); // Speeder Bike
                    put("forest", "8_161"); // Endor: Dark Forest
                    put("bay", "9_145"); // Death Star II: Docking Bay
                    put("deathstar", "9_142"); // Death Star II
                    put("endor", "8_157"); // Endor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RoyalEscortStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Royal Escort", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RoyalEscortDeploysOnTableForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void RoyalEscortAddsOneToForfeitOfYourNonUniqueTroopersOnEndorOrDeathStarII() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.GetDSCard("deathstar").setSystemOrbited("Endor");
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("trooper"), scn.GetDSCard("motti"), scn.GetDSCard("sergeant"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper3"));
        assertEquals(2 + 1, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertEquals(2 + 1, scn.GetForfeit(scn.GetDSCard("trooper2")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper3")));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("motti")));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("sergeant")));
    }

    /** Leia fires a blaster with destiny 4 at your scout, who is on a speeder bike of maneuver 5 (or on foot). */
    private VirtualTableScenario GetScoutTargeted(boolean aboardBike) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("motti"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("blaster"));
        if (aboardBike) {
            scn.MoveCardsToLocation(site, scn.GetDSCard("bike"));
            scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
            assertEquals(5, scn.GetDefense(scn.GetDSCard("bike")));
        }
        else {
            scn.MoveCardsToLocation(site, scn.GetDSCard("scout"));
        }
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("scout"));
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void RoyalEscortMayUseDefenseValueOfPilotedVehicleForTargetedCharacterAboard() {
        var scn = GetScoutTargeted(true);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("scout"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("scout").isHit());
        assertEquals(1, scn.GetDefense(scn.GetDSCard("scout")));
    }

    @Test
    public void RoyalEscortMayBeDeclined() {
        var scn = GetScoutTargeted(true);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("scout").isHit());
    }

    @Test
    public void RoyalEscortDoesNotHelpCharacterWhoIsNotAboardVehicle() {
        var scn = GetScoutTargeted(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
