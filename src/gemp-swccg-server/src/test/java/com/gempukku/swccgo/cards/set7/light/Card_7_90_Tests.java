package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_90_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("harvest", "7_90");
                    put("luke", "1_19");
                    put("owen", "1_22");
                    put("beru", "1_2");
                    put("farm", "1_132");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void HarvestStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("harvest").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void PlayInBattle(VirtualTableScenario scn, String text) {
        var harvest = scn.GetLSCard("harvest");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSHand(harvest);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int before = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(harvest, text);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, harvest);
        assertEquals(before + (text.contains("two") ? 2 : 1), scn.GetLSBattleDestinyCount());
    }

    @Test
    public void HarvestAddsOneBattleDestinyIfLukeInBattleWithOwen() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var owen = scn.GetLSCard("owen");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, owen);
        PlayInBattle(scn, "Add one battle destiny");
    }

    @Test
    public void HarvestAddsOneBattleDestinyIfLukeInBattleWithBeru() {
        var scn = GetScenario();
        //test1: Owen elsewhere does not make it two
        var luke = scn.GetLSCard("luke");
        var owen = scn.GetLSCard("owen");
        var beru = scn.GetLSCard("beru");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, beru);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), owen);
        PlayInBattle(scn, "Add one battle destiny"); //test1
    }

    @Test
    public void HarvestAddsTwoBattleDestinyIfLukeInBattleWithOwenAndBeru() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var owen = scn.GetLSCard("owen");
        var beru = scn.GetLSCard("beru");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, owen, beru);
        PlayInBattle(scn, "Add two battle destiny");
    }

    @Test
    public void HarvestAddsNoBattleDestinyWithoutLukeInBattle() {
        var scn = GetScenario();
        var harvest = scn.GetLSCard("harvest");
        var luke = scn.GetLSCard("luke");
        var owen = scn.GetLSCard("owen");
        var beru = scn.GetLSCard("beru");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), owen, beru, vader);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLSHand(harvest);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertTrue(scn.LSCardPlayAvailable(harvest, "Retrieve two cards"));
        assertFalse(scn.LSCardPlayAvailable(harvest, "battle destiny"));
    }

    private void PlayToRetrieve(VirtualTableScenario scn, String text) {
        var harvest = scn.GetLSCard("harvest");
        var han = scn.GetLSCard("han");
        scn.MoveCardsToTopOfOwnLostPile(han, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4), scn.GetLSFiller(5));
        scn.MoveCardsToLSHand(harvest);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(harvest, text);
        scn.PassAllResponses();
    }

    @Test
    public void HarvestRetrievesAnyOneCardIfOwenOnTable() {
        var scn = GetScenario();
        //test1: any card of the Lost Pile, not only the top one
        var owen = scn.GetLSCard("owen");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), owen);
        PlayToRetrieve(scn, "Retrieve one card");
        scn.LSChooseCard(han); //test1
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, han);
        assertEquals(5 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void HarvestRetrievesAnyTwoCardsIfOwenAndBeruOnTable() {
        var scn = GetScenario();
        var owen = scn.GetLSCard("owen");
        var beru = scn.GetLSCard("beru");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), owen);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), beru);
        PlayToRetrieve(scn, "Retrieve two cards");
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, han);
        assertEquals(4 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void HarvestRetrievesAnyFourCardsIfOwenAndBeruPresentAtMoistureFarm() {
        var scn = GetScenario();
        var owen = scn.GetLSCard("owen");
        var beru = scn.GetLSCard("beru");
        var farm = scn.GetLSCard("farm");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, owen, beru);
        PlayToRetrieve(scn, "Retrieve four cards");
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSFiller(2));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSFiller(3));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, han);
        assertEquals(2 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void HarvestRetrievesOnlyTwoIfJustOwenIsAtMoistureFarm() {
        var scn = GetScenario();
        var harvest = scn.GetLSCard("harvest");
        var owen = scn.GetLSCard("owen");
        var beru = scn.GetLSCard("beru");
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, owen);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), beru);
        scn.MoveCardsToLSHand(harvest);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(harvest, "Retrieve two cards"));
        assertFalse(scn.LSCardPlayAvailable(harvest, "Retrieve four cards"));
    }

    @Test
    public void HarvestCannotBePlayedWithoutOwenOrBeru() {
        var scn = GetScenario();
        var harvest = scn.GetLSCard("harvest");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToLSHand(harvest);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(harvest));
    }
}
