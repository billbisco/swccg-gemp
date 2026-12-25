package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Power Harpoon */
public class Card_3_079_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_79"); // Power Harpoon
                    put("speeder", "3_69"); // Snowspeeder
                    put("bantha", "2_76"); // Rogue Bantha
                }},
                new HashMap<>() {{
                    put("walker", "3_157"); // Blizzard Walker
                    put("trooper", "1_194"); // Stormtrooper
                    put("floater", "2_157"); // Mobquet A-1 Deluxe Floater
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PowerHarpoonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Power Harpoon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PowerHarpoonUsesTwoForceToDeployOnCombatVehicleButNotOnCreatureVehicle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"), scn.GetLSCard("bantha"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("bantha")));
        scn.LSChooseCard(scn.GetLSCard("speeder"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("speeder"), scn.GetLSCard("card")));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    /** The Snowspeeder, maneuver 4, fires at the walker in a battle and draws the given destiny. */
    private void FireAtWalker(VirtualTableScenario scn, int destiny) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"), scn.GetDSCard("walker"), scn.GetDSCard("floater"), scn.GetDSCard("trooper"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetLSCard("speeder"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetDSCard("walker"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void PowerHarpoonCrashesWalkerWhenDestinyPlusManeuverIsMoreThanEight() {
        var scn = GetScenario();
        scn.StartGame();
        FireAtWalker(scn, 5);
        assertTrue(scn.GetDSCard("walker").isCrashed());
        assertFalse(scn.GetLSCard("speeder").isCrashed());
    }

    @Test
    public void PowerHarpoonDoesNotCrashWalkerWhenDestinyPlusManeuverIsEight() {
        var scn = GetScenario();
        scn.StartGame();
        FireAtWalker(scn, 4);
        assertFalse(scn.GetDSCard("walker").isCrashed());
        assertFalse(scn.GetLSCard("speeder").isCrashed());
    }

    @Test
    public void PowerHarpoonCrashesOwnVehicleWhenDestinyIsZero() {
        var scn = GetScenario();
        scn.StartGame();
        FireAtWalker(scn, 0);
        assertFalse(scn.GetDSCard("walker").isCrashed());
        assertTrue(scn.GetLSCard("speeder").isCrashed());
    }
}
