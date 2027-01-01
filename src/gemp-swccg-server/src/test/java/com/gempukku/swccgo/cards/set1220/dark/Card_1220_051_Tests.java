package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1220_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("cloudcity", "5_76");
                    put("quarters", "5_80");
                }},
                new HashMap<>() {{
                    put("vane", "1220_51");
                    put("boba", "108_5");
                    put("trooper", "1_194");
                    put("chamber", "5_166");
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
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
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

    private VirtualTableScenario OnVane(String... characters) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cloudcity"));
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("vane"));
        for (String character : characters)
            scn.StackCardsOn(scn.GetDSCard("vane"), character.equals("trooper") ? scn.GetDSCard(character) : scn.GetLSCard(character));
        return scn;
    }

    @Test
    public void WeatherVaneLosesCharacterHereWhenNewCharacterArrives() {
        var scn = OnVane("han");
        // Chasm Walkway: characters about to be 'hit' there are relocated to Weather Vane
        var walkway = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(walkway, scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(walkway);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("boba"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("vane"), scn.GetLSCard("luke")));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("han"));
    }

    @Test
    public void WeatherVaneMakesOwnerOfTheCharacterRelocateItInTheirMovePhase() {
        var scn = OnVane("luke");
        // Nothing happens in the move phase of the player who does not own the character
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertTrue(scn.IsStackedOn(scn.GetDSCard("vane"), scn.GetLSCard("luke")));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSPass();
        scn.DSPass();
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("cloudcity")));
        scn.LSChooseCard(scn.GetDSCard("chamber"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("chamber"), scn.GetLSCard("luke"));
    }

    @Test
    public void WeatherVaneCapturesCharacterInsteadWhenBountyHunterOnCloudCity() {
        var scn = OnVane("luke");
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("boba"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isCaptive());
        assertEquals(scn.GetDSCard("boba"), scn.GetLSCard("luke").getEscort());
    }

    @Test
    public void WeatherVaneRelocatesYourOwnCharacterEvenWithBountyHunterOnCloudCity() {
        var scn = OnVane("trooper");
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("boba"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPass();
        scn.LSPass();
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
    }
}
