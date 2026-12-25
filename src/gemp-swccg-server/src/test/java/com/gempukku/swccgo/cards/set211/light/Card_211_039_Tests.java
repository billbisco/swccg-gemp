package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("recess", "211_39");
                    put("trooper", "1_28");
                    put("blaster", "1_152");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("rifle", "1_317");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HiddenRecessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("recess").getBlueprint();

        assertEquals("Maz's Castle: Hidden Recess", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("recess")));
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("recess")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_11);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.UNDERGROUND);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MAZS_CASTLE_LOCATION);
        }});
    }

    @Test
    public void HiddenRecessLightSideRetrievesWeaponOrDeviceIntoHandOncePerGameIfControlling() {
        var scn = GetScenario();
        var recess = scn.GetLSCard("recess");
        var trooper = scn.GetLSCard("trooper");
        var blaster = scn.GetLSCard("blaster");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(recess);
        scn.MoveCardsToTopOfLSLostPile(blaster, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(recess, "Retrieve"));

        scn.MoveCardsToLocation(recess, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(recess, "Retrieve a weapon or device into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        assertInHand(blaster);

        scn.MoveCardsToTopOfLSLostPile(blaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(recess, "Retrieve"));
    }

    @Test
    public void HiddenRecessDarkSideMayRetrieveWeaponOrDeviceInsteadOfForceDraining() {
        var scn = GetScenario();
        var recess = scn.GetLSCard("recess");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(recess);
        scn.MoveCardsToLocation(recess, stormtrooper);
        scn.MoveCardsToTopOfDSLostPile(rifle, vader);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(recess));
        scn.DSUseCardAction(recess, "Retrieve a weapon or device instead");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(rifle);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, rifle);
        assertInZone(Zone.LOST_PILE, vader);
        scn.LSPass();
        assertFalse(scn.DSForceDrainAvailable(recess));
    }
}
