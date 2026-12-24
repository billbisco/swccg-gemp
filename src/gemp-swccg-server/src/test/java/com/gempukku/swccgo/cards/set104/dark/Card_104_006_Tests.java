package com.gempukku.swccgo.cards.set104.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_104_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("veers", "104_6");
                    put("snow", "3_91");
                    put("snow2", "3_91");
                    put("defensive", "3_144");
                    put("vader", "1_168");
                    put("jundland", "1_293");
                    put("canyon", "1_292");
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
    public void VeersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("veers").getBlueprint();

        assertEquals("Veers", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ESB_INTRO_TWO_PLAYER, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.VEERS);
        }});
    }

    @Test
    public void VeersDeploysOnlyOnHoth() {
        var scn = GetScenario();
        var veers = scn.GetDSCard("veers");
        var defensive = scn.GetDSCard("defensive");

        scn.StartGame();
        scn.MoveLocationToTable(defensive);
        scn.MoveCardsToDSHand(veers);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(veers);
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(defensive);
        scn.PassAllResponses();
        assertAtLocation(defensive, veers);
    }

    @Test
    public void VeersMayMoveElsewhere() {
        var scn = GetScenario();
        var veers = scn.GetDSCard("veers");
        var jundland = scn.GetDSCard("jundland");
        var canyon = scn.GetDSCard("canyon");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(jundland);
        scn.MoveCardsToLocation(dsLocation, veers);
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToLocation(jundland, veers);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(veers));
    }

    @Test
    public void VeersMayNotBeDeployedWithThreeOfOpponentsUniqueCharactersOnTable() {
        var scn = GetScenario();
        //test1: two unique characters and non-unique ones: he may
        //test2: three unique: he may not
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var veers = scn.GetDSCard("veers");
        var defensive = scn.GetDSCard("defensive");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(defensive);
        scn.MoveCardsToDSHand(veers);
        scn.MoveCardsToLocation(dsLocation, luke, leia, vader, scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(veers)); //test1
        scn.MoveCardsToLocation(lsLocation, han);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(veers)); //test2
    }

    @Test
    public void VeersAddsOneToForfeitOfSnowtroopersAtSameSite() {
        var scn = GetScenario();
        var veers = scn.GetDSCard("veers");
        var snow = scn.GetDSCard("snow");
        var snow2 = scn.GetDSCard("snow2");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, veers, snow, vader);
        scn.MoveCardsToLocation(lsLocation, snow2);
        assertEquals(4, scn.GetForfeit(snow));
        assertEquals(3, scn.GetForfeit(snow2));
        assertEquals(vader.getBlueprint().getForfeit(), scn.GetForfeit(vader), scn.epsilon);
    }
}
