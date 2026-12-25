package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Breached Defenses */
public class Card_3_098_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "3_98"); // Breached Defenses
                    put("snowtrooper", "3_91"); // Snowtrooper
                    put("hoth", "3_143"); // Hoth
                    put("bay", "3_147"); // Hoth: Echo Docking Bay
                    put("corridor", "3_146"); // Hoth: Echo Corridor
                    put("perimeter", "3_144"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("trooper", "1_194"); // Stormtrooper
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
    public void BreachedDefensesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Breached Defenses", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BreachedDefensesDeploysAfterImperialMovesToEchoSiteAndAddsOneToTotalPowerAtHothSites() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var rebel = scn.GetLSCard("rebel");
        var snowtrooper = scn.GetDSCard("snowtrooper");
        var hoth = scn.GetDSCard("hoth");
        var bay = scn.GetDSCard("bay");
        var corridor = scn.GetDSCard("corridor");
        var perimeter = scn.GetDSCard("perimeter");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, trooper, snowtrooper, rebel);
        scn.MoveCardsToDSHand(card);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(snowtrooper, bay);
        scn.PassForceUseResponses();
        scn.PassResponses("MOVING_USING_LANDSPEED");
        scn.LSPass();
        scn.DSDeployCard(card);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(perimeter);
        assertEquals(scn.GetPower(trooper) + 1, scn.GetDSTotalPower());
    }

    @Test
    public void BreachedDefensesGivesNoPowerWithoutPresenceAtEchoSite() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var rebel = scn.GetLSCard("rebel");
        var hoth = scn.GetDSCard("hoth");
        var bay = scn.GetDSCard("bay");
        var perimeter = scn.GetDSCard("perimeter");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToDSSideOfTable(card);
        scn.MoveCardsToLocation(perimeter, trooper, rebel);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(perimeter);
        assertEquals(scn.GetPower(trooper), scn.GetDSTotalPower());
    }

    @Test
    public void BreachedDefensesGivesNoPowerAwayFromHoth() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var rebel = scn.GetLSCard("rebel");
        var snowtrooper = scn.GetDSCard("snowtrooper");
        var hoth = scn.GetDSCard("hoth");
        var bay = scn.GetDSCard("bay");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToDSSideOfTable(card);
        scn.MoveCardsToLocation(bay, snowtrooper);
        scn.MoveCardsToLocation(dsSite, trooper, rebel);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(scn.GetPower(trooper), scn.GetDSTotalPower());
    }
}
