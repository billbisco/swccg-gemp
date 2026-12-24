package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("madine", "8_14");
                    put("scout", "3_16");
                    put("luke", "9_24");
                    put("trooper", "1_28");
                    put("yavinroom", "1_139");
                    put("homeone", "9_74");
                    put("obiwan", "1_21");
                    put("system", "6_87");
                }},
                new HashMap<>() {{
                    put("warroomdark", "1_287");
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
    public void GeneralCrixMadineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("madine").getBlueprint();

        assertEquals("General Crix Madine", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    private float ImmuneToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void GeneralCrixMadineTakesScoutOfAbilityLessThanThreeIntoHandOnceDuringEachOfYourDeployPhases() {
        var scn = GetScenario();
        //test1: a scout of ability 1; not Luke (ability 6), not a trooper
        //test2: once
        var madine = scn.GetLSCard("madine");
        var scout = scn.GetLSCard("scout");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToBottomOfLSReserveDeck(scout, luke, trooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), madine);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(madine, "Take card into hand from Reserve Deck");
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(scout);
        scn.PassAllResponses();
        assertInHand(scout);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(madine)); //test2
    }

    @Test
    public void GeneralCrixMadineCannotTakeScoutIntoHandDuringControlPhase() {
        var scn = GetScenario();
        var madine = scn.GetLSCard("madine");
        var scout = scn.GetLSCard("scout");

        scn.StartGame();
        scn.MoveCardsToBottomOfLSReserveDeck(scout);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), madine);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(madine));
    }

    @Test
    public void GeneralCrixMadineAddsOneToImmunityToAttritionOfYourScoutsWhoHaveImmunityWhileAtYourWarRoom() {
        var scn = GetScenario();
        //test1: Luke, a scout with immunity < 5
        //test2: a scout without immunity gets none, Obi-Wan is not a scout
        var madine = scn.GetLSCard("madine");
        var scout = scn.GetLSCard("scout");
        var luke = scn.GetLSCard("luke");
        var yavinroom = scn.GetLSCard("yavinroom");
        var obiwan = scn.GetLSCard("obiwan");

        scn.StartGame();
        scn.MoveLocationToTable(yavinroom);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, scout, obiwan);
        assertEquals(5, ImmuneToAttritionLessThan(scn, luke), scn.epsilon);
        scn.MoveCardsToLocation(yavinroom, madine);
        assertEquals(6, ImmuneToAttritionLessThan(scn, luke), scn.epsilon); //test1
        assertEquals(0, ImmuneToAttritionLessThan(scn, scout), scn.epsilon); //test2
        assertEquals(5, ImmuneToAttritionLessThan(scn, obiwan), scn.epsilon);
    }

    @Test
    public void GeneralCrixMadineAddsOneToImmunityToAttritionWhileAboardYourCapitalStarship() {
        var scn = GetScenario();
        var madine = scn.GetLSCard("madine");
        var scout = scn.GetLSCard("scout");
        var luke = scn.GetLSCard("luke");
        var homeone = scn.GetLSCard("homeone");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, homeone);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, scout);
        scn.BoardAsPassenger(homeone, madine);
        assertEquals(6, ImmuneToAttritionLessThan(scn, luke), scn.epsilon);
    }

    @Test
    public void GeneralCrixMadineDoesNotAddToImmunityToAttritionWhileAtAnotherSite() {
        var scn = GetScenario();
        //test1: another site
        //test2: the opponent's war room
        var madine = scn.GetLSCard("madine");
        var scout = scn.GetLSCard("scout");
        var luke = scn.GetLSCard("luke");
        var warroomdark = scn.GetDSCard("warroomdark");

        scn.StartGame();
        scn.MoveLocationToTable(warroomdark);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, scout);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), madine);
        assertEquals(5, ImmuneToAttritionLessThan(scn, luke), scn.epsilon); //test1
        scn.MoveCardsToLocation(warroomdark, madine);
        assertEquals(5, ImmuneToAttritionLessThan(scn, luke), scn.epsilon); //test2
    }
}
