package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** Weapon Of An Ungrateful Son */
public class Card_5_161_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("duelist", "1_21"); // Obi-Wan Kenobi
                    put("saber", "1_157"); // Obi-Wan's Lightsaber
                }},
                new HashMap<>() {{
                    put("one", "1_194"); // Stormtrooper
                    put("two", "5_91"); // Boba Fett
                    put("weapon", "1_317"); // Imperial Blaster
                    put("weapon2", "1_317"); // Imperial Blaster
                    put("device", "3_96"); // Portable Fusion Generator
                    put("card", "5_161"); // Weapon Of An Ungrateful Son
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WeaponOfAnUngratefulSonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Weapon Of An Ungrateful Son", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** The opponent adds to a Force drain with a lightsaber. */
    @Test
    public void WeaponOfAnUngratefulSonPlacesALightsaberJustUsedInAForceDrainInUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("duelist"));
        scn.AttachCardsTo(scn.GetLSCard("duelist"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("saber"));
        scn.LSUseCardAction(scn.GetLSCard("saber"));
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
        scn.DSPlayUsedInterrupt(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("saber"));
    }

    @Test
    public void WeaponOfAnUngratefulSonPlacesAnyOfYourDevicesAndCharacterWeaponsInUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("one"), scn.GetDSCard("two"), scn.GetLSCard("duelist"));
        scn.AttachCardsTo(scn.GetDSCard("one"), scn.GetDSCard("weapon"));
        scn.AttachCardsTo(scn.GetDSCard("two"), scn.GetDSCard("weapon2"), scn.GetDSCard("device"));
        scn.AttachCardsTo(scn.GetLSCard("duelist"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayLostInterrupt(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("weapon"), scn.GetDSCard("weapon2"), scn.GetDSCard("device")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("saber")));
        scn.DSChooseCards(scn.GetDSCard("weapon"), scn.GetDSCard("device"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("weapon"));
        scn.PassAllResponses();
        assertFalse(scn.IsAttachedTo(scn.GetDSCard("one"), scn.GetDSCard("weapon")));
        assertFalse(scn.IsAttachedTo(scn.GetDSCard("two"), scn.GetDSCard("device")));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("two"), scn.GetDSCard("weapon2")));
        assertEquals(2, scn.GetDSUsedPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }
}
