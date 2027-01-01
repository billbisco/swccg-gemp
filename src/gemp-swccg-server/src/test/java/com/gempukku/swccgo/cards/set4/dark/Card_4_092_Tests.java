package com.gempukku.swccgo.cards.set4.dark;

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

public class Card_4_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "2_3");
                    put("trooper", "1_28");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("bossk", "4_92");
                    put("hound", "4_168");
                    put("black", "1_299");
                    put("kessel", "1_288");
                    put("stormtrooper", "1_194");
                    put("tarkin", "1_179");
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
    public void BosskStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bossk").getBlueprint();

        assertEquals("Bossk", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    private int battleDestinyPiloting(VirtualTableScenario scn, String ship) {
        var bossk = scn.GetDSCard("bossk");
        var kessel = scn.GetDSCard("kessel");
        var xwing = scn.GetLSCard("xwing");
        var starship = scn.GetDSCard(ship);

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, starship, xwing);
        scn.BoardAsPilot(starship, bossk);
        assertEquals(starship.getBlueprint().getPower() + 2, scn.GetPower(starship), scn.epsilon);
        scn.DSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, kessel);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void BosskAddsTwoToPowerAndDrawsBattleDestinyOnlyWhenPilotingHoundsTooth() {
        var scn = GetScenario();
        assertEquals(1, battleDestinyPiloting(scn, "hound"));
        assertEquals(0, battleDestinyPiloting(GetScenario(), "black"));
    }

    @Test
    public void BosskMayReduceChewiesForfeitToZeroWhilePresent() {
        var scn = GetScenario();
        var bossk = scn.GetDSCard("bossk");
        var chewie = scn.GetLSCard("chewie");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, bossk, chewie);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(6, Forfeit(scn, chewie), scn.epsilon);
        scn.DSUseCardAction(bossk, "forfeit to 0");
        scn.PassAllResponses();
        assertEquals(0, Forfeit(scn, chewie), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bossk);
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(6, Forfeit(scn, chewie), scn.epsilon);
    }

    @Test
    public void BosskAddsOneToAttritionAgainstOpponentInBattleAtSameSite() {
        var scn = GetScenario();
        var bossk = scn.GetDSCard("bossk");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var chewie = scn.GetLSCard("chewie");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, bossk, stormtrooper, scn.GetDSCard("tarkin"), chewie);
        scn.DSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(3 + 1, scn.GetUnpaidLSAttrition());
    }
}
