package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_211_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("coruscantBay", "12_74"); // Coruscant: Docking Bay
                }},
                new HashMap<>() {{
                    put("handBay", "211_21");
                    put("presenceDroid", "12_118"); // Security Battle Droid ([Presence])
                    put("plainDroid", "1_175"); // EG-6
                    put("trooper", "1_194");
                    put("emperor", "9_109"); // Emperor Palpatine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void InvisibleHandDockingBayStatsAreCorrect() {
        /**
         * Title: Invisible Hand: Docking Bay
         * Side: Dark
         * Type: Location
         * Subtype: SITE
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Dark Force, Light Force, Interior Site, Exterior Site, Mobile, Starship Site, Scomp Link, Episode I, Virtual Set 11
         * Keywords: Docking Bay
         * Set: Virtual Set 11
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("handBay").getBlueprint();

        assertEquals("Invisible Hand: Docking Bay", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("handBay")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("handBay")));
        assertEquals("Your docking bay transit from here requires 1 Force (free if your [Presence] droid present).", card.getLocationDarkSideGameText());
        assertEquals("Your docking bay transit from here requires 3 Force (free if Palpatine present).", card.getLocationLightSideGameText());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.STARSHIP_SITE);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("handBay"));
        scn.MoveLocationToTable(scn.GetLSCard("coruscantBay"));
        scn.MoveCardsToLocation(scn.GetDSCard("handBay"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        return scn;
    }

    private int DarkSidePaysWith(String companion) {
        var scn = Table();
        if (companion != null) scn.MoveCardsToLocation(scn.GetDSCard("handBay"), scn.GetDSCard(companion));
        return DSTransitCost(scn, scn.GetDSCard("handBay"), scn.GetLSCard("coruscantBay"), scn.GetDSCard("trooper"));
    }

    private int LightSidePaysWith(String companion) {
        var scn = Table();
        if (companion != null) scn.MoveCardsToLocation(scn.GetDSCard("handBay"), scn.GetDSCard(companion));
        return LSTransitCost(scn, scn.GetDSCard("handBay"), scn.GetLSCard("coruscantBay"), scn.GetLSCard("rebel"));
    }

    @Test
    public void InvisibleHandDockingBayDarkSideTransitFromHereRequiresOneForce() {
        assertEquals(1, DarkSidePaysWith(null));
    }

    @Test
    public void InvisibleHandDockingBayDarkSideTransitFromHereIsFreeOnlyIfPresenceDroidPresent() {
        //test1: a [Presence] droid; test2: a droid without [Presence]; test3: Palpatine is for the Light Side only
        assertEquals(0, DarkSidePaysWith("presenceDroid")); //test1
        assertEquals(1, DarkSidePaysWith("plainDroid")); //test2
        assertEquals(1, DarkSidePaysWith("emperor")); //test3
    }

    @Test
    public void InvisibleHandDockingBayDarkSideTransitIsNotFreeIfPresenceDroidElsewhere() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("coruscantBay"), scn.GetDSCard("presenceDroid"));
        assertEquals(1, DSTransitCost(scn, scn.GetDSCard("handBay"), scn.GetLSCard("coruscantBay"), scn.GetDSCard("trooper")));
    }

    @Test
    public void InvisibleHandDockingBayLightSideTransitFromHereRequiresThreeForce() {
        assertEquals(3, LightSidePaysWith(null));
    }

    @Test
    public void InvisibleHandDockingBayLightSideTransitFromHereIsFreeOnlyIfPalpatinePresent() {
        //test1: Palpatine; test2: a [Presence] droid is for the Dark Side only
        assertEquals(0, LightSidePaysWith("emperor")); //test1
        assertEquals(3, LightSidePaysWith("presenceDroid")); //test2
    }

    @Test
    public void InvisibleHandDockingBayDoesNotChangeTransitToHere() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("coruscantBay"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        assertEquals(1, LSTransitCost(scn, scn.GetLSCard("coruscantBay"), scn.GetDSCard("handBay"), scn.GetLSCard("rebel")));
    }

    private int DSTransitCost(VirtualTableScenario scn, PhysicalCardImpl from, PhysicalCardImpl to, PhysicalCardImpl mover) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(from, "Docking bay transit");
        scn.DSChooseCard(to);
        scn.DSChooseCard(mover);
        scn.PassAllResponses();
        assertAtLocation(to, mover);
        return force - scn.GetDSForcePileCount();
    }

    private int LSTransitCost(VirtualTableScenario scn, PhysicalCardImpl from, PhysicalCardImpl to, PhysicalCardImpl mover) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(from, "Docking bay transit");
        scn.LSChooseCard(to);
        scn.LSChooseCard(mover);
        scn.PassAllResponses();
        assertAtLocation(to, mover);
        return force - scn.GetLSForcePileCount();
    }
}
