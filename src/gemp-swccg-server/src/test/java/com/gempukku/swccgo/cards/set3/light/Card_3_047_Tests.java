package com.gempukku.swccgo.cards.set3.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** One More Pass */
public class Card_3_047_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_47"); // One More Pass
                    put("rogue1", "3_66"); // Rogue 1
                    put("harpoon", "3_79"); // Power Harpoon
                    put("luke", "1_19"); // Luke Skywalker
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("pilot", "1_27"); // Rebel Pilot
                }},
                new HashMap<>() {{
                    put("walker", "3_157"); // Blizzard Walker
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OneMorePassStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("One More Pass", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Luke pilots Rogue 1 (maneuver 4) and fires a Power Harpoon at Blizzard Walker, drawing the given destiny. */
    private VirtualTableScenario GetFired(int destiny, boolean play) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("rogue1"), scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetLSCard("rogue1"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("motti"));
        scn.AttachCardsTo(scn.GetLSCard("rogue1"), scn.GetLSCard("harpoon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("perimeter"));
        scn.EnsureLSForcePile(1);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("harpoon"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("walker"));
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Add 4 to weapon destiny"));
        if (play) scn.LSPlayCard(scn.GetLSCard("card"), "Add 4 to weapon destiny");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void OneMorePassAddsPilotsAbilityToPowerHarpoonDestiny() {
        var scn = GetFired(1, true);
        assertTrue(scn.GetDSCard("walker").isCrashed());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void OneMorePassDoesNotAddMoreThanPilotsAbility() {
        var scn = GetFired(0, true);
        assertFalse(scn.GetDSCard("walker").isCrashed());
    }

    @Test
    public void OneMorePassHarpoonDestinyUnchangedWhenNotPlayed() {
        var scn = GetFired(1, false);
        assertFalse(scn.GetDSCard("walker").isCrashed());
    }
}
