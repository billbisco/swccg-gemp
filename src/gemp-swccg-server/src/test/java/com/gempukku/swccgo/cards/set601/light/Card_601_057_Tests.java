package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Run Luke, Run! */
public class Card_601_057_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_57"); // Run Luke Run
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                    put("camp", "1_292"); // Jawa Camp
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void RunLukeRunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Run Luke, Run!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetLukeTargeted(boolean obiOutOfPlay) {
        var scn = GetScenario();
        scn.StartGame();
        if (obiOutOfPlay)
            scn.MoveOutOfPlay(scn.GetLSCard("obi"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        while (!scn.AwaitingLSWeaponsSegmentActions() && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card"))))
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void RunLukeRunUsedCancelsAttemptToTargetRebelWithWeaponIfObiWanOutOfPlay() {
        var scn = GetLukeTargeted(true);
        assertFalse(scn.GetLSCard("luke").isHit());
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("luke").isHit());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
        scn = GetLukeTargeted(false);
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    private VirtualTableScenario GetBattle(boolean obiInBattle, boolean obiInHand) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetDSCard("trooper"));
        if (obiInBattle)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        if (obiInHand)
            scn.MoveCardsToLSHand(scn.GetLSCard("obi"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.DSPass();
        return scn;
    }

    private void PlaceObiWanOutOfPlayAndMoveLukeAway(VirtualTableScenario scn) {
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obi"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("camp"), scn.GetLSCard("luke"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("leia")));
        scn.LSPass();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void RunLukeRunLostPlacesObiWanInBattleOutOfPlaySoOtherCharactersMayMoveAwayForFree() {
        PlaceObiWanOutOfPlayAndMoveLukeAway(GetBattle(true, false));
    }

    @Test
    public void RunLukeRunLostMayPlaceObiWanOutOfPlayFromHand() {
        PlaceObiWanOutOfPlayAndMoveLukeAway(GetBattle(false, true));
    }

    @Test
    public void RunLukeRunLostRequiresObiWanInBattleOrInHand() {
        var scn = GetBattle(false, false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
