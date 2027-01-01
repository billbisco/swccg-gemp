package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_072_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("windchimes", "6_72");
                    put("jawa1", "1_12");
                    put("jawa2", "1_12");
                    put("jawa3", "1_12");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("corellian", "2_6");
                }},
                new HashMap<>() {{
                    put("dsjawa", "1_182");
                    put("vader", "1_168");
                    put("sense", "1_267");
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
    public void NarShaddaaWindChimesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("windchimes").getBlueprint();

        assertEquals("Nar Shaddaa Wind Chimes", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side targets a Jawa with three Jawas on table (and Dark Side one) and draws the destiny. */
    private void TargetJawa(VirtualTableScenario scn, int destiny) {
        var windchimes = scn.GetLSCard("windchimes");
        var jawa1 = scn.GetLSCard("jawa1");
        var jawa2 = scn.GetLSCard("jawa2");
        var jawa3 = scn.GetLSCard("jawa3");
        var luke = scn.GetLSCard("luke");
        var dsjawa = scn.GetDSCard("dsjawa");
        var vader = scn.GetDSCard("vader");
        var sense = scn.GetDSCard("sense");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jawa1, jawa2, jawa3, dsjawa, luke, vader);
        scn.MoveCardsToLSHand(windchimes);
        scn.MoveCardsToDSHand(sense);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(6));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(windchimes, "Target non-unique character");
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke));
        scn.LSChooseCard(jawa1);
        assertFalse(scn.DSCardPlayAvailable(sense));
        scn.PrepareLSDestiny(destiny);
        scn.PassAllResponses();
    }

    @Test
    public void NarShaddaaWindChimesRetrievesForceEqualToYourCopiesWhenDestinyIsLess() {
        var scn = GetScenario();
        //test1: three of yours, the opponent's Jawa does not count
        //test2: immune to Sense, unique characters cannot be targeted (checked while playing)
        TargetJawa(scn, 2);
        assertEquals(6 - 3, scn.GetLSLostPileCount()); //test1
    }

    @Test
    public void NarShaddaaWindChimesRetrievesNothingWhenDestinyIsEqualToYourCopies() {
        var scn = GetScenario();
        TargetJawa(scn, 3);
        assertEquals(6, scn.GetLSLostPileCount());
    }

    @Test
    public void NarShaddaaWindChimesTargetsOnlyOncePerGame() {
        var scn = GetScenario();
        var windchimes = scn.GetLSCard("windchimes");

        TargetJawa(scn, 3);
        scn.MoveCardsToLSHand(windchimes);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(windchimes, "Take card into hand"));
        assertFalse(scn.LSCardPlayAvailable(windchimes, "Target non-unique character"));
    }

    @Test
    public void NarShaddaaWindChimesTakesNonUniqueAlienIntoHandFromReserveDeckAndIsNotImmuneToSense() {
        var scn = GetScenario();
        var windchimes = scn.GetLSCard("windchimes");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var corellian = scn.GetLSCard("corellian");
        var vader = scn.GetDSCard("vader");
        var sense = scn.GetDSCard("sense");
        //test1: neither a unique character nor a Rebel
        //test2: this function can be canceled by Sense
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSHand(windchimes);
        scn.MoveCardsToDSHand(sense);
        scn.MoveCardsToBottomOfLSReserveDeck(corellian, luke, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(windchimes, "Take card into hand");
        assertTrue(scn.DSCardPlayAvailable(sense)); //test2
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, corellian));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, luke)); //test1
        assertFalse(Selectable(scn, VirtualTableScenario.LS, trooper));
        scn.LSChooseCard(corellian);
        scn.PassAllResponses();
        assertInHand(corellian);
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
