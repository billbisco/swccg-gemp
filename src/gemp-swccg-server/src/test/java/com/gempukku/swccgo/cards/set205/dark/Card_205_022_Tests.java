package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Boba Fett's Blaster Rifle */
public class Card_205_022_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "205_22"); // Boba Fett's Blaster Rifle
                    put("boba", "5_91"); // Boba Fett
                    put("maintenance", "13_59"); // Boba Fett, Bounty Hunter
                    put("dengar", "4_100"); // Dengar
                    put("trooper", "1_194"); // Stormtrooper
                    put("palace", "6_162"); // Jabba's Palace: Audience Chamber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BobaFettsBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Boba Fett's Blaster Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_5);
            add(Icon.WEAPON);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    @Test
    public void BobaFettsBlasterRifleDeploysForFreeOnlyOnBountyHunterWithoutMaintenanceIcon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dengar"), scn.GetDSCard("maintenance"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("maintenance"), scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("dengar"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("dengar"), scn.GetDSCard("card")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void BobaFettsBlasterRifleRelocatesBobaFettToJabbasPalaceSiteForTwoForceDuringMovePhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("palace"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"));
        scn.AttachCardsTo(scn.GetDSCard("boba"), scn.GetDSCard("card"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Relocate");
        scn.DSChooseCard(scn.GetDSCard("palace"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("palace"), scn.GetDSCard("boba"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    /** Dengar fires for free at Luke, defense value 4, and draws the given destiny. */
    private void FireAtLuke(VirtualTableScenario scn, int destiny) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dengar"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("dengar"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void BobaFettsBlasterRifleHitsWhenDestinyPlusTwoIsMoreThanDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        FireAtLuke(scn, 3);
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void BobaFettsBlasterRifleMissesWhenDestinyPlusTwoEqualsDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        FireAtLuke(scn, 2);
        assertFalse(scn.GetLSCard("luke").isHit());
    }
}
