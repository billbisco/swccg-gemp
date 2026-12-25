package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_211_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("clone", "210_9");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("bridge", "211_20");
                    put("hand", "211_23");
                    put("imperial", "1_194");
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
    public void InvisibleHandBridgeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bridge").getBlueprint();

        assertEquals("Invisible Hand: Bridge", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("bridge")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_11);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.STARSHIP_SITE);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void InvisibleHandBridgeLightSideForceDrainIsMinusOneUnlessACloneArmyCharacterHere() {
        var scn = GetScenario();
        var clone = scn.GetLSCard("clone");
        var trooper = scn.GetLSCard("trooper");
        var bridge = scn.GetDSCard("bridge");

        scn.StartGame();
        scn.MoveLocationToTable(bridge);
        scn.MoveCardsToLocation(bridge, trooper);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), bridge, scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(bridge, clone);
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), bridge, scn.LS), scn.epsilon);
    }

    @Test
    public void InvisibleHandBridgeDarkSideControllingTakesInvisibleHandIntoHandOncePerGame() {
        var scn = GetScenario();
        var bridge = scn.GetDSCard("bridge");
        var hand = scn.GetDSCard("hand");
        var imperial = scn.GetDSCard("imperial");

        scn.StartGame();
        scn.MoveLocationToTable(bridge);
        scn.MoveCardsToLocation(bridge, imperial);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(hand);
        scn.DSUseCardAction(bridge, "Take Invisible Hand");
        scn.PassAllResponses();
        scn.DSChooseCard(hand);
        scn.PassAllResponses();
        assertEquals(Zone.HAND, hand.getZone());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(bridge, "Take Invisible Hand"));
    }
}
