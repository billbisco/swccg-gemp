package com.gempukku.swccgo.game;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** The card info of a game: base and current values, where a card is, and never a card the player may not see. */
public class CardInfoVisibilityTests {
    private VirtualTableScenario scn;
    private SwccgGameMediator mediator;

    @BeforeEach
    public void setUp() throws Exception {
        scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("chewie", "8_2");
                    put("bowcaster", "8_86");
                    put("kid", "2_45o");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("trooper", "1_194");
                    put("jewel", "2_132o");
                    put("other", "2_140o");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        mediator = new SwccgGameMediator("1", mock(SwccgFormat.class), null,
                new SwccgGameParticipant[]{new SwccgGameParticipant(scn.game().getLightPlayer(), new SwccgDeck("light")),
                        new SwccgGameParticipant(scn.game().getDarkPlayer(), new SwccgDeck("dark"))},
                mock(SwccgCardBlueprintLibrary.class), 3600, true, false, false, false, 60, false, false);
        Field game = SwccgGameMediator.class.getDeclaredField("_swccgoGame");
        game.setAccessible(true);
        game.set(mediator, scn.game());
    }

    private String info(String viewer, PhysicalCard card) {
        Player player = mock(Player.class);
        when(player.getName()).thenReturn(viewer);
        return mediator.produceCardInfo(player, card.getCardId());
    }

    private String light(PhysicalCard card) {
        return info(scn.game().getLightPlayer(), card);
    }

    private String dark(PhysicalCard card) {
        return info(scn.game().getDarkPlayer(), card);
    }

    private String[] all(PhysicalCard card) {
        return new String[]{light(card), dark(card), info("somebody watching", card)};
    }

    @Test
    public void aHandIsForItsOwnerOnly() {
        //test1: the opponent and somebody watching get nothing at all
        var kid = scn.GetLSCard("kid");
        scn.MoveCardsToHand(kid);
        assertTrue(light(kid).contains("Printed"), light(kid));
        assertEquals("", dark(kid));
        assertEquals("", info("somebody watching", kid));
    }

    @Test
    public void theTopOfAFaceDownPileIsNotTold() {
        //test2: neither player learns which text (so which card) lies on top of a face-down pile
        var kid = scn.GetLSCard("kid");
        scn.MoveCardsToTopOfLSReserveDeck(kid);
        for (String info : all(kid))
            assertEquals("", info);
        scn.MoveCardsToTopOfLSForcePile(kid);
        for (String info : all(kid))
            assertEquals("", info);
        scn.MoveCardsToTopOfLSUsedPile(kid);
        for (String info : all(kid))
            assertEquals("", info);
        //test3: the Lost Pile is face up
        scn.MoveCardsToTopOfLSLostPile(kid);
        for (String info : all(kid))
            assertTrue(info.contains("Printed"), info);
    }

    @Test
    public void aFaceDownStackIsCountedNotNamed() {
        //test4: on the opponent's own card: its owner may examine it, the other player and a watcher only see its number
        var trooper = scn.GetDSCard("trooper");
        var hidden = scn.GetDSCard("jewel");
        var open = scn.GetDSCard("other");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.StackCardsFaceDownOn(trooper, hidden);
        scn.StackCardsOn(trooper, open);
        assertEquals("", light(hidden));
        assertEquals("", info("somebody watching", hidden));
        assertTrue(dark(hidden).contains("Stacked face down on: "), dark(hidden));
        for (String info : new String[]{light(trooper), info("somebody watching", trooper)}) {
            assertTrue(info.contains("Stacked cards: 2 ("), info);
            assertTrue(info.contains("and 1 face down)"), info);
            assertTrue(info.contains("2_140o"), info);
            assertFalse(info.contains("2_132o"), info);
        }
        assertTrue(dark(trooper).contains("2_132o"), dark(trooper));
        assertTrue(light(open).contains("Stacked on: "), light(open));
    }

    @Test
    public void aChangedValueShowsThePrintedOneAndWhatChangesIt() {
        //test5: Chewbacca's Bowcaster lies on Chewbacca; what differs from the card says so, what does not is one number
        var chewie = scn.GetLSCard("chewie");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), chewie, luke);
        String before = light(chewie);
        assertFalse(before.contains("Power: 6 (printed"), before);
        scn.game().getModifiersEnvironment().addUntilEndOfGameModifier(
                new com.gempukku.swccgo.logic.modifiers.PowerModifier(luke, chewie, 2));
        for (String info : all(chewie)) {
            int power = (int) (chewie.getBlueprint().getPower() + 2);
            assertTrue(info.contains("Power: " + power + " (printed " + (power - 2) + ")"), info);
            assertTrue(info.substring(info.indexOf("Power: ")).contains("value='1_19'"), info);
        }
        assertTrue(light(chewie).contains("At: "), light(chewie));
    }

    @Test
    public void aSourceInTheOpponentsHandIsNotNamed() {
        //test6: a modifier whose card is in a hand names it to the owner of the hand only
        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), chewie);
        scn.MoveCardsToHand(vader);
        scn.game().getModifiersEnvironment().addUntilEndOfGameModifier(
                new com.gempukku.swccgo.logic.modifiers.PowerModifier(vader, chewie, -1));
        assertTrue(light(chewie).contains("from a card you cannot see"), light(chewie));
        assertFalse(light(chewie).contains("1_168"), light(chewie));
        assertTrue(dark(chewie).contains("1_168"), dark(chewie));
    }

    @Test
    public void weaponsCaptivesAndEscortsNameEachOther() {
        //test7: what is on a card, and the other way round
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader, luke);
        scn.AttachCardsTo(vader, saber);
        scn.CaptureCardWith(vader, luke);
        String captor = light(vader), captive = light(luke);
        assertTrue(captor.contains("Cards on it: ") && captor.contains("1_324"), captor);
        assertTrue(captor.contains("Captives: ") && captor.contains("1_19"), captor);
        assertTrue(captive.contains("Captive, escorted by: ") && captive.contains("1_168"), captive);
        assertTrue(light(saber).contains("On: "), light(saber));
    }
}
