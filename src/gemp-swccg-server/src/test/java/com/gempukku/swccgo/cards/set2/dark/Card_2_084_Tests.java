package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Dannik Jerriko */
public class Card_2_084_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("threepio", "1_5"); // C-3PO (See-Threepio)
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("tagge", "1_178"); // General Tagge
                    put("card", "2_84"); // Dannik Jerriko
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
    public void DannikJerrikoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dannik Jerriko", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ANZATI, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ASSASSIN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.DANNIK);
        }});
    }
    /** Dark Side wins a battle by enough for Light Side to forfeit several characters. */
    private VirtualTableScenario WonBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.GetDSCard("tagge"), scn.GetLSCard("luke"), scn.GetLSCard("threepio"), scn.GetLSCard("trooper"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        return scn;
    }
    @Test
    public void DannikJerrikoEatsSoupOfForfeitedCharacterForOneForceAndGainsItsAbilityAsPower() {
        var scn = WonBattle();
        assertEquals(1, scn.GetPower(scn.GetDSCard("card")));
        int force = scn.GetDSForcePileCount();
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Eat the soup");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("luke"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(1 + 4, scn.GetPower(scn.GetDSCard("card")));
    }
    @Test
    public void DannikJerrikoMayDeclineAndEatsSoupOnlyOncePerBattle() {
        var scn = WonBattle();
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Eat the soup"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("trooper")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("card")));
    }
    @Test
    public void DannikJerrikoMayNotEatSoupOfDroid() {
        var scn = WonBattle();
        scn.LSChooseCard(scn.GetLSCard("threepio"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
    @Test
    public void DannikJerrikoMayNotEatSoupOfSecondCharacterInSameBattle() {
        var scn = WonBattle();
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Eat the soup");
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.GetPower(scn.GetDSCard("card")));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
