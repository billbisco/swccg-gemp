package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Fall Of The Empire */
public class Card_5_046_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_46"); // Fall Of The Empire
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("leia", "1_17"); // Leia Organa
                    put("vane", "5_30"); // Weather Vane
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("dining", "5_168"); // Cloud City: Dining Room
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FallOfTheEmpireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Fall Of The Empire", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Your turn: you win a battle at the site, fought without battle destiny, against the given characters, and the battle is about to end. */
    private void WinBattle(VirtualTableScenario scn, PhysicalCardImpl site, String yours, String... theirs) {
        scn.MoveCardsToLocation(site, scn.GetLSCard(yours));
        for (String name : theirs)
            scn.MoveCardsToLocation(site, scn.GetDSCard(name));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
    }

    private VirtualTableScenario GetCloudCityScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dining"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("dining"), scn.GetLSStartingLocation()));
        return scn;
    }

    @Test
    public void FallOfTheEmpireRelocatesOneOpponentsCharacterToAdjacentSiteAtEndOfBattleYouWon() {
        var scn = GetCloudCityScenario();
        WinBattle(scn, scn.GetLSStartingLocation(), "obi", "motti", "trooper");
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("motti"), scn.GetDSCard("trooper")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("obi")));
        scn.LSChooseCard(scn.GetDSCard("motti"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetDSCard("dining"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("dining"), scn.GetDSCard("motti"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("obi"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void FallOfTheEmpireRequiresYourCharacterOfAbilityGreaterThanThree() {
        var scn = GetCloudCityScenario();
        WinBattle(scn, scn.GetLSStartingLocation(), "leia", "trooper");
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertInHand(scn.GetLSCard("card"));
    }

    @Test
    public void FallOfTheEmpireMayNotBePlayedAtExteriorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("eisley"), scn.GetDSStartingLocation()));
        WinBattle(scn, scn.GetLSCard("eisley"), "obi", "motti");
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertInHand(scn.GetLSCard("card"));
    }

    @Test
    public void FallOfTheEmpireMayNotBePlayedWhenYouLostTheBattle() {
        var scn = GetCloudCityScenario();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("vader"), scn.GetDSCard("motti"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertInHand(scn.GetLSCard("card"));
    }

    @Test
    public void FallOfTheEmpireRelocatesCharacterToWeatherVaneInsteadWhenOnCloudCity() {
        var scn = GetCloudCityScenario();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("vane"));
        WinBattle(scn, scn.GetLSStartingLocation(), "obi", "motti");
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "adjacent site"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Weather Vane");
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("vane"), scn.GetDSCard("motti")));
    }

    @Test
    public void FallOfTheEmpireMayUseWeatherVaneWithoutAdjacentSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("vane"));
        WinBattle(scn, scn.GetLSStartingLocation(), "obi", "motti");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "adjacent site"));
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Weather Vane"));
    }

    @Test
    public void FallOfTheEmpireMayNotRelocateToWeatherVaneFromSiteThatIsNotOnCloudCity() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("vane"));
        WinBattle(scn, scn.GetLSCard("cantina"), "obi", "motti");
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "adjacent site"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Weather Vane"));
    }
}
