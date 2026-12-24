package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Light Maneuvers */
public class Card_4_055_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("maneuvers", "4_55"); // Light Maneuvers
                    put("mods", "1_65"); // Special Modifications
                    put("falcon", "1_143"); // Millennium Falcon
                    put("chewie", "2_3"); // Chewbacca
                    put("tatooine", "1_127"); // Tatooine
                    put("field", "4_81"); // Asteroid Field
                }},
                new HashMap<>() {{
                    put("wantShip", "4_124"); // I Want That Ship
                    put("rogue", "4_130"); // Rogue Asteroid
                    put("darkManeuvers", "1_241"); // Dark Maneuvers
                    put("defensive", "4_140"); // Defensive Fire
                    put("evasive", "4_149"); // Take Evasive Action
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LightManeuversStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("maneuvers").getBlueprint();

        assertEquals("Light Maneuvers", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The Falcon, piloted by Chewbacca, at Tatooine with an asteroid sector; Light Maneuvers in hand. */
    private VirtualTableScenario GetSpaceScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("field"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("chewie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("maneuvers"));
        return scn;
    }

    @Test
    public void LightManeuversCancelsNamedEffectsOnTable() {
        for (String name : new String[]{"wantShip", "rogue"}) {
            var scn = GetSpaceScenario();
            var card = scn.GetDSCard(name);
            scn.AttachCardsTo(name.equals("rogue") ? scn.GetLSCard("field") : scn.GetLSCard("falcon"), card);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSPlayCard(scn.GetLSCard("maneuvers"), "Cancel");
            scn.LSChooseCard(card);
            scn.PassAllResponses();
            assertInZone(Zone.TOP_OF_LOST_PILE, card);
            assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("maneuvers"));
        }
    }

    @Test
    public void LightManeuversCancelsNamedInterruptsBeingPlayed() {
        for (String name : new String[]{"darkManeuvers", "defensive", "evasive"}) {
            var scn = GetSpaceScenario();
            var card = scn.GetDSCard(name);
            var tie = scn.GetDSCard("tie");
            scn.MoveCardsToLocation(scn.GetLSCard("field"), tie);
            scn.MoveCardsToLSHand(scn.GetLSFiller(1));
            scn.MoveCardsToDSHand(card);
            scn.EnsureDSForcePile(2);
            scn.SkipToPhase(Phase.DEPLOY);
            int maneuver = scn.GetManeuver(tie);
            int hand = scn.GetLSHandCount();
            scn.DSPlayCard(card);
            if (name.equals("darkManeuvers"))
                scn.DSChooseCard(tie);
            while (!scn.LSDecisionAvailable("Playing"))
                scn.PassResponses();
            scn.LSPlayCard(scn.GetLSCard("maneuvers"), "Cancel");
            scn.PassAllResponses();
            assertInZone(Zone.TOP_OF_LOST_PILE, card);
            assertEquals(maneuver, scn.GetManeuver(tie));
            assertEquals(hand - 1, scn.GetLSHandCount());
        }
    }

    @Test
    public void LightManeuversDoublesSpecialModificationsUntilEndOfTurn() {
        var scn = GetSpaceScenario();
        var falcon = scn.GetLSCard("falcon");
        int maneuver = scn.GetManeuver(falcon);
        int power = scn.GetPower(falcon);
        int forfeit = scn.GetForfeit(falcon);
        scn.AttachCardsTo(falcon, scn.GetLSCard("mods"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(maneuver + 2, scn.GetManeuver(falcon));
        assertEquals(power + 2, scn.GetPower(falcon));
        assertEquals(forfeit + 2, scn.GetForfeit(falcon));

        scn.LSPlayCard(scn.GetLSCard("maneuvers"), "Double");
        scn.PassAllResponses();
        assertEquals(maneuver + 4, scn.GetManeuver(falcon));
        assertEquals(power + 4, scn.GetPower(falcon));
        assertEquals(forfeit + 4, scn.GetForfeit(falcon));
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(maneuver + 4, scn.GetManeuver(falcon));

        scn.SkipToDSTurn();
        assertEquals(maneuver + 2, scn.GetManeuver(falcon));
        assertEquals(power + 2, scn.GetPower(falcon));
        assertEquals(forfeit + 2, scn.GetForfeit(falcon));
    }

    @Test
    public void LightManeuversMayNotBePlayedWithNothingToCancelOrDouble() {
        var scn = GetSpaceScenario();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("maneuvers")));
    }
}
