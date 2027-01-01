package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

public class Card_1106_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vane", "1106_49");
                    put("cloudcity", "5_165");
                    put("corridor", "5_173");
                    put("vader", "1_168");
                    put("boba", "5_91");
                    put("slip", "1106_44");
                }},
                10, 10,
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
    public void WeatherVaneStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("vane").getBlueprint();

        assertEquals("Weather Vane", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void WeatherVaneDeploysOnTable() {
        var scn = GetScenario();
        var vane = scn.GetDSCard("vane");

        scn.StartGame();
        scn.MoveCardsToDSHand(vane);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(vane));
        scn.DSPlayCard(vane);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, vane);
    }

    @Test
    public void WeatherVaneAddsTwoForceGenerationWhileBespinCloudCityOnTable() {
        var scn = GetScenario();
        var vane = scn.GetDSCard("vane");
        var cloudcity = scn.GetDSCard("cloudcity");

        scn.StartGame();
        scn.MoveLocationToTable(cloudcity);
        float before = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.DS);
        scn.MoveCardsToDSSideOfTable(vane);
        float after = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.DS);
        assertEquals(before + 2, after, scn.epsilon);
    }

    @Test
    public void WeatherVaneRelocatesStackedCharacterToCloudCitySiteDuringControlPhase() {
        var scn = GetScenario();
        var vane = scn.GetDSCard("vane");
        var vader = scn.GetDSCard("vader");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToDSSideOfTable(vane);
        scn.StackCardsOn(vane, vader);
        assertEquals(Phase.ACTIVATE, scn.GetCurrentPhase());
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSChooseCard(corridor);
        scn.PassAllResponses();
        assertEquals(corridor, vader.getAtLocation());
    }

    @Test
    public void WeatherVaneLetsTheOwnerOfTheCharacterRelocateItInThatPlayersControlPhase() {
        var scn = GetScenario();
        var vane = scn.GetDSCard("vane");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToDSSideOfTable(vane);
        scn.MoveCardsToLocation(site, luke);
        scn.StackCardsOn(vane, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsStackedOn(vane, luke));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.LSHasCardChoiceAvailable(site));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("corridor")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(site, luke.getAtLocation());
    }

    @Test
    public void WeatherVaneHasOpponentsCharacterCapturedIfABountyHunterIsOnCloudCity() {
        var scn = GetScenario();
        var vane = scn.GetDSCard("vane");
        var luke = scn.GetLSCard("luke");
        var boba = scn.GetDSCard("boba");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToDSSideOfTable(vane);
        scn.MoveCardsToLocation(site, boba);
        scn.StackCardsOn(vane, luke);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSDecisionAvailable("Choose option for capturing"));
        scn.DSChoose("Seize");
        scn.PassAllResponses();
        assertTrue(luke.isCaptive());
        assertEquals(boba, luke.getAttachedTo());
    }

    @Test
    public void WeatherVaneLosesTheEarlierCharacterWhenANewOneArrives() {
        var scn = GetScenario();
        var vane = scn.GetDSCard("vane");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var slip = scn.GetDSCard("slip");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(vane);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        scn.StackCardsOn(vane, luke);
        scn.MoveCardsToDSHand(slip);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayCard(slip, "Relocate your character to Weather Vane");
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(vane, vader));
        assertTrue(scn.GetLSLostPile().contains(luke));
    }
}
