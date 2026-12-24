package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_14_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dolphe", "14_20");
                    put("bravo2", "14_54");
                    put("bravo3", "14_55");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OfficerDolpheStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dolphe").getBlueprint();

        assertEquals("Officer Dolphe", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BRAVO_SQUADRON);
        }});
    }

    @Test
    public void OfficerDolpheAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var dolphe = scn.GetLSCard("dolphe");
        var bravo3 = scn.GetLSCard("bravo3");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, bravo3);
        scn.BoardAsPilot(bravo3, dolphe);
        assertEquals(2 + 2, scn.GetPower(bravo3));
    }

    /** Light Side battles at Dantooine with Dolphe aboard the starship; Dark Side draws destiny 5 (6 with Vader). */
    private void Battle(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var dolphe = scn.GetLSCard("dolphe");
        var destroyer = scn.GetDSCard("destroyer");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, starship, destroyer);
        scn.BoardAsPilot(starship, dolphe);
        scn.BoardAsPilot(destroyer, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        scn.PassAllResponses();
    }

    @Test
    public void OfficerDolpheDrawsOneBattleDestinyWhilePilotingBravo2AndOpponentsDrawsAreTwoLess() {
        var scn = GetScenario();
        //he alone provides ability 2
        var bravo2 = scn.GetLSCard("bravo2");

        scn.StartGame();
        Battle(scn, bravo2);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3, scn.GetLSTotalDestiny());
        assertEquals(5 + 1 - 2, scn.GetDSTotalDestiny());
    }

    @Test
    public void OfficerDolpheDoesNotDrawBattleDestinyOrReduceOpponentsWhilePilotingAnotherStarship() {
        var scn = GetScenario();
        var bravo3 = scn.GetLSCard("bravo3");

        scn.StartGame();
        Battle(scn, bravo3);
        assertEquals(0, scn.GetLSBattleDestinyCount());
        scn.PrepareDSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(5 + 1, scn.GetDSTotalDestiny());
    }
}
