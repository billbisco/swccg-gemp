package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("honoring", "225_46");
                    put("patience", "225_57"); // Patience!
                    put("test1", "4_77"); // Great Warrior (Jedi Test #1)
                    put("test2", "4_75"); // A Jedi's Strength (Jedi Test #2)
                    put("leia", "5_7"); // Princess Leia ([Cloud City] Rebel)
                    put("luke", "1_19"); // Luke Skywalker (not [Cloud City])
                    put("blaster", "1_152"); // Blaster
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HonoringWhatTheyFightForStatsAreCorrect() {
        /**
         * Title: Honoring What They Fight For
         * Side: Light
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Cloud City, Virtual Set 25
         * Set: Virtual Set 25
         * Lore: Han's habit of leaving during a crisis was offset by his tendency to return when his friends needed him the most.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("honoring").getBlueprint();

        assertEquals("Honoring What They Fight For", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Han's habit of leaving during a crisis was offset by his tendency to return when his friends needed him the most.", card.getLore());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario StartWithPatience(boolean faceDown) {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("patience"));
        scn.StackCardsOn(scn.GetLSCard("patience"), faceDown, scn.GetLSCard("test1"), scn.GetLSCard("test2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("honoring"));
        return scn;
    }

    private VirtualTableScenario Control(String character, boolean faceDown) {
        var scn = StartWithPatience(faceDown);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void HonoringWhatTheyFightForTurnsStackedCardFaceUpIfCloudCityRebelControlsBattleground() {
        var scn = Control("leia", true);
        scn.LSPlayCard(scn.GetLSCard("honoring"), "face up");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("test2"));
        scn.PassAllResponses();
        assertInZone(Zone.STACKED, scn.GetLSCard("test2"));
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetLSCard("test1"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("honoring"));
    }

    @Test
    public void HonoringWhatTheyFightForTurnsNothingFaceUpWithoutCloudCityRebelOrFaceDownCard() {
        assertFalse(Control("luke", true).LSActionAvailable("face up"));
        assertFalse(Control("leia", false).LSActionAvailable("face up"));
    }

    private VirtualTableScenario Battle(String character) {
        var scn = StartWithPatience(false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        return scn;
    }

    @Test
    public void HonoringWhatTheyFightForPlacesStackedCardOutOfPlayToAddOneBattleDestiny() {
        var scn = Battle("leia");
        int before = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scn.GetLSCard("honoring"), "battle destiny");
        scn.LSChooseCard(scn.GetLSCard("test1"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("test1"));
        assertInZone(Zone.STACKED, scn.GetLSCard("test2"));
        assertEquals(before + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void HonoringWhatTheyFightForNeedsCloudCityRebelInBattleToAddDestiny() {
        var scn = Battle("luke");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("honoring"), "battle destiny"));
    }

    @Test
    public void HonoringWhatTheyFightForPlacesStackedCardOutOfPlayToTakeCharacterWeaponFromLostPile() {
        var scn = StartWithPatience(true);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("blaster"), scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("honoring"), "Take weapon");
        scn.LSChooseCard(scn.GetLSCard("test1"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("test1"));
        assertTrue(LSMayChoose(scn, "blaster"));
        assertTrue(LSOnlySees(scn, "xwing"));
        assertTrue(LSOnlySees(scn, "luke"));
        scn.LSChooseCard(scn.GetLSCard("blaster"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("blaster"));
    }

    @Test
    public void HonoringWhatTheyFightForDoesNothingWithoutCardOnPatience() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("patience"));
        scn.MoveCardsToLSHand(scn.GetLSCard("honoring"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("blaster"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("honoring")));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }
}
