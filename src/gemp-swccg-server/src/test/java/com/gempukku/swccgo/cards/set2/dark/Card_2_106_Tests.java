package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Trooper Davin Felth */
public class Card_2_106_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fire", "1_80");
                    put("r2", "2_14");
                }},
                new HashMap<>() {{
                    put("card", "2_106");
                    put("look", "1_259");
                    put("blaster", "1_317");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TrooperDavinFelthStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Trooper Davin Felth", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.A_NEW_HOPE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SANDTROOPER);
        }});
    }

    /** Plays Look Sir, Droids with Trooper Davin Felth at Tatooine or at Cloud City. */
    private VirtualTableScenario GetLookSirDroids(boolean onTatooine) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(onTatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("look"));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("r2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("look"), "Used Pile");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard("r2"));
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        for (int i = 0; i < 6 && scn.GetCurrentDecision().getText().contains("Choose card to put on"); i++) {
            scn.PlayerDecided(scn.GetDecidingPlayer(), scn.GetAwaitingDecisionParams(scn.GetDecidingPlayer()).get("cardId")[0]);
            scn.PassAllResponses();
        }
        return scn;
    }

    @Test
    public void TrooperDavinFelthMakesLookSirDroidsUsedInterruptOnlyWhileOnTatooine() {
        var scn = GetLookSirDroids(true);
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("look")));
        scn = GetLookSirDroids(false);
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("look")));
    }

    /** Light Side plays Friendly Fire (destiny 1) at a battle against three stormtroopers, one of them armed. */
    private VirtualTableScenario GetFriendlyFire(boolean withFelth) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), withFelth ? scn.GetDSCard("card") : scn.GetDSCard("trooper3"), scn.GetLSFiller(1));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("fire"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(scn.GetLSCard("fire"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("fire"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void TrooperDavinFelthLetsOpponentSelectTargetOfFriendlyFireAtSameSite() {
        var scn = GetFriendlyFire(true);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetDSCard("card")));
        scn.LSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
        scn = GetFriendlyFire(false);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3")));
    }
}
