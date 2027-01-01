package com.gempukku.swccgo.cards.set107.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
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

/** Sarlacc */
public class Card_107_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corellian", "2_6"); // Corellian
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("card", "107_5"); // Sarlacc
                    put("greatPit", "6_170"); // Tatooine: Great Pit Of Carkoon
                    put("abyssin", "6_91"); // Abyssin
                    put("greedo", "2_89"); // Greedo
                    put("defel", "2_87"); // Defel
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SarlaccStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sarlacc", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(0, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.CREATURE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ANCIENT_DESERT);
        }});
    }

    @Test
    public void SarlaccHasDefenseValueTwelve() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("greatPit"));
        scn.MoveCardsToLocation(scn.GetDSCard("greatPit"), scn.GetDSCard("card"));
        assertEquals(12, scn.GetDefense(scn.GetDSCard("card")));
    }

    @Test
    public void SarlaccDeploysOnlyToGreatPitOfCarkoon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("greatPit"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("greatPit"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("greatPit"), scn.GetDSCard("card"));
        assertEquals(4, force - scn.GetDSForcePileCount());
    }

    /** Sarlacc attacks Obi-Wan (power 5) in Dark Side's battle phase and draws this destiny. */
    private VirtualTableScenario AttackObiWan(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("greatPit"));
        scn.MoveCardsToLocation(scn.GetDSCard("greatPit"), scn.GetDSCard("card"), scn.GetDSCard("abyssin"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareDSDestiny(destiny);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Initiate attack");
        scn.DSChoose("Light side");
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponsesUntil("Do you want to draw 1 destiny?");
        scn.LSChooseNo();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void SarlaccFerocityIsFourPlusDestiny() {
        var equal = AttackObiWan(1); // 4 + 1 = 5
        assertAtLocation(equal.GetDSCard("greatPit"), equal.GetLSCard("obiwan"));
        var greater = AttackObiWan(2); // 4 + 2 > 5
        assertInZone(Zone.OUT_OF_PLAY, greater.GetLSCard("obiwan"));
    }

    @Test
    public void SarlaccDoesNotRetrieveForceWhenItEatsACharacterThatIsNotACaptive() {
        var scn = AttackObiWan(2);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obiwan"));
        assertEquals(3, scn.GetDSLostPileCount());
    }

    /** Sarlacc eats a captive escorted by a stormtrooper; two of your aliens are here and one is at Marketplace. */
    private VirtualTableScenario EatCaptive() {
        var scn = GetScenario();
        var pit = scn.GetDSCard("greatPit");
        scn.StartGame();
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(pit, scn.GetDSCard("card"), scn.GetDSCard("abyssin"), scn.GetDSCard("greedo"), scn.GetDSFiller(1), scn.GetLSCard("corellian"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("defel"));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetDSFiller(5));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(pit, "attack captive");
        scn.DSChooseCard(scn.GetLSFiller(1));
        for (int i = 0; i < 30 && !scn.DSDecisionAvailable("eaten"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void SarlaccEatingACaptiveMayRetrieveOneForceForEachOfYourAliensHere() {
        var scn = EatCaptive();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Retrieve 2 Force");
        scn.PassAllResponses();
        assertEquals(4 - 2, scn.GetDSLostPileCount());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSFiller(1));
    }

    @Test
    public void SarlaccRetrievalIsOptional() {
        var scn = EatCaptive();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.DSDecline();
        scn.PassAllResponses();
        assertEquals(4, scn.GetDSLostPileCount());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSFiller(1));
    }
}
