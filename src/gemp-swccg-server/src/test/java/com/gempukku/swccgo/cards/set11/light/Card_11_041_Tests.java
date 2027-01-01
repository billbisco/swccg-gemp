package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("surprises", "11_41");
                    put("luke", "1_19");
                    put("lukesaber", "9_90");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("vadersaber", "1_324");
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
    public void YoullFindImFullOfSurprisesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("surprises").getBlueprint();

        assertEquals("You'll Find I'm Full Of Surprises", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side starts the duel in their control phase. Luke is power 3 and Vader is power 6. */
    private void StartDuel(VirtualTableScenario scn) {
        var surprises = scn.GetLSCard("surprises");
        scn.LSPlayCard(surprises);
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponsesUntil("Choose Control action or Pass");
    }

    /** Luke and Vader are at the same site. */
    private void Setup(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("surprises"));
        scn.EnsureLSForcePile(1);
    }

    private void EmptyLSReserveDeck(VirtualTableScenario scn) {
        while (scn.GetLSReserveDeckCount() > 0) {
            scn.MoveCardsToTopOfLSUsedPile(scn.GetTopOfLSReserveDeck());
        }
    }

    private void EmptyDSReserveDeck(VirtualTableScenario scn) {
        while (scn.GetDSReserveDeckCount() > 0) {
            scn.MoveCardsToTopOfDSUsedPile(scn.GetTopOfDSReserveDeck());
        }
    }

    @Test
    public void YoullFindImFullOfSurprisesPlacesVaderOutOfPlayWhenLukeWins() {
        var scn = GetScenario();
        //test1: 3 + 7 against 6 + 1 + 2, so Vader is placed out of play
        //test2: 1 Force is used, and it is a Lost Interrupt
        var surprises = scn.GetLSCard("surprises");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(7);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        StartDuel(scn);
        assertInZone(Zone.OUT_OF_PLAY, vader); //test1
        assertAtLocation(scn.GetDSStartingLocation(), luke);
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
        assertInZone(Zone.TOP_OF_LOST_PILE, surprises);
    }

    @Test
    public void YoullFindImFullOfSurprisesPlacesLukeOutOfPlayWhenVaderWinsWithTwoDestinies() {
        var scn = GetScenario();
        //test1: 3 + 7 against 6 + 1 + 4: only the second Dark destiny makes Vader win
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(7);
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(1);
        StartDuel(scn);
        assertInZone(Zone.OUT_OF_PLAY, luke); //test1
        assertAtLocation(scn.GetDSStartingLocation(), vader);
    }

    @Test
    public void YoullFindImFullOfSurprisesHasNoLoserOnATie() {
        var scn = GetScenario();
        //test1: 3 + 7 against 6 + 1 + 3
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(7);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(1);
        StartDuel(scn);
        assertAtLocation(scn.GetDSStartingLocation(), luke, vader); //test1
    }

    @Test
    public void YoullFindImFullOfSurprisesAddsTwoToPowerOfLukeArmedWithLightsaber() {
        var scn = GetScenario();
        //test1: 3 + 2 + 7 against 6 + 1 + 4
        var luke = scn.GetLSCard("luke");
        var lukesaber = scn.GetLSCard("lukesaber");
        var vader = scn.GetDSCard("vader");

        Setup(scn);
        scn.AttachCardsTo(luke, lukesaber);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(7);
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(1);
        StartDuel(scn);
        assertInZone(Zone.OUT_OF_PLAY, vader); //test1
        assertAtLocation(scn.GetDSStartingLocation(), luke);
    }

    @Test
    public void YoullFindImFullOfSurprisesAddsTwoToPowerOfVaderArmedWithLightsaber() {
        var scn = GetScenario();
        //test1: 3 + 7 against 6 + 2 + 1 + 2
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var vadersaber = scn.GetDSCard("vadersaber");

        Setup(scn);
        scn.AttachCardsTo(vader, vadersaber);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(7);
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(1);
        StartDuel(scn);
        assertInZone(Zone.OUT_OF_PLAY, luke); //test1
    }

    @Test
    public void YoullFindImFullOfSurprisesMakesDarkSideLoseTheDuelWhenAllTheirDestinyDrawsFail() {
        var scn = GetScenario();
        //test1: 3 + 1 is less than 6, but Dark Side has no duel destiny
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        EmptyDSReserveDeck(scn);
        StartDuel(scn);
        assertInZone(Zone.OUT_OF_PLAY, vader); //test1
        assertAtLocation(scn.GetDSStartingLocation(), luke);
    }

    @Test
    public void YoullFindImFullOfSurprisesMakesLightSideLoseTheDuelWhenTheirDestinyDrawFails() {
        var scn = GetScenario();
        //test1: Luke with a lightsaber and Vader without destiny above 0 would tie or lose 5 to 6
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(0);
        EmptyLSReserveDeck(scn);
        StartDuel(scn);
        assertInZone(Zone.OUT_OF_PLAY, luke); //test1
        assertAtLocation(scn.GetDSStartingLocation(), vader);
    }

    @Test
    public void YoullFindImFullOfSurprisesHasNoResultWhenDestinyDrawsOfBothPlayersFail() {
        var scn = GetScenario();
        var surprises = scn.GetLSCard("surprises");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        EmptyDSReserveDeck(scn);
        EmptyLSReserveDeck(scn);
        StartDuel(scn);
        assertAtLocation(scn.GetDSStartingLocation(), luke, vader);
        assertInZone(Zone.TOP_OF_LOST_PILE, surprises);
    }

    @Test
    public void YoullFindImFullOfSurprisesRequiresLukeAndVaderPresentAtSameSite() {
        var scn = GetScenario();
        var surprises = scn.GetLSCard("surprises");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, trooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLSHand(surprises);
        scn.EnsureLSForcePile(1);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(surprises));
    }

    @Test
    public void YoullFindImFullOfSurprisesCannotBePlayedWithoutForce() {
        var scn = GetScenario();
        var surprises = scn.GetLSCard("surprises");

        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(surprises));
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(surprises));
    }
}
