package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

public class Card_204_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("rebel", "1_28");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("zam", "204_46");
                    put("destroyer", "1_302");
                    put("tatooine", "1_289");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                20,
                20,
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
    public void ZamWesellStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("zam").getBlueprint();

        assertEquals("Zam Wesell", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.BOUNTY_HUNTER);
        }});
        assertEquals(Species.CLAWDITE, card.getSpecies());
    }

    @Test
    public void ZamWesellAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var zam = scn.GetDSCard("zam");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        scn.BoardAsPilot(destroyer, zam);
        assertEquals(10, scn.GetPower(destroyer));
    }

    private int BattleDestinyTotal(boolean alone) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("zam"), scn.GetLSCard("rebel"));
        if (!alone) {
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        }
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void ZamWesellDrawsOneBattleDestinyIfAloneAndUnableToOtherwise() {
        assertEquals(5, BattleDestinyTotal(true));
        assertEquals(0, BattleDestinyTotal(false));
    }

    @Test
    public void ZamWesellOpponentLosesTwoForceWhenTheirLeaderIsLostFromSameSite() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var zam = scn.GetDSCard("zam");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, zam, vader, leia);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareDSDestiny(7);
        scn.SkipToDamageSegment(true);
        scn.DSPass();
        scn.LSChooseCard(leia);
        scn.PassAllResponsesUntil("Force to lose");
        int lost = scn.GetLSLostPileCount();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
    }

    @Test
    public void ZamWesellWhenLostMayTakeAnyCardFromForcePileIntoHand() {
        var scn = GetScenario();
        var obiwan = scn.GetLSCard("obiwan");
        var zam = scn.GetDSCard("zam");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, zam, obiwan);
        scn.MoveCardsToTopOfDSForcePile(vader);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PassWeaponsSegmentActions();
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(zam);
        for (int i = 0; i < 40 && !(scn.DSAnyDecisionsAvailable() && scn.DSAnyActionsAvailable()); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(zam, "Force Pile");
        scn.PassAllResponses();
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInHand(vader);
    }
}
