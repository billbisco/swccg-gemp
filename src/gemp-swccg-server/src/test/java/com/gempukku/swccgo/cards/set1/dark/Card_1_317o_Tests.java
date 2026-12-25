package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Imperial Blaster (printed) */
public class Card_1_317o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "14_26"); // Queen Amidala
                    put("speeder", "3_69"); // Snowspeeder
                }},
                new HashMap<>() {{
                    put("card", "1_317o"); // ?
                    put("trooper", "1_194"); // Stormtrooper
                    put("mosep", "2_97"); // Mosep
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ImperialBlasterPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Imperial Blaster", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DH17_BLASTER);
        }});
    }

    @Test
    public void ImperialBlasterPrintedUsesOneForceToDeployOnWarrior() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("mosep"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(1);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("mosep")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetDSCard("card")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    /** The weapon has been fired at the given target, drawing the given destiny. Amidala has ability 4 and defense value 6. */
    private VirtualTableScenario GetFired(PhysicalCardImpl target, VirtualTableScenario scn, int... destinies) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), target);
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        for (int destiny : destinies) scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void ImperialBlasterPrintedHitsCharacterWhenDestinyExceedsAbilityNotDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("amidala"), scn, 5);
        assertTrue(scn.GetLSCard("amidala").isHit());
    }

    @Test
    public void ImperialBlasterPrintedMissesCharacterWhenDestinyDoesNotExceedAbility() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("amidala"), scn, 4);
        assertFalse(scn.GetLSCard("amidala").isHit());
    }

    @Test
    public void ImperialBlasterPrintedHitsVehicleWhenDestinyExceedsArmorOrManeuver() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("speeder"), scn, 5);
        assertTrue(scn.GetLSCard("speeder").isHit());
    }

    @Test
    public void ImperialBlasterPrintedMissesVehicleWhenDestinyDoesNotExceedArmorOrManeuver() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("speeder"), scn, 4);
        assertFalse(scn.GetLSCard("speeder").isHit());
    }
}
