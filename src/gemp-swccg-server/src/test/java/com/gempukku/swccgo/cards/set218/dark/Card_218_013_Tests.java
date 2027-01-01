package com.gempukku.swccgo.cards.set218.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ni Chuba Na?? (V) */
public class Card_218_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jarjar", "11_4"); // Jar Jar Binks
                }},
                new HashMap<>() {{
                    put("card", "218_13"); // Ni Chuba Na??
                    put("sebulba", "11_62"); // Sebulba
                    put("malastare", "12_168"); // Malastare
                    put("arena", "11_94"); // Tatooine: Podrace Arena
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NiChubaNaVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ni Chuba Na??", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Dark Side's deploy phase with this Effect on table and four cards on top of Reserve Deck. */
    private VirtualTableScenario GetDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("sebulba"), scn.GetDSCard("malastare"), scn.GetDSCard("arena"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void NiChubaNaVDeploysSebulbaFromReserveDeckOncePerGame() {
        var scn = GetDeployPhase();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy Sebulba");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("sebulba"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sebulba"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Deploy Sebulba"));
    }

    @Test
    public void NiChubaNaVDeploysMalastareOrPodraceArenaFromReserveDeckOncePerTurn() {
        var scn = GetDeployPhase();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy Malastare or Podrace Arena");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("malastare")));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("arena")));
    }

    @Test
    public void NiChubaNaVCancelsGameTextOfJarJarWhilePresentWithSebulba() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jarjar"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetLSCard("jarjar")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sebulba"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetLSCard("jarjar")));
    }
}
