package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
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

public class Card_200_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("solo", "200_13");
                    put("core", "215_6");
                    put("beru", "1_72");
                    put("trooper", "1_28");
                    put("red6", "2_72");
                    put("tatooine", "1_127");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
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
    public void GeneralSoloStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("solo").getBlueprint();

        assertEquals("General Solo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.LEADER);
            add(Keyword.GENERAL);
        }});
    }

    @Test
    public void GeneralSoloAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var red6 = scn.GetLSCard("red6");
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, red6);
        scn.BoardAsPilot(red6, solo);
        assertEquals(6, scn.GetPower(red6));
    }

    @Test
    public void GeneralSoloTakesNonInterruptWithDoorInGameTextIntoHandOncePerTurn() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var core = scn.GetLSCard("core");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, solo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(core, luke);
        scn.LSUseCardAction(solo, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(core);
        scn.PassAllResponses();
        assertInHand(core);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(solo));
    }

    @Test
    public void GeneralSoloPlaysInterruptFromReserveDeckDuringBattleThenPlacesItOutOfPlay() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var beru = scn.GetLSCard("beru");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, solo, vader);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfLSReserveDeck(beru);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(solo, "Take an Interrupt into hand from Reserve Deck and play it");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.LSChooseCard(beru);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, beru);
    }
}
