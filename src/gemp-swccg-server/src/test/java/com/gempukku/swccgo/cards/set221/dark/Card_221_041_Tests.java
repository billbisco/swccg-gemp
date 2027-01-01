package com.gempukku.swccgo.cards.set221.dark;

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
import com.gempukku.swccgo.game.state.WhileInPlayData;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Vader's Obsession */
public class Card_221_041_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fury", "5_29"); // Uncontrollable Fury
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "221_41"); // Vader's Obsession
                    put("rots", "217_20"); // Revenge Of The Sith
                    put("vader", "1_168"); // Darth Vader
                    put("works", "216_4"); // Coruscant: The Works
                    put("mosEisley", "1_295"); // Tatooine: Mos Eisley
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
    public void VadersObsessionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Vader's Obsession", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void VadersObsessionTakesTheWorksIntoHandWhenVaderIsApprentice() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var works = scn.GetDSCard("works");
        var mosEisley = scn.GetDSCard("mosEisley");

        Setup(scn, "Vader");
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(works, mosEisley);
        scn.DSPlayCard(card, "The Works");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(works);
        scn.PassAllResponses();
        assertInHand(works);
    }

    @Test
    public void VadersObsessionCancelsUncontrollableFuryWhenVaderIsApprentice() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var fury = scn.GetLSCard("fury");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        Setup(scn, "Vader");
        scn.MoveCardsToLocation(dsSite, vader);
        scn.AttachCardsTo(vader, fury);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(card, "Uncontrollable Fury");
        scn.DSChooseCard(fury);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, fury);
    }

    @Test
    public void VadersObsessionMovesVaderToSiteYouDoNotOccupyAtStartOfYourBattlePhase() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var mosEisley = scn.GetDSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();

        Setup(scn, "Vader");
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, vader);
        scn.MoveCardsToLocation(mosEisley, luke);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassDeployActions();
        scn.DSPlayCard(card);
        scn.DSChooseCard(vader);
        scn.DSChooseCard(mosEisley);
        scn.PassAllResponses();
        assertAtLocation(mosEisley, vader);
    }

    @Test
    public void VadersObsessionCannotBePlayedWhenVaderIsNotApprentice() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var fury = scn.GetLSCard("fury");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        Setup(scn, "Maul");
        scn.MoveCardsToLocation(dsSite, vader);
        scn.AttachCardsTo(vader, fury);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(card));
    }

    private void Setup(VirtualTableScenario scn, String apprentice) {
        var rots = scn.GetDSCard("rots");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(rots);
        rots.setWhileInPlayData(new WhileInPlayData(apprentice));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
    }
}
