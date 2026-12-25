package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_143o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("cruiser", "9_79");
                    put("jedi", "1116_32");
                    put("garouf", "2_8");
                    put("pilot", "1_27");
                }},
                new HashMap<>() {{
                    put("caps", "9_143o");
                    put("ds2", "9_142");
                    put("shaft", "9_144");
                    put("core", "9_146");
                    put("endor", "8_157");
                    put("operational", "9_135");
                    put("destroyer", "1_302");
                    put("pilot", "1_179");
                    put("kessel", "1_288");
                    put("tie", "1_304");
                }},
                60, 60,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    private void moveFromSector(VirtualTableScenario scn, PhysicalCardImpl starship, int destiny) {
        var sector = scn.GetDSCard("caps");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("ds2"));
        scn.MoveLocationToTable(sector);
        scn.MoveLocationToTable(scn.GetDSCard("shaft"));
        scn.MoveCardsToLocation(sector, starship);
        scn.LSActivateForceCheat(5);
        scn.DSActivateForceCheat(5);
        if (starship.getOwner().equals(scn.LS)) scn.SkipToLSTurn(Phase.MOVE); else scn.SkipToPhase(Phase.MOVE);
        if (starship.getOwner().equals(scn.LS)) scn.PrepareLSDestiny(destiny); else scn.PrepareDSDestiny(destiny);
        if (starship.getOwner().equals(scn.LS)) scn.LSUseCardAction(starship, "Move"); else scn.DSUseCardAction(starship, "Move");
        if (starship.getOwner().equals(scn.LS)) scn.LSChooseCard(scn.GetDSCard("shaft")); else scn.DSChooseCard(scn.GetDSCard("shaft"));
        scn.PassAllResponses();
    }

    private void battleAt(VirtualTableScenario scn, String where, boolean operational) {
        var site = scn.GetDSCard(where);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("ds2"));
        scn.MoveLocationToTable(scn.GetDSCard("shaft"));
        scn.MoveLocationToTable(scn.GetDSCard("caps"));
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        if (operational) scn.AttachCardsTo(scn.GetDSCard("core"), scn.GetDSCard("operational"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("destroyer"), scn.GetLSCard("cruiser"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
    }


    @Test
    public void DeathStarIICapacitorsPrintedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var caps = scn.GetDSCard("caps");
        var card = caps.getBlueprint();
        assertEquals(Title.Capacitors, card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(CardSubtype.SECTOR, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.MOBILE);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void DeathStarIICapacitorsPrintedDeploysOnlyWithCoolantShaftOnTable() {
        var scn = GetScenario();
        var caps = scn.GetDSCard("caps");
        var shaft = scn.GetDSCard("shaft");
        var ds2 = scn.GetDSCard("ds2");
        var endor = scn.GetDSCard("endor");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(ds2);
        scn.MoveCardsToDSHand(caps);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(caps));
        scn.MoveLocationToTable(shaft);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployLocation(caps);
        assertInZone(Zone.LOCATIONS, caps);
    }

    @Test
    public void DeathStarIICapacitorsPrintedMayAddOneBattleDestinyAtTheDeathStarIISystemWhileOperational() {
        var scn = GetScenario();
        var caps = scn.GetDSCard("caps");
        battleAt(scn, "ds2", true);
        int destinies = scn.GetDSBattleDestinyCount();
        scn.DSUseCardAction(caps, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetDSBattleDestinyCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(caps, "Add one battle destiny"));
    }

    @Test
    public void DeathStarIICapacitorsPrintedMayAddOneBattleDestinyAtTheSystemDeathStarIIOrbits() {
        var scn = GetScenario();
        var caps = scn.GetDSCard("caps");
        battleAt(scn, "endor", true);
        assertTrue(scn.DSCardActionAvailable(caps, "Add one battle destiny"));
    }

    @Test
    public void DeathStarIICapacitorsPrintedAddsNoBattleDestinyAtAnotherSystem() {
        var scn = GetScenario();
        var caps = scn.GetDSCard("caps");
        battleAt(scn, "kessel", true);
        assertFalse(scn.DSCardActionAvailable(caps, "Add one battle destiny"));
    }

    @Test
    public void DeathStarIICapacitorsPrintedAddsNoBattleDestinyWithoutThatThingsOperational() {
        var scn = GetScenario();
        var caps = scn.GetDSCard("caps");
        battleAt(scn, "endor", false);
        assertFalse(scn.DSCardActionAvailable(caps, "Add one battle destiny"));
    }

    @Test
    public void DeathStarIICapacitorsPrintedLosesYourStarshipMovingAwayWithATotalUnderTwo() {
        var scn = GetScenario();
        var jedi = scn.GetLSCard("jedi");
        var garouf = scn.GetLSCard("garouf");
        scn.BoardAsPilot(jedi, garouf); //maneuver = pilot's ability of 1
        moveFromSector(scn, jedi, 0);
        scn.LSChooseCard(jedi);
        assertInZone(Zone.LOST_PILE, jedi);
    }

    @Test
    public void DeathStarIICapacitorsPrintedSparesYourStarshipMovingAwayWithATotalOfTwo() {
        var scn = GetScenario();
        var jedi = scn.GetLSCard("jedi");
        var pilot = scn.GetLSCard("pilot");
        var shaft = scn.GetDSCard("shaft");
        scn.BoardAsPilot(jedi, pilot); //maneuver = pilot's ability of 2
        moveFromSector(scn, jedi, 0);
        assertAtLocation(shaft, jedi);
    }

    @Test
    public void DeathStarIICapacitorsPrintedAddsManeuverToTheMovementDestiny() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var shaft = scn.GetDSCard("shaft");
        moveFromSector(scn, xwing, 0);
        assertAtLocation(shaft, xwing);
    }

    @Test
    public void DeathStarIICapacitorsPrintedDoesNotEndangerOpponentsStarship() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var shaft = scn.GetDSCard("shaft");
        moveFromSector(scn, tie, 0);
        assertAtLocation(shaft, tie);
    }
}
