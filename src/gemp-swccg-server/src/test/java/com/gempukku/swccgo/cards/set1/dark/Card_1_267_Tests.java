package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertTrue;

public class Card_1_267_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shuffle", "1_115");
                    put("alter", "1_71");
                    put("alterer", "1_21");
                    put("bike", "8_83");
                    put("scout", "1_27");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("strong", "1_168");
                    put("weak", "1_194");
                    put("ownshuffle", "1_262");
                    put("effect", "1_210");
                    put("jundland", "1_293");
                }},
                10, 10,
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
    public void SenseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sense").getBlueprint();

        assertEquals("Sense", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("'I sense something. A presence I've not felt since...'", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
    }

    /** Opponent plays a shuffling Interrupt in their control phase and you answer with Sense. */
    private VirtualTableScenario senseTheShuffle(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("strong"), scn.GetDSCard("weak"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.MoveCardsToLSHand(scn.GetLSCard("shuffle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.LSPlayCard(scn.GetLSCard("shuffle"), "Shuffle card pile");
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("sense"), "Draw destiny to cancel");
        return scn;
    }

    private void expectHighestAbilityCharacter(VirtualTableScenario scn) {
        System.out.println("NOIF 7 "+(scn.DSDecisionAvailable("Choose a highest-ability character")));
        if(scn.DSDecisionAvailable("Choose a highest-ability character")) {
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("weak")));
            scn.DSChooseCard(scn.GetDSCard("strong"));
        }
        scn.PassAllResponses();
    }

    @Test
    public void SenseCancelsInterruptIfDestinyLessThanHighestAbility() {
        var scn = senseTheShuffle(5);
        expectHighestAbilityCharacter(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("shuffle"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("sense"));
    }

    @Test
    public void SenseDoesNotCancelInterruptIfDestinyEqualsHighestAbility() {
        var scn = senseTheShuffle(6);
        expectHighestAbilityCharacter(scn);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("shuffle"), scn.GetDSCard("sense"));
    }

    @Test
    public void SenseMayCancelYourOwnInterrupt() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("strong"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"), scn.GetDSCard("ownshuffle"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("ownshuffle"), "Shuffle card pile");
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("sense"), "Draw destiny to cancel your"));
    }

    @Test
    public void SenseCancelsAlterWithoutDrawingDestiny() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        var effect = scn.GetDSCard("effect");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("alterer"));
        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(effect);
        System.out.println("NOIF 8 "+(scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("alterer"))));
        if(scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("alterer")))
            scn.LSChooseCard(scn.GetLSCard("alterer"));
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSPlayCard(scn.GetDSCard("sense"), "Cancel");
        scn.PassAllResponses();
        assertEquals(reserve, scn.GetDSReserveDeckCount());
        assertInZone(Zone.LOST_PILE, alter);
        assertInZone(Zone.SIDE_OF_TABLE, effect);
    }

    private VirtualTableScenario senseTheReact(int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("strong"), scn.GetLSCard("alterer"));
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), scn.GetLSCard("bike"));
        scn.BoardAsPilot(scn.GetLSCard("bike"), scn.GetLSCard("scout"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.DSActivateForceCheat(3);
        scn.LSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        for(int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("ptional responses") && scn.LSCardActionAvailable(scn.GetLSCard("bike"), "react")); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("bike"), "react");
        System.out.println("NOIF 9 "+(scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(site)));
        if(scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(site))
            scn.LSChooseCard(site);
        scn.PrepareDSDestiny(destiny);
        for(int i = 0; i < 10 && !(scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("ptional responses") && scn.DSCardPlayAvailable(scn.GetDSCard("sense"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("sense"), "Draw destiny to cancel 'react'");
        System.out.println("NOIF 10 "+(scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("strong"))));
        if(scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("strong")))
            scn.DSChooseCard(scn.GetDSCard("strong"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void SenseCancelsReactIfDestinyLessThanAbility() {
        var scn = senseTheReact(5);
        assertAtLocation(scn.GetDSCard("jundland"), scn.GetLSCard("bike"));
    }

    @Test
    public void SenseDoesNotCancelReactIfDestinyEqualsAbility() {
        var scn = senseTheReact(6);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bike"));
    }
}
