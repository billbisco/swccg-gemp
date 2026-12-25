package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_3_131_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("awing", "9_62");
                    put("transport", "3_39");
                    put("medium", "3_65");
                    put("escape", "1_88");
                    put("tatooine", "1_127");
                    put("hoth", "3_55");
                    put("bay", "3_59");
                    put("kessel", "1_126");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("card", "3_131");
                    put("isd", "1_302");
                    put("beam", "2_115");
                }},
                60, 60,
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
    public void OurFirstCatchOfTheDayStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Our First Catch Of The Day", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
    }

    private void tractorBeam(VirtualTableScenario scn, int destiny) {
        var kessel = scn.GetLSCard("kessel");
        var isd = scn.GetDSCard("isd");
        var xwing = scn.GetLSCard("xwing");
        var beam = scn.GetDSCard("beam");
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, isd, xwing);
        scn.AttachCardsTo(isd, beam);
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(kessel);
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PrepareDSDestiny(destiny);
        scn.PassDamageSegmentActions();
    }

    @Test
    public void OurFirstCatchOfTheDayTractorBeamMissesOnTheSameDestinyWithoutIt() {
        var scn = GetScenario();
        var beam = scn.GetDSCard("beam");
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");

        tractorBeam(scn, 3);
        scn.DSUseCardAction(beam);
        for (int i = 0; i < 20 && !scn.AwaitingLSBattlePhaseActions(); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        assertFalse(xwing.isCapturedStarship());
        assertAtLocation(kessel, xwing);
    }

    @Test
    public void OurFirstCatchOfTheDayCancelsHyperEscapeBeingPlayed() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var tatooine = scn.GetLSCard("tatooine");
        var isd = scn.GetDSCard("isd");
        var xwing = scn.GetLSCard("xwing");
        var card = scn.GetDSCard("card");
        var escape = scn.GetLSCard("escape");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(kessel, isd, xwing);
        scn.MoveCardsToDSHand(card);
        scn.MoveCardsToLSHand(escape);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(kessel);
        scn.DSPass();
        scn.LSPlayCard(escape);
        scn.DSPlayCard(card, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, escape);
        assertAtLocation(kessel, xwing);
    }

    private void playFirstTransport(VirtualTableScenario scn) {
        var hoth = scn.GetLSCard("hoth");
        var tatooine = scn.GetLSCard("tatooine");
        var bay = scn.GetLSCard("bay");
        var medium = scn.GetLSCard("medium");
        var card = scn.GetDSCard("card");
        var transport = scn.GetLSCard("transport");
        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, medium);
        scn.MoveCardsToDSHand(card);
        scn.MoveCardsToLSHand(transport);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(transport);
        scn.LSChooseCard(tatooine);
        scn.LSChooseCard(medium);
    }

    @Test
    public void OurFirstCatchOfTheDayCancelsTheFirstTransportIsAwayBeingPlayed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var transport = scn.GetLSCard("transport");

        playFirstTransport(scn);
        scn.DSPlayCard(card, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, transport);
    }

    @Test
    public void OurFirstCatchOfTheDayCancelsTheFirstTransportIsAwayOnTable() {
        var scn = GetScenario();
        var tatooine = scn.GetLSCard("tatooine");
        var transport = scn.GetLSCard("transport");
        var card = scn.GetDSCard("card");

        playFirstTransport(scn);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tatooine, transport));
        scn.DSPlayCard(card, "Cancel");
        scn.DSChooseCard(transport);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, transport);
        assertInZone(Zone.USED_PILE, card);
    }

    @Test
    public void OurFirstCatchOfTheDayAddsTwoToATractorBeamDestinyDraw() {
        var scn = GetScenario();
        var beam = scn.GetDSCard("beam");
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");

        tractorBeam(scn, 3);
        scn.DSUseCardAction(beam);
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("tractor beam destiny")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(card, "Add 2 to tractor beam destiny");
        for (int i = 0; i < 20 && !scn.AwaitingLSBattlePhaseActions(); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        assertInZone(Zone.USED_PILE, card);
        assertEquals(scn.DS, xwing.getZoneOwner()); //captured with nobody aboard, so stolen
    }
}
