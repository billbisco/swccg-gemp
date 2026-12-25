package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_109_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sense", "1_109");
                    put("strong", "1_21");
                    put("weak", "1_28");
                    put("ownshuffle", "1_115");
                    put("effect", "1_55");
                }},
                new HashMap<>() {{
                    put("shuffle", "1_262");
                    put("alter", "1_234");
                    put("alterer", "1_168");
                    put("bike", "8_169");
                    put("scout", "8_92");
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
        var card = scn.GetLSCard("sense").getBlueprint();

        assertEquals("Sense", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Users of the Force can sense impending danger by feeling the way the Force flows in others. Cataclysmic events can be sensed (as when Obi-Wan felt Alderaan's destruction).", card.getLore());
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
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("strong"), scn.GetLSCard("weak"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.MoveCardsToDSHand(scn.GetDSCard("shuffle"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.DSPlayCard(scn.GetDSCard("shuffle"), "Shuffle card pile");
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("sense"), "Draw destiny to cancel");
        return scn;
    }

    private void expectHighestAbilityCharacter(VirtualTableScenario scn) {
        System.out.println("NOIF 3 "+(scn.LSDecisionAvailable("Choose a highest-ability character")));
        if(scn.LSDecisionAvailable("Choose a highest-ability character")) {
            assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("weak")));
            scn.LSChooseCard(scn.GetLSCard("strong"));
        }
        scn.PassAllResponses();
    }

    @Test
    public void SenseCancelsInterruptIfDestinyLessThanHighestAbility() {
        var scn = senseTheShuffle(5);
        expectHighestAbilityCharacter(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("shuffle"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("sense"));
    }

    @Test
    public void SenseDoesNotCancelInterruptIfDestinyEqualsHighestAbility() {
        var scn = senseTheShuffle(6);
        expectHighestAbilityCharacter(scn);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("shuffle"), scn.GetLSCard("sense"));
    }

    @Test
    public void SenseMayCancelYourOwnInterrupt() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("strong"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"), scn.GetLSCard("ownshuffle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("ownshuffle"), "Shuffle card pile");
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("sense"), "Draw destiny to cancel your"));
    }

    @Test
    public void SenseCancelsAlterWithoutDrawingDestiny() {
        var scn = GetScenario();
        var alter = scn.GetDSCard("alter");
        var effect = scn.GetLSCard("effect");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("alterer"));
        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(effect);
        System.out.println("NOIF 4 "+(scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("alterer"))));
        if(scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("alterer")))
            scn.DSChooseCard(scn.GetDSCard("alterer"));
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSPlayCard(scn.GetLSCard("sense"), "Cancel");
        scn.PassAllResponses();
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        assertInZone(Zone.LOST_PILE, alter);
        assertInZone(Zone.SIDE_OF_TABLE, effect);
    }

    private VirtualTableScenario senseTheReact(int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("strong"), scn.GetDSCard("alterer"));
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), scn.GetDSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.LSActivateForceCheat(3);
        scn.DSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        for(int i = 0; i < 10 && !(scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("ptional responses") && scn.DSCardActionAvailable(scn.GetDSCard("bike"), "react")); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("bike"), "react");
        System.out.println("NOIF 5 "+(scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(site)));
        if(scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(site))
            scn.DSChooseCard(site);
        scn.PrepareLSDestiny(destiny);
        for(int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("ptional responses") && scn.LSCardPlayAvailable(scn.GetLSCard("sense"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("sense"), "Draw destiny to cancel 'react'");
        System.out.println("NOIF 6 "+(scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("strong"))));
        if(scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("strong")))
            scn.LSChooseCard(scn.GetLSCard("strong"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void SenseCancelsReactIfDestinyLessThanAbility() {
        var scn = senseTheReact(5);
        assertAtLocation(scn.GetDSCard("jundland"), scn.GetDSCard("bike"));
    }

    @Test
    public void SenseDoesNotCancelReactIfDestinyEqualsAbility() {
        var scn = senseTheReact(6);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"));
    }
}
