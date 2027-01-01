package com.gempukku.swccgo.cards.set4.light;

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

/** Away Put Your Weapon */
public class Card_4_045_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("one", "1_19"); // Luke Skywalker
                    put("two", "1_11"); // Han Solo
                    put("weapon", "1_152"); // Blaster
                    put("weapon2", "1_152"); // Blaster
                    put("device", "4_13"); // Portable Fusion Generator
                    put("card", "4_45"); // Away Put Your Weapon
                }},
                new HashMap<>() {{
                    put("duelist", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AwayPutYourWeaponStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Away Put Your Weapon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** The opponent adds to a Force drain with a lightsaber. */
    @Test
    public void AwayPutYourWeaponPlacesALightsaberJustUsedInAForceDrainInUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("duelist"));
        scn.AttachCardsTo(scn.GetDSCard("duelist"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("saber"));
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("saber"));
    }

    @Test
    public void AwayPutYourWeaponPlacesAnyOfYourDevicesAndCharacterWeaponsInUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("one"), scn.GetLSCard("two"), scn.GetDSCard("duelist"));
        scn.AttachCardsTo(scn.GetLSCard("one"), scn.GetLSCard("weapon"));
        scn.AttachCardsTo(scn.GetLSCard("two"), scn.GetLSCard("weapon2"), scn.GetLSCard("device"));
        scn.AttachCardsTo(scn.GetDSCard("duelist"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayLostInterrupt(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("weapon"), scn.GetLSCard("weapon2"), scn.GetLSCard("device")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("saber")));
        scn.LSChooseCards(scn.GetLSCard("weapon"), scn.GetLSCard("device"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("weapon"));
        scn.PassAllResponses();
        assertFalse(scn.IsAttachedTo(scn.GetLSCard("one"), scn.GetLSCard("weapon")));
        assertFalse(scn.IsAttachedTo(scn.GetLSCard("two"), scn.GetLSCard("device")));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("two"), scn.GetLSCard("weapon2")));
        assertEquals(2, scn.GetLSUsedPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
}
