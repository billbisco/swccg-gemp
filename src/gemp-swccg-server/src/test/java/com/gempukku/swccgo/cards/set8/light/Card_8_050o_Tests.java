package com.gempukku.swccgo.cards.set8.light;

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

public class Card_8_050o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("firefight", "8_50o");
                    put("scout", "8_10");
                    put("rebel", "1_28");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("blaster2", "1_152");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("dark", "8_161");
                    put("ancient", "8_158");
                    put("clearing", "8_164");
                    put("bunker", "8_160");
                    put("tarkin", "1_179");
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
    public void FirefightPrintedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("firefight").getBlueprint();

        assertEquals("Firefight", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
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
        scn.MoveCardsToLocation(dark, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(ancient, scn.GetLSCard("han"));
        scn.MoveCardsToLocation(clearing, scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        if (bothArmed) scn.AttachCardsTo(scn.GetLSCard("rebel"), scn.GetLSCard("blaster2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("firefight"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dark);
    }


    @Test
    public void FirefightPrintedAddsThreePowerAndOneBattleDestinyWithWeaponsAtTwoAdjacentSites() {
        var scn = GetScenario();
        var firefight = scn.GetLSCard("firefight");
        battleBetweenArmedNeighbors(scn, true);
        int power = scn.GetLSTotalPower();
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(firefight, "Add 3 to total power and add one battle destiny");
        scn.PassAllResponses();
        assertEquals(power + 3, scn.GetLSTotalPower());
        assertEquals(destinies + 1, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.USED_PILE, firefight);
    }

    @Test
    public void FirefightPrintedCannotAddPowerWithAWeaponAtOnlyOneAdjacentSite() {
        var scn = GetScenario();
        var firefight = scn.GetLSCard("firefight");
        battleBetweenArmedNeighbors(scn, false);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(firefight, "Add 3 to total power"));
    }

    @Test
    public void FirefightPrintedMakesYourScoutAtAnExteriorSitePowerPlusOneForTheTurn() {
        var scn = GetScenario();
        var firefight = scn.GetLSCard("firefight");
        var scout = scn.GetLSCard("scout");
        var rebel = scn.GetLSCard("rebel");
        var han = scn.GetLSCard("han");
        var dark = scn.GetDSCard("dark");
        var bunker = scn.GetDSCard("bunker");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(dark, scout, rebel);
        scn.MoveCardsToLSHand(firefight);
        scn.SkipToLSTurn(Phase.CONTROL);
        int power = scn.GetPower(scout);
        scn.LSPlayCard(firefight, "Add to scout's power and weapon destiny draws");
        assertFalse(scn.LSHasCardChoiceAvailable(rebel));
        scn.LSChooseCard(scout);
        scn.PassAllResponses();
        assertEquals(power + 1, scn.GetPower(scout));
        scn.SkipToDSTurn();
        assertEquals(power, scn.GetPower(scout));
    }

    @Test
    public void FirefightPrintedCannotTargetAScoutAtAnInteriorSite() {
        var scn = GetScenario();
        var firefight = scn.GetLSCard("firefight");
        var scout = scn.GetLSCard("scout");
        var bunker = scn.GetDSCard("bunker");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, scout);
        scn.MoveCardsToLSHand(firefight);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(firefight));
    }

    @Test
    public void FirefightPrintedAddsOneToEachOfThatScoutsWeaponDestinyDraws() {
        var scn = GetScenario();
        var firefight = scn.GetLSCard("firefight");
        var scout = scn.GetLSCard("scout");
        var blaster = scn.GetLSCard("blaster");
        var dark = scn.GetDSCard("dark");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, scout, tarkin);
        scn.AttachCardsTo(scout, blaster);
        scn.MoveCardsToLSHand(firefight);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dark);
        scn.LSPlayCard(firefight, "Add to scout's power and weapon destiny draws");
        scn.LSChooseCard(scout);
        scn.PassAllResponses();
        scn.DSPass();
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(tarkin);
        scn.PassAllResponses();
        assertTrue(tarkin.isHit()); //3 +1 against defense value 3
    }
}
