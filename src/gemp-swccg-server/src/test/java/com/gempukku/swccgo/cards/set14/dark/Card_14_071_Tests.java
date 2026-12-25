package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** 3B3-21 */
public class Card_14_071_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "14_71"); // 3B3-21
                    put("droid", "14_72"); // 3B3-888
                    put("droid2", "14_70"); // 3B3-1204
                    put("trooper", "1_194"); // Stormtrooper
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Droid3B321StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("3B3-21", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.PRESENCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFANTRY_BATTLE_DROID);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BATTLE);
        }});
    }
    /** Light Side initiates battle at 3B3-21's site; two battle droids are among the top four cards of Reserve Deck. */
    private VirtualTableScenario GetBattle() {
        return GetBattle(9, 20);
    }

    private VirtualTableScenario GetBattle(int force, int maxReserve) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(9);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("motti"), scn.GetDSCard("trooper"), scn.GetDSCard("droid2"), scn.GetDSCard("droid"));
        if (scn.GetDSForcePileCount() > force)
            scn.DrainDSForcePileTo(force);
        while (scn.GetDSReserveDeckCount() > maxReserve)
            scn.MoveCardsToTopOfDSLostPile((PhysicalCardImpl) scn.GetDSReserveDeck().get(scn.GetDSReserveDeckCount() - 1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.LSPass();
        return scn;
    }

    @Test
    public void Droid3B321UsesForceToRevealTopCardsDeployingBattleDroidsFreeAndLosingOthers() {
        var scn = GetBattle();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Reveal cards from Reserve Deck");
        assertEquals(4, scn.DSGetChoiceMax());
        scn.DSDecided(3);
        scn.PassAllResponsesUntil("Top cards of Reserve Deck");
        assertEquals(force - 3, scn.GetDSForcePileCount());
        scn.LSDismissRevealedCards();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("droid"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("droid2"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"), scn.GetDSCard("droid2"));
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("trooper"));
        assertInZone(Zone.TOP_OF_RESERVE_DECK, scn.GetDSCard("motti"));
    }

    @Test
    public void Droid3B321MayDeclineToReveal() {
        var scn = GetBattle();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Reveal cards"));
        int reserve = scn.GetDSReserveDeckCount();
        scn.PassAllResponses();
        assertEquals(reserve, scn.GetDSReserveDeckCount());
    }

    @Test
    public void Droid3B321MayNotRevealWhenOwnerInitiatesBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertFalse(scn.ActionAvailable(scn.GetDecidingPlayer(), scn.GetDSCard("card"), "Reveal"));
    }

    @Test
    public void Droid3B321RevealsNoMoreCardsThanForceAvailable() {
        var scn = GetBattle(2, 20);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Reveal cards from Reserve Deck");
        assertEquals(1, scn.DSGetChoiceMin());
        assertEquals(2, scn.DSGetChoiceMax());
    }

    @Test
    public void Droid3B321RevealsNoMoreCardsThanReserveDeckHolds() {
        var scn = GetBattle(9, 3);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Reveal cards from Reserve Deck");
        assertEquals(3, scn.DSGetChoiceMax());
    }

    @Test
    public void Droid3B321LosesRevealedBattleDroidThatIsNotDeployed() {
        var scn = GetBattle();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Reveal cards from Reserve Deck");
        scn.DSDecided(1);
        scn.PassAllResponsesUntil("Top card");
        scn.LSDismissRevealedCards();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("droid")))
            scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("droid"));
    }
}
