package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Tawss Khaa */
public class Card_7_044_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_44"); // Tawss Khaa
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("vader", "1_168"); // Darth Vader
                    put("djas", "1_171"); // Djas Puhr
                    put("boba", "15_157"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TawssKhaaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tawss Khaa", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        assertEquals(Species.NIMBANEL, card.getSpecies());
    }

    /** Your turn: you initiate a battle with Tawss Khaa and Obi-Wan against the given character. */
    private VirtualTableScenario GetBattleInitiated(String opponent) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard("obi"), scn.GetDSCard(opponent));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void TawssKhaaRetrievesOneForceWhenYouPredictTheWinnerCorrectly() {
        var scn = GetBattleInitiated("motti");
        scn.LSChoose("Light side");
        scn.PassAllResponses();
        int life = scn.GetLSLifeForceRemaining();
        scn.SkipToEndOfPowerSegment(false);
        scn.PassAllResponses();
        assertTrue(scn.LSWonBattle());
        assertEquals(0, scn.GetLSLostPileCount());
        assertEquals(life + 1, scn.GetLSLifeForceRemaining());
    }
    @Test
    public void TawssKhaaMakesYouLoseOneForceWhenYouPredictTheWinnerIncorrectly() {
        var scn = GetBattleInitiated("motti");
        scn.LSChoose("Dark side");
        scn.PassAllResponses();
        scn.SkipToEndOfPowerSegment(false);
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.LSWonBattle());
        assertEquals(2, scn.GetLSLostPileCount());
    }

    @Test
    public void TawssKhaaMakesNoPredictionWhenOpponentInitiatesBattleOrBattleIsElsewhere() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard("obi"), scn.GetDSCard("motti"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    private int GetPowerWith(String character, boolean sameSite) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(sameSite ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetDSCard(character));
        return scn.GetPower(scn.GetLSCard("card"));
    }

    @Test
    public void TawssKhaaIsPowerPlusThreeWhenPresentWithOpponentsAlienOfAbilityGreaterThanThree() {
        assertEquals(3 + 3, GetPowerWith("djas", true));
        assertEquals(3, GetPowerWith("djas", false));
        assertEquals(3, GetPowerWith("boba", true));
        assertEquals(3, GetPowerWith("vader", true));
    }

    @Test
    public void TawssKhaaIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }
}
