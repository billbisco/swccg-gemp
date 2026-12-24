package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1109_041B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("farm", "1_132");
                    put("assault", "1_113");
                    put("luke2", "1_19");
                }},
                new HashMap<>() {{
                    put("renz", "1109_41");
                    put("tarl", "8_114");
                    put("drazin", "8_96");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("saber", "1_324");
                }},
                10,
                10,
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
    public void LieutenantRenzStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("renz").getBlueprint();

        assertEquals("Lieutenant Renz", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** Renz and Vader (with Vader's Lightsaber, Force drain +1) at Lars' Moisture Farm, which has 2 Light and 1 Dark icon. */
    private VirtualTableScenario AtFarm() {
        var scn = GetScenario();
        var farm = scn.GetLSCard("farm");
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        assertEquals(2, scn.GetLSIconsOnLocation(farm));
        assertEquals(1, scn.GetDSIconsOnLocation(farm));
        scn.MoveCardsToLocation(farm, scn.GetDSCard("renz"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        return scn;
    }

    @Test
    public void LieutenantRenzDrainsForOpponentsIconsPlusUniqueStormtroopersOnly() {
        var scn = AtFarm();
        var renz = scn.GetDSCard("renz");
        // two unique Stormtroopers, one of them at another battleground site, and a non-unique one
        scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetDSCard("tarl"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("drazin"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(renz, "Initiate Force drain");
        scn.PassAllResponses();
        // 2 Light icons + 2; Vader's Lightsaber is ignored
        assertEquals(4, scn.GetForceDrainTotal());
    }

    @Test
    public void LieutenantRenzWithoutUniqueStormtroopersDrainsForOpponentsIcons() {
        var scn = AtFarm();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("renz"), "Initiate Force drain");
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void LieutenantRenzsForceDrainMayNotBeCanceledButAnOrdinaryOneMay() {
        var scn = AtFarm();
        scn.MoveCardsToLSHand(scn.GetLSCard("assault"));
        scn.EnsureLSForcePile(2);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("renz"), "Initiate Force drain");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("assault")));

        var ordinary = AtFarm();
        ordinary.MoveCardsToLSHand(ordinary.GetLSCard("assault"));
        ordinary.EnsureLSForcePile(2);
        ordinary.SkipToDSTurn(Phase.CONTROL);
        ordinary.DSForceDrainAt(ordinary.GetLSCard("farm"));
        assertTrue(ordinary.LSCardPlayAvailable(ordinary.GetLSCard("assault")));
    }

    @Test
    public void LieutenantRenzInitiatesHisForceDrainOncePerGame() {
        var scn = AtFarm();
        var renz = scn.GetDSCard("renz");
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(renz, "Initiate Force drain");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(scn.GetLSCard("farm")));
        assertFalse(scn.DSCardActionAvailable(renz, "Initiate Force drain"));
    }

    @Test
    public void LieutenantRenzMayNotForceDrainWhereYouDoNotControl() {
        var scn = AtFarm();
        scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSCard("luke2"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("renz"), "Initiate Force drain"));
    }
}
