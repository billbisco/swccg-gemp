package com.gempukku.swccgo.cards.set8.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_150o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("outflank", "8_150o");
                    put("scout", "8_92");
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("blaster", "1_317");
                    put("blaster2", "1_317");
                    put("dark", "8_161");
                    put("ancient", "8_158");
                    put("clearing", "8_164");
                    put("bunker", "8_160");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void OutflankPrintedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("outflank").getBlueprint();

        assertEquals("Outflank", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    private void battleBetweenArmedNeighbors(VirtualTableScenario scn, boolean bothArmed) {
        var ancient = scn.GetDSCard("ancient");
        var dark = scn.GetDSCard("dark");
        var clearing = scn.GetDSCard("clearing");
        scn.StartGame();
        scn.MoveLocationToTable(ancient);
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(clearing);
        assertTrue(scn.IsAdjacentTo(ancient, dark));
        assertTrue(scn.IsAdjacentTo(dark, clearing));
        scn.MoveCardsToLocation(dark, scn.GetDSCard("vader"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(ancient, scn.GetDSCard("tarkin"));
        scn.MoveCardsToLocation(clearing, scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(scn.GetDSCard("tarkin"), scn.GetDSCard("blaster"));
        if (bothArmed) scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("blaster2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("outflank"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dark);
    }


    @Test
    public void OutflankPrintedAddsThreePowerAndOneBattleDestinyWithWeaponsAtTwoAdjacentSites() {
        var scn = GetScenario();
        var outflank = scn.GetDSCard("outflank");
        battleBetweenArmedNeighbors(scn, true);
        int power = scn.GetDSTotalPower();
        int destinies = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(outflank, "Add 3 to total power and add one battle destiny");
        scn.PassAllResponses();
        assertEquals(power + 3, scn.GetDSTotalPower());
        assertEquals(destinies + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.USED_PILE, outflank);
    }

    @Test
    public void OutflankPrintedCannotAddPowerWithAWeaponAtOnlyOneAdjacentSite() {
        var scn = GetScenario();
        var outflank = scn.GetDSCard("outflank");
        battleBetweenArmedNeighbors(scn, false);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(outflank, "Add 3 to total power"));
    }

    @Test
    public void OutflankPrintedMakesYourBikerScoutAtAnExteriorSitePowerPlusOneForTheTurn() {
        var scn = GetScenario();
        var outflank = scn.GetDSCard("outflank");
        var scout = scn.GetDSCard("scout");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var dark = scn.GetDSCard("dark");
        var bunker = scn.GetDSCard("bunker");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(dark, scout, stormtrooper);
        scn.MoveCardsToDSHand(outflank);
        scn.SkipToPhase(Phase.CONTROL);
        int power = scn.GetPower(scout);
        scn.DSPlayCard(outflank, "Add to biker scout's power and weapon destiny draws");
        assertFalse(scn.DSHasCardChoiceAvailable(stormtrooper));
        scn.DSChooseCard(scout);
        scn.PassAllResponses();
        assertEquals(power + 1, scn.GetPower(scout));
        scn.SkipToLSTurn();
        assertEquals(power, scn.GetPower(scout));
    }

    @Test
    public void OutflankPrintedCannotTargetABikerScoutAtAnInteriorSite() {
        var scn = GetScenario();
        var outflank = scn.GetDSCard("outflank");
        var scout = scn.GetDSCard("scout");
        var bunker = scn.GetDSCard("bunker");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, scout);
        scn.MoveCardsToDSHand(outflank);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(outflank));
    }

    @Test
    public void OutflankPrintedAddsOneToEachOfThatBikerScoutsWeaponDestinyDraws() {
        var scn = GetScenario();
        var outflank = scn.GetDSCard("outflank");
        var scout = scn.GetDSCard("scout");
        var blaster = scn.GetDSCard("blaster");
        var dark = scn.GetDSCard("dark");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, scout, han);
        scn.AttachCardsTo(scout, blaster);
        scn.MoveCardsToDSHand(outflank);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dark);
        scn.DSPlayCard(outflank, "Add to biker scout's power and weapon destiny draws");
        scn.DSChooseCard(scout);
        scn.PassAllResponses();
        scn.LSPass();
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        assertTrue(han.isHit()); //3 +1 against defense value 3
    }
}
