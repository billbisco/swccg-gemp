package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_012o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("thaneespi", "9_12o");
                    put("home", "9_74");
                    put("cruiser", "9_79");
                    put("ackbar", "9_6");
                    put("kessel", "1_126");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("pilot", "1_27");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                }},
                60, 60,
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
    public void FirstOfficerThaneespiPrintedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("thaneespi").getBlueprint();

        assertEquals("First Officer Thaneespi", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.FEMALE);
        }});
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void battle(VirtualTableScenario scn, PhysicalCardImpl ship, PhysicalCardImpl... pilots) {
        var kessel = scn.GetLSCard("kessel");
        var destroyer = scn.GetDSCard("destroyer");
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, ship, destroyer);
        scn.BoardAsPilot(ship, pilots);
        if (scn.GetDSCard("vader").getAttachedTo() != destroyer) scn.BoardAsPilot(destroyer, scn.GetDSCard("tarkin"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(kessel);
        scn.PrepareDSDestiny(5);
        scn.SkipToDamageSegment(true);
    }


    @Test
    public void FirstOfficerThaneespiPrintedDeploysTwoCheaperToHomeOneOnly() {
        var scn = GetScenario();
        var thaneespi = scn.GetLSCard("thaneespi");
        var home = scn.GetLSCard("home");
        var cruiser = scn.GetLSCard("cruiser");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, home, cruiser);
        scn.MoveCardsToLSHand(thaneespi);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(thaneespi);
        scn.LSChooseCard(home);
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(home, thaneespi));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void FirstOfficerThaneespiPrintedAddsThreeToACapitalStarshipShePilotsButNotAStarfighter() {
        var scn = GetScenario();
        var thaneespi = scn.GetLSCard("thaneespi");
        var corvette = scn.GetLSCard("corvette");
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, corvette, xwing);
        scn.BoardAsPilot(corvette, thaneespi);
        assertEquals(8, scn.GetPower(corvette)); //printed power 5
        scn.BoardAsPilot(xwing, thaneespi);
        assertEquals(3, scn.GetPower(xwing));
        assertEquals(5, scn.GetPower(corvette));
    }

    @Test
    public void FirstOfficerThaneespiPrintedResetsOpponentsTotalBattleDestinyWithAnotherMonCalamariPilotOnAStarCruiser() {
        var scn = GetScenario();
        var thaneespi = scn.GetLSCard("thaneespi");
        var cruiser = scn.GetLSCard("cruiser");
        var ackbar = scn.GetLSCard("ackbar");

        scn.StartGame();
        battle(scn, cruiser, thaneespi, ackbar);
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void FirstOfficerThaneespiPrintedDoesNotResetBattleDestinyWithoutAnotherMonCalamariPilot() {
        var scn = GetScenario();
        var thaneespi = scn.GetLSCard("thaneespi");
        var cruiser = scn.GetLSCard("cruiser");
        var pilot = scn.GetLSCard("pilot");

        scn.StartGame();
        battle(scn, cruiser, thaneespi, pilot);
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void FirstOfficerThaneespiPrintedDoesNotResetBattleDestinyOnACapitalStarshipThatIsNotAStarCruiser() {
        var scn = GetScenario();
        var thaneespi = scn.GetLSCard("thaneespi");
        var corvette = scn.GetLSCard("corvette");
        var ackbar = scn.GetLSCard("ackbar");

        scn.StartGame();
        battle(scn, corvette, thaneespi, ackbar);
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void FirstOfficerThaneespiPrintedDoesNotResetBattleDestinyWhenOpponentPilotsMoreThanSixAbility() {
        var scn = GetScenario();
        var thaneespi = scn.GetLSCard("thaneespi");
        var cruiser = scn.GetLSCard("cruiser");
        var ackbar = scn.GetLSCard("ackbar");
        var destroyer = scn.GetDSCard("destroyer");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.BoardAsPilot(destroyer, vader);
        battle(scn, cruiser, thaneespi, ackbar);
        assertEquals(6, scn.GetDSTotalDestiny()); //Darth Vader adds 1
    }
}
