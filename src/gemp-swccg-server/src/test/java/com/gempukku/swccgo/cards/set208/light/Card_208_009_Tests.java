package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Major Harter Kalonia */
public class Card_208_009_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "208_9"); // Major Harter Kalonia
                    put("finn", "204_6"); // Finn
                    put("luke", "1_19"); // Luke Skywalker
                    put("threepio", "1_5"); // C-3PO (See-Threepio)
                }},
                new HashMap<>() {{
                    put("walker", "210_38"); // Marquand In Blizzard 6
                    put("cannon", "3_158"); // AT-AT Cannon
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MajorHarterKaloniaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Major Harter Kalonia", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    /** Marquand In Blizzard 6 hits the given character (power and forfeit -2) with an AT-AT Cannon where Kalonia is. */
    private VirtualTableScenario Hit(String target) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard(target), scn.GetDSCard("walker"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("cannon"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard(target).isHit());
        return scn;
    }

    @Test
    public void MajorHarterKaloniaKeepsForfeitOfResistanceCharactersHereFromBeingReduced() {
        var scn = Hit("finn");
        assertEquals(4 - 2, scn.GetPower(scn.GetLSCard("finn")));
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("finn")));
        scn = Hit("luke");
        assertEquals(7 - 2, scn.GetForfeit(scn.GetLSCard("luke")));
    }

    @Test
    public void MajorHarterKaloniaLosesOneForceToPlaceForfeitedHitNonDroidCharacterInUsedPile() {
        var scn = Hit("luke");
        scn.SkipToDamageSegment(false);
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseCard(scn.GetLSCard("luke"));
        PassUntilActionAvailable(scn, scn.LS, scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "in Used Pile");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("luke"));
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void MajorHarterKaloniaDoesNotSaveForfeitedDroid() {
        var scn = Hit("threepio");
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("threepio"));
        while (scn.GetCurrentDecision().getText().contains("ptional responses")) {
            assertFalse(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("threepio"));
    }

    /** Passes optional responses until the player may use the given card. */
    private void PassUntilActionAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        while (!(scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
