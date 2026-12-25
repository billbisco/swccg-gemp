package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Offworld Jawas */
public class Card_216_040_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "216_40"); // Offworld Jawas
                }},
                new HashMap<>() {{
                    put("khurgee", "2_83"); // Captain Khurgee
                    put("trooper", "1_194"); // Stormtrooper
                    put("rifle", "1_312"); // Blaster Rifle
                    put("tie", "1_303"); // TIE Advanced x1
                    put("avenger", "4_172"); // TIE Avenger
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OffworldJawasStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Offworld Jawas", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCAVENGER);
            add(Keyword.THIEF);
        }});
        assertEquals(Species.JAWA, card.getSpecies());
    }

    @Test
    public void OffworldJawasDrawsOneBattleDestinyIfUnableToOtherwise() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    /** Dark Side fails to find a Scanning Crew, so Light Side verifies its Reserve Deck. */
    private void VerifyReserveDeck(VirtualTableScenario scn, PhysicalCardImpl... inReserveDeck) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("khurgee"));
        for (var card : List.of(scn.GetDSCard("rifle"), scn.GetDSCard("tie"), scn.GetDSCard("avenger")))
            scn.MoveOutOfPlay(card);
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(inReserveDeck);
        scn.DSUseCardAction(scn.GetDSCard("khurgee"), "Take card");
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSPass();
        PassUntilActionAvailable(scn, scn.LS, scn.GetLSCard("card"));
    }

    @Test

    public void OffworldJawasPlacesDeviceWeaponOrUnpilotedStarshipFromVerifiedReserveDeckInLostPileForOneForce() {

        var scn = GetScenario();
        VerifyReserveDeck(scn, scn.GetDSCard("rifle"), scn.GetDSCard("avenger"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Search opponent");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetDSCard("avenger"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("avenger"));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("rifle"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void OffworldJawasMakesOpponentLoseOneForceIfNoneFound() {
        var scn = GetScenario();
        VerifyReserveDeck(scn, scn.GetDSCard("tie"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Search opponent");
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
    }

    /** Passes optional responses until the player may use the given card. */
    private void PassUntilActionAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        while (!(scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
