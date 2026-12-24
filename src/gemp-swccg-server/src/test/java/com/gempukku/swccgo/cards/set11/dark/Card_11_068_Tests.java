package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("voices", "11_68");
                    put("cpi", "2_130");
                    put("cpi2", "2_130");
                    put("cpi3", "2_130");
                    put("alderaan", "1_281");
                    put("avenger", "4_166");
                    put("destroyer", "1_302");
                    put("slave", "109_8");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AMillionVoicesCryingOutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("voices").getBlueprint();

        assertEquals("A Million Voices Crying Out", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Deploy(VirtualTableScenario scn, PhysicalCardImpl starship, boolean blownAway, int expectedRetrieved) {
        var voices = scn.GetDSCard("voices");
        var alderaan = scn.GetDSCard("alderaan");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(voices);
        scn.MoveLocationToTable(alderaan);
        if (blownAway) {
            scn.game().getModifiersQuerying().blownAway(alderaan);
            alderaan.setBlownAway(true);
        }
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetDSFiller(5));
        scn.MoveCardsToDSHand(starship);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int lost = scn.GetDSLostPileCount();
        scn.DSDeployCard(starship);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), starship);
        assertEquals(lost - expectedRetrieved, scn.GetDSLostPileCount());
    }

    @Test
    public void AMillionVoicesCryingOutDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var voices = scn.GetDSCard("voices");

        scn.StartGame();
        scn.MoveCardsToDSHand(voices);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(voices);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, voices);
        assertTrue(voices.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void AMillionVoicesCryingOutTakesCommencePrimaryIgnitionIntoHandTwicePerGame() {
        var scn = GetScenario();
        //test1: from Reserve Deck
        //test2: from Lost Pile, in the same turn
        //test3: not a third time, also not in a later turn
        var voices = scn.GetDSCard("voices");
        var cpi = scn.GetDSCard("cpi");
        var cpi2 = scn.GetDSCard("cpi2");
        var cpi3 = scn.GetDSCard("cpi3");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(voices);
        scn.MoveCardsToTopOfDSLostPile(cpi2);
        scn.MoveCardsToBottomOfDSReserveDeck(cpi, cpi3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(voices, "from Reserve Deck");
        scn.DSChooseCard(cpi);
        scn.PassAllResponses();
        assertInHand(cpi); //test1
        scn.LSPass();
        scn.DSUseCardAction(voices, "from Lost Pile");
        scn.DSChooseCard(cpi2);
        scn.PassAllResponses();
        assertInHand(cpi2); //test2
        scn.MoveCardsToTopOfDSLostPile(cpi2);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(voices)); //test3
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(voices));
    }

    @Test
    public void AMillionVoicesCryingOutRetrievesThreeForceWhenYouDeployUniqueStarDestroyerAfterAlderaanIsBlownAway() {
        var scn = GetScenario();
        var avenger = scn.GetDSCard("avenger");

        Deploy(scn, avenger, true, 3);
    }

    @Test
    public void AMillionVoicesCryingOutRetrievesNothingBeforeAlderaanIsBlownAway() {
        var scn = GetScenario();
        var avenger = scn.GetDSCard("avenger");

        Deploy(scn, avenger, false, 0);
    }

    @Test
    public void AMillionVoicesCryingOutRetrievesNothingForNonUniqueStarDestroyer() {
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");

        Deploy(scn, destroyer, true, 0);
    }

    @Test
    public void AMillionVoicesCryingOutRetrievesNothingForOtherUniqueStarship() {
        var scn = GetScenario();
        var slave = scn.GetDSCard("slave");

        Deploy(scn, slave, true, 0);
    }
}
