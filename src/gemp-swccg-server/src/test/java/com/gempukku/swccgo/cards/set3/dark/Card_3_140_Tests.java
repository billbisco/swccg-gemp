package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Walker Barrage */
public class Card_3_140_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("golan", "3_75"); // Golan Laser Battery
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "3_140"); // Walker Barrage
                    put("walker", "8_170"); // Tempest 1
                    put("atst", "8_171"); // Tempest Scout
                    put("empty", "3_157"); // Blizzard Walker
                    put("perimeter", "3_144"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("plains", "208_49"); // Hoth: Ice Plains (5th Marker)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WalkerBarrageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Walker Barrage", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Your vehicle is at the 3rd marker, the Golan Laser Battery and Leia are at the given site, and Luke is elsewhere. */
    private VirtualTableScenario GetControlPhase(String vehicle, String batterySite) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("perimeter"), scn.GetDSCard("plains")));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard(vehicle));
        var site = batterySite.equals("marketplace") ? scn.GetDSStartingLocation() : scn.GetDSCard(batterySite);
        scn.MoveCardsToLocation(site, scn.GetLSCard("golan"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private VirtualTableScenario GetPlayed(String batterySite, int destiny) {
        var scn = GetControlPhase("walker", batterySite);
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("golan")));
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("walker"));
        scn.DSChooseCard(scn.GetLSCard("golan"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void WalkerBarrageMakesArtilleryWeaponLostWhenDestinyPlusOneExceedsForfeit() {
        var scn = GetPlayed("perimeter", 3);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("golan"));
        assertAtLocation(scn.GetDSCard("perimeter"), scn.GetLSCard("leia"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void WalkerBarrageDoesNothingWhenDestinyPlusOneEqualsForfeit() {
        var scn = GetPlayed("perimeter", 2);
        assertAtLocation(scn.GetDSCard("perimeter"), scn.GetLSCard("golan"), scn.GetLSCard("leia"));
    }

    @Test
    public void WalkerBarrageTargetsArtilleryWeaponAtAdjacentSite() {
        var scn = GetPlayed("plains", 5);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("golan"));
        assertAtLocation(scn.GetDSCard("plains"), scn.GetLSCard("leia"));
    }

    @Test
    public void WalkerBarrageAlsoMakesOneCharacterAtSameSiteAsTargetLostWhenDestinyPlusOneExceedsSix() {
        var scn = GetPlayed("plains", 6);
        scn.DSChooseCard(scn.GetLSCard("golan"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("golan"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("leia"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
    }

    @Test
    public void WalkerBarrageMakesTheCharacterLostEvenIfTheWeaponIsNot() {
        var scn = GetControlPhase("walker", "plains");
        // destiny 6 + 1 is not more than a forfeit of 8, but is more than 6
        scn.ApplyAdHocModifier(new ForfeitModifier(scn.GetLSCard("golan"), scn.GetLSCard("golan"), 5));
        assertEquals(8, scn.GetForfeit(scn.GetLSCard("golan")));
        scn.PrepareDSDestiny(6);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("walker"));
        scn.DSChooseCard(scn.GetLSCard("golan"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("plains"), scn.GetLSCard("golan"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("leia"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
    }

    private boolean MayBePlayed(String vehicle, String batterySite) {
        var scn = GetControlPhase(vehicle, batterySite);
        return scn.DSCardPlayAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void WalkerBarrageRequiresPilotedAtAtAndArtilleryWeaponAtSameOrAdjacentSite() {
        assertTrue(MayBePlayed("walker", "perimeter"));
        assertFalse(MayBePlayed("atst", "perimeter"));
        assertFalse(MayBePlayed("empty", "perimeter"));
        assertFalse(MayBePlayed("walker", "marketplace"));
    }

    @Test
    public void WalkerBarrageMayNotTargetCharacterWeapon() {
        var scn = GetControlPhase("walker", "marketplace");
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
