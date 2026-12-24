package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("reign", "11_33");
                    put("mace", "12_14");
                }},
                new HashMap<>() {{
                    put("overseeing", "9_130");
                    put("emperor", "9_109");
                    put("vader", "1_168");
                    put("bib", "6_98");
                }},
                20, 20,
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
    public void EndOfAReignStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("reign").getBlueprint();

        assertEquals("End Of A Reign", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EndOfAReignCancelsOverseeingItPersonallyOnTableAsUsedInterrupt() {
        var scn = GetScenario();
        var reign = scn.GetLSCard("reign");
        var overseeing = scn.GetDSCard("overseeing");
        var emperor = scn.GetDSCard("emperor");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), emperor);
        scn.AttachCardsTo(emperor, overseeing);
        scn.MoveCardsToLSHand(reign);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayUsedInterrupt(reign);
        scn.LSChooseCard(overseeing);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, overseeing);
        assertInZone(Zone.TOP_OF_USED_PILE, reign);
    }

    @Test
    public void EndOfAReignCancelsOverseeingItPersonallyAsItIsPlayed() {
        var scn = GetScenario();
        var reign = scn.GetLSCard("reign");
        var overseeing = scn.GetDSCard("overseeing");
        var emperor = scn.GetDSCard("emperor");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), emperor);
        scn.MoveCardsToDSHand(overseeing);
        scn.MoveCardsToLSHand(reign);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(overseeing);
        scn.DSChooseCard(emperor);
        scn.LSPlayCard(reign);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, overseeing);
        assertInZone(Zone.TOP_OF_USED_PILE, reign);
    }

    @Test
    public void EndOfAReignCancelsVadersGameTextForRemainderOfTurnForFourForce() {
        var scn = GetScenario();
        //test1: 4 Force is used and it is a Used Interrupt
        //test2: Vader loses his immunity to attrition
        //test3: only until the end of the turn
        var reign = scn.GetLSCard("reign");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSHand(reign);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        assertFalse(vader.isGameTextCanceled());
        scn.LSPlayCard(reign, "Cancel Vader's game text");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetLSForcePileCount()); //test1
        assertInZone(Zone.USED_PILE, reign);
        assertTrue(vader.isGameTextCanceled()); //test2
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(vader.isGameTextCanceled());
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.DS, scn.GetCurrentPlayer());
        assertFalse(vader.isGameTextCanceled()); //test3
    }

    @Test
    public void EndOfAReignCannotCancelVadersGameTextWithThreeForce() {
        var scn = GetScenario();
        var reign = scn.GetLSCard("reign");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSHand(reign);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(3);
        scn.PassResponses();
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(reign));
    }

    @Test
    public void EndOfAReignCannotCancelGameTextOfTheEmperor() {
        var scn = GetScenario();
        var reign = scn.GetLSCard("reign");
        var emperor = scn.GetDSCard("emperor");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), emperor);
        scn.MoveCardsToLSHand(reign);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(reign));
    }

    /** Dark Side forfeits the given character to 2 or more battle damage from Mace */
    private void ForfeitToMace(VirtualTableScenario scn, PhysicalCardImpl forfeited) {
        var mace = scn.GetLSCard("mace");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, mace, forfeited);
        scn.MoveCardsToLSHand(scn.GetLSCard("reign"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment();
        scn.DSChooseCard(forfeited);
    }

    @Test
    public void EndOfAReignMakesOpponentLoseForceEqualToDestinyWhenEmperorIsJustLost() {
        var scn = GetScenario();
        //test1: Force lost equals the destiny draw
        //test2: it is a Lost Interrupt
        var reign = scn.GetLSCard("reign");
        var emperor = scn.GetDSCard("emperor");

        scn.StartGame();
        ForfeitToMace(scn, emperor);
        int lost = scn.GetDSLostPileCount();
        scn.PrepareLSDestiny(3);
        scn.LSPlayLostInterrupt(reign);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 3, scn.GetDSLostPileCount()); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, reign); //test2
    }

    @Test
    public void EndOfAReignCannotDrawDestinyWhenAnotherCharacterIsJustLost() {
        var scn = GetScenario();
        var reign = scn.GetLSCard("reign");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        ForfeitToMace(scn, bib);
        assertTrue(scn.LSAnyDecisionsAvailable());
        assertFalse(scn.LSCardPlayAvailable(reign));
    }
}
