package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Knights Of The Old Republic */
public class Card_209_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "209_20"); // Knights Of The Old Republic
                    put("padawan", "200_2"); // Anakin Skywalker, Padawan Learner
                    put("quigon", "12_16"); // Master Qui-Gon
                    put("luke", "9_24"); // Luke Skywalker, Jedi Knight
                    put("saber", "11_49"); // Qui-Gon Jinn's Lightsaber
                    put("jedisaber", "1_155"); // Jedi Lightsaber
                    put("lost", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KnightsOfTheOldRepublicStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Knights Of The Old Republic", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private boolean MayMakePadawanStronger(String side, String companion) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("padawan"), side.equals("LS") ? scn.GetLSCard(companion) : scn.GetDSCard(companion));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.LSCardPlayAvailable(scn.GetLSCard("card"), "power +2");
    }

    @Test
    public void KnightsOfTheOldRepublicUsedNeedsPadawanPresentWithDarkJediOrEpisodeIJedi() {
        assertTrue(MayMakePadawanStronger("DS", "vader"));
        assertTrue(MayMakePadawanStronger("LS", "quigon"));
        assertFalse(MayMakePadawanStronger("LS", "luke"));
    }

    @Test
    public void KnightsOfTheOldRepublicUsedMakesPadawanPowerPlusTwoForRemainderOfTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("padawan"), scn.GetLSCard("quigon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int power = scn.GetPower(scn.GetLSCard("padawan"));
        scn.LSPlayCard(scn.GetLSCard("card"), "power +2");
        scn.LSChooseCard(scn.GetLSCard("padawan"));
        scn.PassAllResponses();
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("padawan")));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
        scn.SkipToDSTurn();
        assertEquals(power, scn.GetPower(scn.GetLSCard("padawan")));
    }

    @Test
    public void KnightsOfTheOldRepublicUsedDeploysEpisodeILightsaberFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("saber"), scn.GetLSCard("jedisaber"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Deploy [Episode I] lightsaber");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("saber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("quigon"), scn.GetLSCard("saber")));
    }

    @Test
    public void KnightsOfTheOldRepublicLostRetrievesPadawanOrEpisodeILightsaber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("saber"), scn.GetLSCard("lost"), scn.GetLSCard("jedisaber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"), "Retrieve");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("saber"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("saber"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
}
