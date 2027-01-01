package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Imperial Gunner (printed) */
public class Card_3_088o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "3_88o"); // ?
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("battery", "1_318"); // Ion Cannon
                    put("tatooine", "1_289"); // Tatooine
                    put("walker", "3_157"); // Blizzard Walker
                    put("motti", "1_164"); // Admiral Motti
                    put("cannon", "3_158"); // AT-AT Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ImperialGunnerPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Imperial Gunner", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.HOTH);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUNNER);
        }});
    }
    /** The Star Destroyer fires an Ion Cannon at the Falcon (defense value 4), drawing 1, with or without the gunner aboard. */
    private boolean IsFalconIonized(boolean aboard) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("battery"));
        if (aboard) scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("tatooine"));
        scn.EnsureDSForcePile(2);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(scn.GetDSCard("battery"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("falcon"));
        scn.PassAllResponses();
        return scn.IsIonized(scn.GetLSCard("falcon"));
    }

    @Test
    public void ImperialGunnerPrintedAddsOneToWeaponDestinyOfStarshipAsPassenger() {
        assertTrue(IsFalconIonized(true));
        assertFalse(IsFalconIonized(false));
    }

    @Test
    public void ImperialGunnerPrintedAddsNothingToWeaponDestinyOfVehicle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"), scn.GetLSCard("trooper"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("motti"));
        scn.BoardAsPassenger(scn.GetDSCard("walker"), scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("cannon"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureDSForcePile(2);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("trooper").isHit());
    }
}
