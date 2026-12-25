package com.gempukku.swccgo.cards.set701.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.TableStepper.offeredUntil;
import static com.gempukku.swccgo.cards.textstates.TableStepper.step;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Imperial Domination (V) (Virtual Set 1), replaced by Imperial Enforcement in 2020: 701_201030, PC image of 8 July 2018. */
public class Card_701_201030_Tests {
    private static final String REDRAW = "Take destiny card into hand and cause re-draw";

    private VirtualTableScenario Start() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("domination", "701_201030");
                    put("domination2", "701_201030");
                    put("vader", "1_168"); // Darth Vader (Imperial, ability 6)
                    put("storm", "1_194"); // Stormtrooper (Imperial)
                    put("lost", "1_194"); // Stormtrooper in Lost Pile
                    put("comlink", "1_201");
                    put("baba", "1_190"); // Ponda Baba (alien)
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        return scn;
    }

    @Test
    public void ImperialDominationVirtualSetOneStatsAreCorrect() {
        var scn = Start();
        var card = scn.GetDSCard("domination").getBlueprint();
        assertEquals("Imperial Domination", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertNull(card.getTextState());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(ExpansionSet.VIRTUAL_MODERN_REPLACED, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals("When Vader's forces impose the New Order upon a region, Rebel resources and lifelines are quickly eliminated.", card.getLore());
        assertEquals("Deploy on table. Lost if your non-Imperial character (or starship) on table. Unless you occupy fewer locations than opponent: if you win a battle, retrieve an Imperial; and, during battle, may take an Imperial just drawn for destiny into hand to cancel and redraw that destiny. [Immune to Alter.]", card.getGameText());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ImperialDominationVirtualSetOneDeploysOnTableTwice() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("domination"), scn.GetDSCard("domination2"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("domination"));
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("domination2"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("domination"), scn.GetDSCard("domination2"));
    }

    @Test
    public void ImperialDominationVirtualSetOneIsLostWithYourNonImperialCharacter() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("domination"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("domination"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("baba"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.gameState().getLostPile(scn.DS).contains(scn.GetDSCard("domination")));
    }

    /** Vader battles the Rebel Trooper with these cards on top of Reserve Deck; is the redraw offered? */
    private boolean RedrawOffered(VirtualTableScenario scn, String drawn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("domination"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(2);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(drawn));
        return offeredUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("domination"), REDRAW, () -> !scn.IsActiveBattle() || scn.IsReachedDamageSegment());
    }

    @Test
    public void ImperialDominationVirtualSetOneRedrawsAnImperialAndRetrievesAnImperialOnWinning() {
        var scn = Start();
        assertTrue(RedrawOffered(scn, "storm"));
        scn.DSUseCardAction(scn.GetDSCard("domination"), REDRAW);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetDSCard("storm"));
        for (int i = 0; i < 80 && scn.gameState().getLostPile(scn.DS).contains(scn.GetDSCard("lost")); ++i) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("lost"))) scn.DSChooseCard(scn.GetDSCard("lost"));
            else step(scn);
        }
        assertTrue(scn.gameState().getUsedPile(scn.DS).contains(scn.GetDSCard("lost")));
    }

    @Test
    public void ImperialDominationVirtualSetOneDoesNotRedrawAnotherCard() {
        assertFalse(RedrawOffered(Start(), "comlink"));
    }
}
