package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Naboo: Theed Palace Courtyard */
public class Card_12_172_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("rifle", "1_153"); // Blaster Rifle
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("storm", "1_194"); // Stormtrooper
                    put("throne", "12_174"); // Naboo: Theed Palace Throne Room
                    put("swamp", "12_171"); // Naboo: Swamp
                    put("card", "12_172"); // Naboo: Theed Palace Courtyard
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
    public void NabooTheedPalaceCourtyardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Naboo: Theed Palace Courtyard", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("card"), Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THEED_PALACE_SITE);
        }});
    }
    private boolean HitsVader(boolean atCourtyard, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        var site = atCourtyard ? scn.GetDSCard("card") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.EnsureLSForcePile(6);
        scn.StartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("rifle"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn.GetDSCard("vader").isHit();
    }
    @Test
    public void NabooTheedPalaceCourtyardAddsOneToEachLightSideWeaponDestinyHere() {
        assertTrue(HitsVader(true, 5));
        assertFalse(HitsVader(true, 4));
        assertFalse(HitsVader(false, 5));
    }

    @Test
    public void NabooTheedPalaceCourtyardLetsDarkSideMoveCharactersFromHereToInteriorNabooSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("swamp"));
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Move from here");
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("throne"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("storm")));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("throne"), scn.GetDSCard("vader"));
    }

    @Test
    public void NabooTheedPalaceCourtyardMovementIsNotAvailableDuringOpponentsMovePhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("card"), "Move from here"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Move from here"));
    }
}
