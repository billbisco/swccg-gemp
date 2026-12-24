package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_159_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("enemyGuard", "12_3");
                    put("sense", "1_109");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("delegates", "12_159");
                    put("senate", "12_167");
                    put("guard", "12_100");
                    put("awayGuard", "12_100");
                    put("senator", "12_110");
                    put("senator2", "12_123");
                    put("lost1", "1_194");
                    put("lost2", "1_194");
                    put("lost3", "1_194");
                    put("delegates2", "12_159");
                    put("trooper", "1_194");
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

    private VirtualTableScenario setup(boolean modified, boolean guardAtSenate) {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToDSTurn(Phase.ACTIVATE);
        var senate = scn.GetDSCard("senate");
        var delegates = scn.GetDSCard("delegates");
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetDSCard("senator"), scn.GetDSCard("senator2"), scn.GetLSCard("enemyGuard"));
        scn.MoveCardsToLocation(guardAtSenate ? senate : scn.GetDSStartingLocation(), scn.GetDSCard("guard"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("awayGuard"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"), scn.GetDSCard("lost3"));
        scn.MoveCardsToHand(delegates);
        if (modified)
            scn.ApplyAdHocModifier(new ModifyGameTextModifier(senate, Filters.title("Squabbling Delegates"),
                    ModifyGameTextType.LEGACY__SQUABBLING_DELEGATES__SENATORS_ARE_CORUSCANT_GUARDS));
        scn.SkipToPhase(Phase.DEPLOY);
        if (modified)
            assertTrue(scn.game().getModifiersQuerying().hasGameTextModification(scn.gameState(), delegates,
                    ModifyGameTextType.LEGACY__SQUABBLING_DELEGATES__SENATORS_ARE_CORUSCANT_GUARDS));
        return scn;
    }

    @Test
    public void SquabblingDelegatesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("delegates").getBlueprint();
        
        assertEquals("Squabbling Delegates", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SquabblingDelegatesNormallyRetrievesForSenatorsInsteadOfGuards() {
        var scn = setup(false, true);
        int before = scn.GetDSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("delegates"), "Retrieve 2 Force");
        scn.PassAllResponses();
        assertEquals(before - 2, scn.GetDSLostPileCount());
    }

    @Test
    public void SquabblingDelegatesModifiedRetrievesOnlyForYourGuardsAtSenate() {
        var scn = setup(true, true);
        int before = scn.GetDSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("delegates"), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(before - 1, scn.GetDSLostPileCount());
    }

    @Test
    public void SquabblingDelegatesModifiedDoesNotRetrieveForSenatorsOrGuardsElsewhere() {
        var scn = setup(true, false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("delegates"), "Retrieve"));
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("delegates"), "Take card"));
    }

    @Test
    public void SquabblingDelegatesTakesASenatorOrCoruscantGuardIntoHand() {
        var scn = GetScenario();

        var delegates = scn.GetDSCard("delegates");
        var senator = scn.GetDSCard("senator");
        var guard = scn.GetDSCard("guard");

        scn.StartGame();
        scn.MoveCardsToDSHand(delegates);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(senator, guard, scn.GetDSCard("trooper"));
        scn.DSPlayCard(delegates, "Take card");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(senator, guard));
        scn.DSChooseCard(guard);
        scn.PassAllResponses();
        assertInHand(guard);
        assertInZone(Zone.TOP_OF_USED_PILE, delegates);
    }

    @Test
    public void SquabblingDelegatesRetrievesOnlyOncePerGameAndIsThenImmuneToSense() {
        var scn = setup(false, true);
        //test1: Light Side may not Sense the retrieval
        //test2: a second copy may no longer retrieve but may still take a card into hand
        //test3: Light Side may Sense that

        var delegates = scn.GetDSCard("delegates");
        var delegates2 = scn.GetDSCard("delegates2");
        var sense = scn.GetLSCard("sense");

        scn.MoveCardsToDSHand(delegates2);
        scn.MoveCardsToLSHand(sense);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.DSPlayCard(delegates, "Retrieve 2 Force");
        assertFalse(scn.LSCardPlayAvailable(sense)); //test1
        scn.PassAllResponses();

        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(delegates2, "Retrieve")); //test2
        scn.DSPlayCard(delegates2, "Take card"); //test2
        assertTrue(scn.LSCardPlayAvailable(sense)); //test3
    }
}
