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

public class Card_9_144o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("cruiser", "9_79");
                }},
                new HashMap<>() {{
                    put("shaft", "9_144o");
                    put("ds2", "9_142");
                    put("caps", "9_143");
                    put("tie", "1_304");
                    put("roll", "1_270");
                    put("occupation", "7_244");
                    put("kessel", "1_288");
                    put("tatooine", "1_289");
                    put("endor", "8_157");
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
        var sector = scn.GetDSCard("shaft");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("ds2"));
        scn.MoveLocationToTable(sector);
        scn.MoveLocationToTable(scn.GetDSCard("caps"));
        scn.MoveCardsToLocation(sector, starship);
        scn.LSActivateForceCheat(5);
        scn.DSActivateForceCheat(5);
        if (starship.getOwner().equals(scn.LS)) scn.SkipToLSTurn(Phase.MOVE); else scn.SkipToPhase(Phase.MOVE);
        if (starship.getOwner().equals(scn.LS)) scn.PrepareLSDestiny(destiny); else scn.PrepareDSDestiny(destiny);
        if (starship.getOwner().equals(scn.LS)) scn.LSUseCardAction(starship, "Move"); else scn.DSUseCardAction(starship, "Move");
        if (starship.getOwner().equals(scn.LS)) scn.LSChooseCard(scn.GetDSCard("ds2")); else scn.DSChooseCard(scn.GetDSCard("ds2"));
        scn.PassAllResponses();
    }


    @Test
    public void DeathStarIICoolantShaftPrintedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var shaft = scn.GetDSCard("shaft");
        var card = shaft.getBlueprint();
        assertEquals(Title.Coolant_Shaft, card.getTitle());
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
    public void DeathStarIICoolantShaftPrintedDeploysOnlyWithTheDeathStarIISystemOnTable() {
        var scn = GetScenario();
        var shaft = scn.GetDSCard("shaft");
        var ds2 = scn.GetDSCard("ds2");
        var endor = scn.GetDSCard("endor");

        scn.StartGame();
        scn.MoveCardsToDSHand(shaft);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(shaft));
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(ds2);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployLocation(shaft);
        assertInZone(Zone.LOCATIONS, shaft);
    }

    @Test
    public void DeathStarIICoolantShaftPrintedKeepsYourTiesAtDeathStarIIFromTallonRolling() {
        var scn = GetScenario();
        var shaft = scn.GetDSCard("shaft");
        var ds2 = scn.GetDSCard("ds2");
        var endor = scn.GetDSCard("endor");
        var tie = scn.GetDSCard("tie");
        var roll = scn.GetDSCard("roll");
        var kessel = scn.GetDSCard("kessel");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(ds2);
        scn.MoveLocationToTable(shaft);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(ds2, tie, xwing);
        scn.MoveCardsToLocation(kessel, xwing2);
        scn.MoveCardsToDSHand(roll);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(roll));
    }

    @Test
    public void DeathStarIICoolantShaftPrintedDoesNotStopATallonRollElsewhere() {
        var scn = GetScenario();
        var shaft = scn.GetDSCard("shaft");
        var ds2 = scn.GetDSCard("ds2");
        var endor = scn.GetDSCard("endor");
        var tie = scn.GetDSCard("tie");
        var roll = scn.GetDSCard("roll");
        var kessel = scn.GetDSCard("kessel");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(ds2);
        scn.MoveLocationToTable(shaft);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, tie, xwing);
        scn.MoveCardsToDSHand(roll);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(roll));
    }

    @Test
    public void DeathStarIICoolantShaftPrintedCancelsYourOccupationEffect() {
        var scn = GetScenario();
        var shaft = scn.GetDSCard("shaft");
        var ds2 = scn.GetDSCard("ds2");
        var endor = scn.GetDSCard("endor");
        var occupation = scn.GetDSCard("occupation");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(ds2);
        scn.AttachCardsTo(tatooine, occupation);
        scn.MoveCardsToDSHand(shaft);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(tatooine, occupation));
        scn.DSDeployLocation(shaft);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, occupation);
    }

    @Test
    public void DeathStarIICoolantShaftPrintedLosesYourStarshipMovingAwayWithATotalUnderOne() {
        var scn = GetScenario();
        var cruiser = scn.GetLSCard("cruiser");
        moveFromSector(scn, cruiser, 0);
        assertInZone(Zone.LOST_PILE, cruiser);
    }

    @Test
    public void DeathStarIICoolantShaftPrintedSparesYourStarshipMovingAwayWithATotalOfOne() {
        var scn = GetScenario();
        var cruiser = scn.GetLSCard("cruiser");
        var ds2 = scn.GetDSCard("ds2");
        moveFromSector(scn, cruiser, 1);
        assertAtLocation(ds2, cruiser);
    }

    @Test
    public void DeathStarIICoolantShaftPrintedAddsManeuverToTheMovementDestiny() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var ds2 = scn.GetDSCard("ds2");
        moveFromSector(scn, xwing, 0);
        assertAtLocation(ds2, xwing);
    }

    @Test
    public void DeathStarIICoolantShaftPrintedDoesNotEndangerOpponentsStarship() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var ds2 = scn.GetDSCard("ds2");
        moveFromSector(scn, tie, 0);
        assertAtLocation(ds2, tie);
    }
}
