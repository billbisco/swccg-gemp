package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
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

/** Rabin */
public class Card_8_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_25"); // Rabin
                    put("forest", "8_72"); // Endor: Dense Forest
                    put("trail", "8_75"); // Endor: Hidden Forest Trail
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("bubo", "6_138"); // Bubo
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RabinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Rabin", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(0, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THIEF);
        }});
        assertEquals(Species.EWOK, card.getSpecies());
    }

    @Test
    public void RabinDeploysOnlyOnEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveLocationToTable(scn.GetLSCard("trail"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("forest"), scn.GetLSCard("trail")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
    }

    @Test
    public void RabinIsPowerAndForfeitPlusOneForEachLightSideIconAtSameEndorSite() {
        var scn = GetScenario();
        var rabin = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), rabin);
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("forest")));
        assertEquals(0 + 2, scn.GetPower(rabin));
        assertEquals(1 + 2, scn.GetForfeit(rabin));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rabin);
        assertTrue(scn.GetLSIconsOnLocation(scn.GetLSStartingLocation()) > 0);
        assertEquals(0, scn.GetPower(rabin));
        assertEquals(1, scn.GetForfeit(rabin));
    }

    /** Bubo (defense value 5) attacks at Dense Forest, where this Light Side character is. */
    private VirtualTableScenario GetAttackScenario(String target) {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.SkipToLSTurn();
        scn.MoveCardsToLocation(forest, scn.GetDSCard("bubo"), scn.GetLSCard(target));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSCard("bubo"), "attack");
        return scn;
    }

    private void PassUntilRabinMay(VirtualTableScenario scn, String action) {
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), action)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void RabinIsPowerPlusTwoAndMayAddOneDestinyWhenBeingAttacked() {
        var scn = GetAttackScenario("card");
        PassUntilRabinMay(scn, "Add one destiny");
        assertEquals(2 + 2, scn.GetPower(scn.GetLSCard("card")));
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add one destiny");
        for (int i = 0; i < 40 && !scn.LSDecisionAvailable("Do you want to draw 1 destiny?"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("forest"), scn.GetLSCard("card")); // Bubo's total of 4 does not exceed 4 + 2
    }

    @Test
    public void RabinMayNotAddASecondDestinyInTheSameAttack() {
        var scn = GetAttackScenario("card");
        PassUntilRabinMay(scn, "Add one destiny");
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add one destiny");
        scn.DSPass();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void RabinMaySubstituteForACharacterJustSelectedToBeAttacked() {
        var scn = GetAttackScenario("han");
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("card")); // arrives after Han was selected at random
        PassUntilRabinMay(scn, "Substitute for creature attack");
        scn.LSUseCardAction(scn.GetLSCard("card"), "Substitute for creature attack");
        scn.PassAllResponses();
        assertTrue(scn.gameState().isParticipatingInAttack(scn.GetLSCard("card")));
        assertFalse(scn.gameState().isParticipatingInAttack(scn.GetLSCard("han")));
    }

    @Test
    public void RabinNeedNotSubstituteForTheCharacterSelected() {
        var scn = GetAttackScenario("han");
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"));
        PassUntilRabinMay(scn, "Substitute for creature attack");
        scn.PassAllResponses();
        assertTrue(scn.gameState().isParticipatingInAttack(scn.GetLSCard("han")));
        assertFalse(scn.gameState().isParticipatingInAttack(scn.GetLSCard("card")));
    }

    @Test
    public void RabinIsPowerPlusTwoAndMayAddOneDestinyWhenAttacking() {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(forest, scn.GetDSCard("bubo"), scn.GetLSCard("card"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(2, scn.GetPower(scn.GetLSCard("card")));
        scn.LSUseCardAction(forest, "attack");
        PassUntilRabinMay(scn, "Add one destiny");
        assertEquals(2 + 2, scn.GetPower(scn.GetLSCard("card")));
        scn.PrepareLSDestiny(6); // 4 + 6 > 9, Bubo's total
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add one destiny");
        for (int i = 0; i < 40 && !scn.LSDecisionAvailable("Do you want to draw 1 destiny?"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("bubo"));
    }
}
