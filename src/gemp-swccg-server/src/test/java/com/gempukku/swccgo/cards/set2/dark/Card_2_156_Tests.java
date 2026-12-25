package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Bespin Motors Void Spider THX 1138 */
public class Card_2_156_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                    put("system", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("tagge", "1_178"); // General Tagge
                    put("bast", "1_165"); // Chief Bast
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("sd", "1_302"); // Imperial-Class Star Destroyer
                    put("card", "2_156"); // Bespin Motors Void Spider THX 1138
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
    public void BespinMotorsVoidSpiderTHX1138StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Bespin Motors Void Spider THX 1138", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(CardSubtype.SHUTTLE, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }
    @Test
    public void BespinMotorsVoidSpiderTHX1138PermanentPilotProvidesAbilityOfOneAndLandspeedIsThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
        assertEquals(3, scn.GetLandspeed(scn.GetDSCard("card")));
    }

    @Test
    public void BespinMotorsVoidSpiderTHX1138MovesAsReact() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetLSCard("trooper"), scn.GetDSCard("storm"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSCard("eisley"), "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.DSChooseCard(scn.GetDSCard("eisley"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("eisley"), scn.GetDSCard("card"));
    }

    @Test
    public void BespinMotorsVoidSpiderTHX1138ShuttlesUpToThreeCharactersForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetDSCard("sd"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPassengerCapacity(scn.GetDSCard("card")));
        scn.BoardAsPassenger(scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.GetDSCard("tagge"), scn.GetDSCard("bast"));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Shuttle characters from here");
        scn.DSChooseCard(scn.GetDSCard("sd"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
