package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextOnSideOfLocationModifier;
import com.gempukku.swccgo.logic.modifiers.CommuningModifier;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * Locations whose text moved to the other side (or was coded on the other side): each sentence stops when the side it is
 * printed on has its game text canceled, and goes on when only the other side's text is canceled.
 */
public class LocationTextSideTests extends ModernTextStateSupport {
    /** Dark Side to move in their control phase with Vader alone at the drain site; one side's text of the location is canceled. */
    private static VirtualTableScenario darkControl(String location, String canceledSide, String... light) {
        var entries = new String[light.length + 1];
        System.arraycopy(light, 0, entries, 0, light.length);
        entries[light.length] = "site=" + location;
        var scn = table(cards(entries), cards("vader=1_168", "broken=4_118"));
        var site = scn.GetLSCard("site");
        scn.MoveLocationToTable(site);
        if (canceledSide != null) {
            scn.ApplyAdHocModifier(new CancelsGameTextOnSideOfLocationModifier(site, site, canceledSide));
        }
        return scn;
    }

    /** "No Force drains here" while this Jedi is 'communing' is Light Side text. */
    private static void noForceDrainsWhileCommuning(String location, String jedi) {
        for (String canceled : new String[] {null, DS, LS}) {
            var scn = darkControl(location, canceled, "jedi=" + jedi);
            scn.StackCardsOn(scn.GetLSStartingLocation(), scn.GetLSCard("jedi"));
            scn.ApplyAdHocModifier(new CommuningModifier(scn.GetLSCard("jedi"), scn.GetLSCard("jedi")));
            drains(scn, scn.GetLSCard("site"), LS.equals(canceled));
        }
    }

    private static void drains(VirtualTableScenario scn, PhysicalCardImpl site, boolean expected) {
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        stepTo(scn, DS, Phase.CONTROL);
        assertEquals(expected, scn.DSForceDrainAvailable(site));
    }

    @Test
    public void JediTempleMeditationRoomNoForceDrainsIsLightSideText() { noForceDrainsWhileCommuning("216_25", "11_10"); }

    @Test
    public void ObiWansHutNoForceDrainsIsLightSideText() { noForceDrainsWhileCommuning("216_43", "1_21"); }

    @Test
    public void ChewiesHutNoForceDrainsIsLightSideText() {
        for (String canceled : new String[] {null, DS, LS}) {
            var scn = darkControl("226_17", canceled, "homestead=216_46");
            scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard("homestead"));
            drains(scn, scn.GetLSCard("site"), LS.equals(canceled));
        }
    }

    @Test
    public void CoruscantJediTempleStopsForceDrainsAtJediCouncilChamberAsLightSideText() {
        for (String canceled : new String[] {null, DS, LS}) {
            var scn = darkControl("219_31", canceled, "obi=1_21", "chamber=12_76");
            var chamber = scn.GetLSCard("chamber");
            scn.MoveLocationToTable(chamber);
            scn.MoveCardsToLocation(scn.GetLSCard("site"), scn.GetLSCard("obi"));
            drains(scn, chamber, LS.equals(canceled));
            if (LS.equals(canceled)) {
                int lost = scn.GetLSLostPileCount();
                scn.DSForceDrainAt(chamber);
                stepUntil(scn, () -> !scn.IsActiveForceDrain());
                assertNotEquals(lost, scn.GetLSLostPileCount());
            }
        }
    }

    @Test
    public void YodasHutCancelsBrokenConcentrationAsLightSideText() {
        for (String canceled : new String[] {null, DS, LS}) {
            var scn = darkControl("216_26", canceled, "yoda=4_2");
            scn.MoveCardsToLocation(scn.GetLSCard("site"), scn.GetLSCard("yoda"));
            stepTo(scn, DS, Phase.CONTROL);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("broken"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertEquals(LS.equals(canceled), scn.GetDSCard("broken").getZone() != Zone.LOST_PILE && scn.GetDSCard("broken").getZone() != Zone.TOP_OF_LOST_PILE);
        }
    }

    @Test
    public void CloneBirthingCenterFettsMoveForFreeIsDarkSideText() {
        for (String canceled : new String[] {null, DS, LS}) {
            var scn = table(cards("site=211_42", "other=211_41"), cards("boba=5_91"));
            var site = scn.GetLSCard("site");
            var other = scn.GetLSCard("other");
            scn.MoveLocationToTable(site);
            scn.MoveLocationToTable(other);
            scn.MoveCardsToLocation(site, scn.GetDSCard("boba"));
            if (canceled != null) scn.ApplyAdHocModifier(new CancelsGameTextOnSideOfLocationModifier(site, site, canceled));
            stepTo(scn, DS, Phase.MOVE);
            assertEquals(DS.equals(canceled) ? 1 : 0, querying(scn).getMoveUsingLandspeedCost(scn.gameState(), scn.GetDSCard("boba"), site, other, false, 0), E);
        }
    }

    @Test
    public void ChasmWalkwayRelocatesInsteadOfHitFromEitherSidesText() {
        for (String walkway : new String[] {"5_79", "5_167"}) {
            for (String canceled : new String[] {null, DS, LS}) {
                boolean light = walkway.equals("5_79");
                // each player's default starting location, except that Dark Side starts at its own Chasm Walkway in the second round
                var scn = table(cards("luke=1_19", "saber=1_155", "vane=5_30"), cards("trooper=1_194"),
                        light ? StartingSetup.DefaultLSGroundLocation : StartingSetup.DefaultLSSpaceSystem,
                        light ? StartingSetup.DefaultDSGroundLocation : StartingSetup.DSStartingLocation(walkway),
                        StartingSetup.NoLSShields, StartingSetup.NoDSShields);
                var site = light ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
                var trooper = scn.GetDSCard("trooper");
                scn.MoveCardsToLSSideOfTable(scn.GetLSCard("vane"));
                scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), trooper);
                scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
                if (canceled != null) scn.ApplyAdHocModifier(new CancelsGameTextOnSideOfLocationModifier(site, site, canceled));
                stepTo(scn, LS, Phase.BATTLE);
                scn.EnsureLSForcePile(4);
                scn.LSInitiateBattle(site);
                passUntil(scn, LS, scn.GetLSCard("saber"), "Fire");
                scn.PrepareLSDestiny(6);
                scn.PrepareLSDestiny(6);
                use(scn, LS, scn.GetLSCard("saber"), "Fire");
                pick(scn, LS, trooper);
                stepUntil(scn, () -> trooper.isHit() || trooper.getStackedOn() == scn.GetLSCard("vane"));
                assertFalse(trooper.isHit());
                assertTrue(trooper.getStackedOn() == scn.GetLSCard("vane"));
            }
        }
    }
}
