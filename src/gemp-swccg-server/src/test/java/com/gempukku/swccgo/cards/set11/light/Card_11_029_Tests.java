package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** A Jedi's Resilience */
public class Card_11_029_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("saber", "1_157"); // Obi-Wan's Lightsaber
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("blaster", "1_152"); // Blaster
                    put("card", "11_29"); // A Jedi's Resilience
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("vsaber", "1_324"); // Vader's Lightsaber
                    put("circle", "1_271"); // The Circle Is Now Complete
                    put("emperor", "9_109"); // Emperor Palpatine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AJedisResilienceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("A Jedi's Resilience", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** The character is forfeited in a battle that Dark Side initiated. */
    private VirtualTableScenario Forfeit(String character, String weapon) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("vader"), scn.GetDSCard("emperor"));
        scn.AttachCardsTo(scn.GetLSCard(character), scn.GetLSCard(weapon));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard(character));
        return scn;
    }

    @Test
    public void AJedisResilienceTakesAJustLostCharacterArmedWithALightsaberIntoHand() {
        var scn = Forfeit("obi", "saber");
        scn.PassAllResponses();
        scn.LSDecided("temp0"); // the order of Obi-Wan and his weapon in the Lost Pile
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("obi"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void AJedisResilienceNeedsALightsaber() {
        var scn = Forfeit("obi", "blaster");
        scn.PassAllResponses();
        scn.LSDecided("temp0"); // the order of Obi-Wan and his weapon in the Lost Pile
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetLSCard("card")));
    }

    /** Vader duels Obi-Wan with The Circle Is Now Complete and wins: 1 Force cancels the duel. */
    @Test
    public void AJedisResilienceCancelsALostDuelThatOpponentInitiated() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("vsaber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(0);
        int life = scn.GetLSLifeForceRemaining();
        scn.DSPlayCard(scn.GetDSCard("circle"));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("vader"));
        assertInHand(scn.GetDSCard("circle"));
        assertEquals(life - 1, scn.GetLSLifeForceRemaining());
    }
}
