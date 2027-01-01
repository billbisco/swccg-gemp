package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** R2-D2 (Artoo-Detoo) */
public class Card_2_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_14"); // R2-D2 (Artoo-Detoo)
                    put("red5", "2_71"); // Red 5
                    put("gold1", "1_141"); // Gold 1
                    put("red5Pilot", "1_27"); // Rebel Pilot
                    put("gold1Pilot", "1_27"); // Rebel Pilot
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void R2D2ArtooDetooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("R2-D2 (Artoo-Detoo)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.R2D2);
        }});
        assertEquals(5, card.getAlternateDestiny(), scn.epsilon);
    }

    @Test
    public void R2D2ArtooDetooAddsThreeToRedFiveAndTwoToOtherStarfighters() {
        for (String name : new String[] {"red5", "gold1"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            var starship = scn.GetLSCard(name);
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), starship);
            scn.BoardAsPilot(starship, scn.GetLSCard(name + "Pilot"));
            int hyperspeed = scn.GetHyperspeed(starship);
            int power = scn.GetPower(starship);
            int maneuver = scn.GetManeuver(starship);
            scn.BoardAsPassenger(starship, scn.GetLSCard("card"));
            int bonus = name.equals("red5") ? 3 : 2;
            assertEquals(power + bonus, scn.GetPower(starship));
            assertEquals(maneuver + bonus, scn.GetManeuver(starship));
            assertEquals(hyperspeed + bonus, scn.GetHyperspeed(starship));
        }
    }

    /** Dark Side draws the given battle destiny at Marketplace while R2-D2 is at Chasm Walkway (Scomp link) or at Marketplace (none). */
    private VirtualTableScenario GetDestinyDrawn(boolean scompLink, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"), scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scompLink ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses") && !IsActionOffered(scn); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private boolean IsActionOffered(VirtualTableScenario scn) {
        return scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("card"));
    }
    @Test
    public void R2D2ArtooDetooMayActivateForceWhenAtScompLinkAndOpponentDrawsOneToThree() {
        for (int destiny : new int[] {1, 3}) {
            var scn = GetDestinyDrawn(true, destiny);
            int force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(scn.GetLSCard("card"), "Activate");
            scn.PassAllResponses();
            assertEquals(force + 1, scn.GetLSForcePileCount());
        }
    }
    @Test
    public void R2D2ArtooDetooMayDrawTopCardOfReserveDeckWhenAtScompLinkAndOpponentDrawsFourToSix() {
        for (int destiny : new int[] {4, 6}) {
            var scn = GetDestinyDrawn(true, destiny);
            var top = scn.GetTopOfLSReserveDeck();
            scn.LSUseCardAction(scn.GetLSCard("card"), "Draw top card");
            scn.PassAllResponses();
            assertInHand(top);
        }
    }
    @Test
    public void R2D2ArtooDetooDoesNothingForOtherDestiniesOrAwayFromScompLink() {
        assertFalse(IsActionOffered(GetDestinyDrawn(true, 0)));
        assertFalse(IsActionOffered(GetDestinyDrawn(true, 7)));
        assertFalse(IsActionOffered(GetDestinyDrawn(false, 3)));
    }
}
