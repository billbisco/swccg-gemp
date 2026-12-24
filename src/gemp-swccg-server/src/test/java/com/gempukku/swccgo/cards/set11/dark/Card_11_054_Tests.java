package com.gempukku.swccgo.cards.set11.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_054_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quiGon", "11_10");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("tatooine", "1_289");
                }},
                20,
                20,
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
    public void DarthMaulStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("maul").getBlueprint();

        assertEquals("Darth Maul", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SITH);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DarthMaulDeploysForTwoLessToTatooine() {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(maul);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(maul);
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, maul);
        assertEquals(force - 6, scn.GetDSForcePileCount());
    }

    @Test
    public void DarthMaulDeploysForEightElsewhere() {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(maul);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(maul);
        scn.DSChooseCard(lsSite);
        scn.PassAllResponses();
        assertAtLocation(lsSite, maul);
        assertEquals(force - 8, scn.GetDSForcePileCount());
    }

    @Test
    public void DarthMaulDuelsJediPresentForOneForceAndLoserIsLost() {
        var scn = GetScenario();
        var quiGon = scn.GetLSCard("quiGon");
        var maul = scn.GetDSCard("maul");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: 7 + 6 against 1 + 0
        scn.MoveCardsToLocation(lsSite, maul, quiGon);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(0);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(maul, "Duel");
        scn.DSChooseCard(quiGon);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(7);
        scn.PassAllResponsesUntil("Choose Control action");
        assertInZone(Zone.TOP_OF_LOST_PILE, quiGon); //test1
        assertAtLocation(lsSite, maul);
    }

    @Test
    public void DarthMaulIsLostWhenLosingDuel() {
        var scn = GetScenario();
        var quiGon = scn.GetLSCard("quiGon");
        var maul = scn.GetDSCard("maul");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, maul, quiGon);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(7);
        scn.DSUseCardAction(maul, "Duel");
        scn.DSChooseCard(quiGon);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(0);
        scn.PassAllResponsesUntil("Choose Control action");
        assertTrue(scn.GetDSLostPile().contains(maul));
        assertAtLocation(lsSite, quiGon);
    }

    @Test
    public void DarthMaulMayNotDuelCharacterWhoIsNotJediNorJediElsewhere() {
        var scn = GetScenario();
        var quiGon = scn.GetLSCard("quiGon");
        var luke = scn.GetLSCard("luke");
        var maul = scn.GetDSCard("maul");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, maul, luke);
        scn.MoveCardsToLocation(dsSite, quiGon);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(maul, "Duel"));
    }

    @Test
    public void DarthMaulMakesOpponentsTotalAbilityZeroUnlessCharacterOfAbilityMoreThanThree() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var maul = scn.GetDSCard("maul");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: abilities 3 and 1; test2: with ability 4 there; test3: elsewhere
        scn.MoveCardsToLocation(lsSite, maul, leia, rebel);
        assertEquals(0, scn.GetLSAbilityAtLocation(lsSite)); //test1
        scn.MoveCardsToLocation(lsSite, luke);
        assertEquals(8, scn.GetLSAbilityAtLocation(lsSite)); //test2
        scn.MoveCardsToLocation(dsSite, luke, leia);
        assertEquals(7, scn.GetLSAbilityAtLocation(dsSite)); //test3
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), maul), scn.epsilon);
    }
}
