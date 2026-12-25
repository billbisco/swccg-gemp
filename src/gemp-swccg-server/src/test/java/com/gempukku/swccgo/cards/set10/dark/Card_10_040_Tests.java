package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_10_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ackbar", "9_6");
                    put("cruiser", "9_79");
                    put("ls_kessel", "1_126");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("thrawn", "10_40");
                    put("destroyer", "2_155");
                    put("black", "1_299");
                    put("kessel", "1_288");
                    put("cover", "9_93");
                    put("coming", "9_94");
                    put("piett", "9_98");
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
    public void GrandAdmiralThrawnStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("thrawn").getBlueprint();

        assertEquals("Grand Admiral Thrawn", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
        }});
    }

    private int battleDestinyPiloting(VirtualTableScenario scn, String ship) {
        var thrawn = scn.GetDSCard("thrawn");
        var kessel = scn.GetDSCard("kessel");
        var xwing = scn.GetLSCard("xwing");
        var starship = scn.GetDSCard(ship);

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, starship, xwing);
        scn.BoardAsPilot(starship, thrawn);
        assertEquals(starship.getBlueprint().getPower() + 3, scn.GetPower(starship), scn.epsilon);
        scn.DSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, kessel);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void GrandAdmiralThrawnAddsThreeToPowerOfAnyStarshipAndOneBattleDestinyPilotingStarDestroyer() {
        var scn = GetScenario();
        assertEquals(2, battleDestinyPiloting(scn, "destroyer"));
        assertEquals(1, battleDestinyPiloting(GetScenario(), "black"));
    }

    private PhysicalCardImpl replaceAdmiralsOrder(VirtualTableScenario scn, boolean withOtherAdmiral) {
        var thrawn = scn.GetDSCard("thrawn");
        var cover = scn.GetDSCard("cover");
        var coming = scn.GetDSCard("coming");
        var piett = scn.GetDSCard("piett");
        var kessel = scn.GetDSCard("kessel");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), thrawn);
        if (withOtherAdmiral) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), piett);
        }
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, destroyer);
        scn.MoveCardsToDSSideOfTable(cover);
        scn.MoveCardsToDSHand(coming);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(coming);
        scn.PassResponses("Deploying");
        return cover;
    }

    @Test
    public void GrandAdmiralThrawnMayTakeYourReplacedAdmiralsOrderIntoHand() {
        var scn = GetScenario();
        var thrawn = scn.GetDSCard("thrawn");

        var cover = replaceAdmiralsOrder(scn, false);
        scn.PassResponses("ABOUT_TO_BE_PLACE");
        scn.DSUseCardAction(thrawn, "into hand");
        scn.PassAllResponses();
        assertInHand(cover);
    }

    @Test
    public void GrandAdmiralThrawnDoesNotTakeAdmiralsOrderWhileAnotherAdmiralIsOnTable() {
        var scn = GetScenario();
        var cover = replaceAdmiralsOrder(scn, true);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, cover);
    }
}
