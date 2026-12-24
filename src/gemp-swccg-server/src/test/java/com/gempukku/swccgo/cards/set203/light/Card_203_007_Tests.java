package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_203_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leslomy", "203_7");
                    put("falcon", "1_143"); // Millennium Falcon (a freighter)
                    put("xwing", "1_146"); // X-wing (not a freighter)
                    put("ellorrs", "203_4"); // Ellorrs Madak, Pilot Instructor
                    put("other", "1_28");
                    put("tibrin", "6_87"); // Tibrin
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("luke", "1_19"); // Luke Skywalker (ability 4)
                }},
                new HashMap<>() {{
                    put("faith", "1_217"); // I Find Your Lack Of Faith Disturbing
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LeslomyTacemaStatsAreCorrect() {
        /**
         * Title: Leslomy Tacema
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 1
         * Ability: 2
         * Forfeit: 3
         * Icons: Alien, Jabbas Palace, Pilot, Virtual Set 3
         * Keywords: Female, Smuggler
         * Species: Duros
         * Set: Virtual Set 3
         * Lore: Female Duros. Expert pilot. Helps run the docking facilities in Mos Eisley. Friends with Ellorrs Madak. Approves all cargo manifests. Forgiving of minor transgressions.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("leslomy").getBlueprint();

        assertEquals("Leslomy Tacema", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Female Duros. Expert pilot. Helps run the docking facilities in Mos Eisley. Friends with Ellorrs Madak. Approves all cargo manifests. Forgiving of minor transgressions.", card.getLore());
        assertEquals(Species.DUROS, card.getSpecies());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Aboard(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(ship));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("leslomy"));
        return scn;
    }

    @Test
    public void LeslomyTacemaAddsThreeToPowerAndOneToHyperspeedOfFreighterShePilots() {
        var scn = Aboard("falcon");
        assertEquals(3 + scn.GetLSCard("falcon").getBlueprint().getPower(), scn.GetPower(scn.GetLSCard("falcon")), scn.epsilon);
        assertEquals(1 + scn.GetLSCard("falcon").getBlueprint().getHyperspeed(), scn.GetHyperspeed(scn.GetLSCard("falcon")), scn.epsilon);
        scn = Aboard("xwing");
        assertEquals(3 + scn.GetLSCard("xwing").getBlueprint().getPower(), scn.GetPower(scn.GetLSCard("xwing")), scn.epsilon);
        assertEquals(scn.GetLSCard("xwing").getBlueprint().getHyperspeed(), scn.GetHyperspeed(scn.GetLSCard("xwing")), scn.epsilon);
    }

    private int AbilityWithLackOfFaith(boolean dockingBay, boolean leslomy) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        var site = dockingBay ? scn.GetLSCard("bay") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        if (leslomy) scn.MoveCardsToLocation(site, scn.GetLSCard("leslomy"));
        else scn.MoveCardsToLocation(site, scn.GetLSCard("other"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("faith"));
        return scn.GetLSAbilityAtLocation(site);
    }

    @Test
    public void LeslomyTacemaStopsYourTotalAbilityBeingReducedAtSameDockingBay() {
        //test1: at the docking bay; test2: at another site; test3: without her
        assertEquals(4 + 2, AbilityWithLackOfFaith(true, true)); //test1
        assertEquals(4 + 2 - 2, AbilityWithLackOfFaith(false, true)); //test2
        assertEquals(4 + 1 - 2, AbilityWithLackOfFaith(true, false)); //test3
    }

    @Test
    public void LeslomyTacemaDeploysCardWithEllorrsInTitleHereOncePerGame() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leslomy"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("leslomy"), "Deploy card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("ellorrs"), scn.GetLSCard("other"));
        scn.LSUseCardAction(scn.GetLSCard("leslomy"), "Deploy card");
        assertTrue(LSMayChoose(scn, "ellorrs"));
        assertTrue(LSOnlySees(scn, "other"));
        scn.LSChooseCard(scn.GetLSCard("ellorrs"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ellorrs"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("leslomy"), "Deploy card"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }
}
