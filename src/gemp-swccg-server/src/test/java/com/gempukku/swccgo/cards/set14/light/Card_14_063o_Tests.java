package com.gempukku.swccgo.cards.set14.light;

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

/** Booma */
public class Card_14_063o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_63o");
                    put("fambaa", "14_59"); // Fambaa
                    put("gungan", "12_7"); // Gungan Warrior
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("walker", "3_157"); // Blizzard Walker
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void BoomaPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Booma", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetFired(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("fambaa"), scn.GetLSCard("gungan"), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetLSCard("fambaa"), scn.GetLSCard("gungan"));
        scn.AttachCardsTo(scn.GetLSCard("fambaa"), scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void BoomaPrintedMakesOpponentChooseOneCharacterOrVehicleToLoseIfDestinyIsLessThanNumberPresent() {
        var scn = GetFired(2);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetDSCard("walker")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("trooper"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper2"), scn.GetDSCard("walker"));
    }

    @Test
    public void BoomaPrintedMayFireTwiceDuringBattle() {
        var scn = GetFired(3);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetDSCard("walker"));
        scn.DSPass();
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
