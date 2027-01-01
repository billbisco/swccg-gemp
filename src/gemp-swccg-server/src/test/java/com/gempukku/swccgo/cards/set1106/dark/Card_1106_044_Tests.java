package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1106_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("vane", "1106_22");
                    put("path", "5_62");
                    put("sense", "1_109");
                    put("leia", "1_17");
                    put("plaza", "5_82");
                }},
                new HashMap<>() {{
                    put("slip", "1106_44");
                    put("trooper", "1_194");
                    put("darkvane", "5_127");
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
    public void SlipSlidingAwayStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("slip").getBlueprint();

        assertEquals("Slip Sliding Away", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void SlipSlidingAwayRelocatesYourCharacterAtInteriorCloudCitySiteToWeatherVane() {
        var scn = GetScenario();
        var slip = scn.GetDSCard("slip");
        var vane = scn.GetLSCard("vane");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(vane);
        scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToDSHand(slip);
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSCardPlayAvailable(slip, "Relocate your character to Weather Vane"));
        scn.DSPlayCard(slip, "Relocate your character to Weather Vane");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, slip);
        assertTrue(scn.IsStackedOn(vane, trooper));
    }

    private VirtualTableScenario AtCloudCity(Phase phase, boolean interior) {
        var scn = GetScenario();
        scn.StartGame();
        var site = interior ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("darkvane"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("slip"));
        scn.SkipToPhase(phase);
        return scn;
    }

    private VirtualTableScenario TargetLeia(int destiny) {
        var scn = AtCloudCity(Phase.MOVE, true);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("slip"), "Relocate opponent's character");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("slip"));
        return scn;
    }

    @Test
    public void SlipSlidingAwayRelocatesOpponentsCharacterWhenDestinyExceedsAbility() {
        var scn = TargetLeia(4);
        assertTrue(scn.IsStackedOn(scn.GetDSCard("darkvane"), scn.GetLSCard("leia")));
    }

    @Test
    public void SlipSlidingAwayFailsWhenDestinyEqualsAbility() {
        var scn = TargetLeia(3);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
    }

    @Test
    public void SlipSlidingAwayTargetsOpponentOnlyDuringYourMovePhase() {
        var scn = AtCloudCity(Phase.DEPLOY, true);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("slip"), "Relocate opponent's character"));
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("slip"), "Relocate your character"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("slip"), "Relocate opponent's character"));
    }

    @Test
    public void SlipSlidingAwayDoesNothingAwayFromCloudCity() {
        var scn = AtCloudCity(Phase.MOVE, false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("slip")));
    }

    @Test
    public void SlipSlidingAwayCancelsPathOfLeastResistanceAndCannotBeSensed() {
        var scn = GetScenario();
        scn.StartGame();
        var path = scn.GetLSCard("path");
        var luke = scn.GetLSCard("luke");
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToHand(path, scn.GetLSCard("sense"), scn.GetDSCard("slip"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(path, "Relocate");
        scn.LSChooseCard(luke);
        scn.LSChooseCard(scn.GetLSCard("plaza"));
        scn.DSPlayCard(scn.GetDSCard("slip"));
        assertTrue(scn.LSDecisionAvailable("Optional responses"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, path);
        assertAtLocation(scn.GetLSStartingLocation(), luke);
    }
}
