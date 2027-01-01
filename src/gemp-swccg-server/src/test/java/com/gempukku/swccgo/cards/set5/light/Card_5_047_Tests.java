package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("legend", "5_47");
                    put("vane", "5_30");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("ponda", "1_190");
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
    public void FallOfTheLegendStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("legend").getBlueprint();

        assertEquals("Fall Of The Legend", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Rebel Trooper is forfeited in a battle against Ponda Baba. */
    private VirtualTableScenario ForfeitTrooper(boolean cloudCity, boolean vaneOnTable) {
        var scn = GetScenario();
        var legend = scn.GetLSCard("legend");
        var vane = scn.GetLSCard("vane");
        var trooper = scn.GetLSCard("trooper");
        var ponda = scn.GetDSCard("ponda");
        var site = cloudCity ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.StartGame();
        if (vaneOnTable) scn.MoveCardsToLSSideOfTable(vane);
        scn.MoveCardsToLocation(site, trooper, ponda);
        scn.MoveCardsToLSHand(legend);
        scn.EnsureLSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(trooper);
        scn.DSPass();
        return scn;
    }

    @Test
    public void FallOfTheLegendRelocatesCharacterLostInCloudCityBattleToWeatherVane() {
        var scn = ForfeitTrooper(true, true);
        var legend = scn.GetLSCard("legend");
        var vane = scn.GetLSCard("vane");
        var trooper = scn.GetLSCard("trooper");
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(legend, "Relocate");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(vane, trooper));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void FallOfTheLegendMayNotRelocateCharacterLostElsewhereOrWithoutWeatherVane() {
        var elsewhere = ForfeitTrooper(false, true);
        assertFalse(elsewhere.LSCardPlayAvailable(elsewhere.GetLSCard("legend")));
        var withoutVane = ForfeitTrooper(true, false);
        assertFalse(withoutVane.LSCardPlayAvailable(withoutVane.GetLSCard("legend")));
    }

    @Test
    public void FallOfTheLegendTakesWeatherVaneIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var legend = scn.GetLSCard("legend");
        var vane = scn.GetLSCard("vane");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLSHand(legend);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(vane, luke);
        scn.LSPlayCard(legend, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(vane);
        scn.PassAllResponses();
        assertInHand(vane);
    }
}
