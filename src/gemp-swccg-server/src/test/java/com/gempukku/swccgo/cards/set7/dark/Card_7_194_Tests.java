package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_7_194_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("bespin", "5_76");
                }},
                new HashMap<>() {{
                    put("pilot", "7_194");
                    put("tieTen", "9_159");
                    put("tieTwo", "9_175");
                    put("devastator", "1_302");
                    put("clouds", "5_174");
                    put("rendili", "7_287");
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
    public void OS7210StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("pilot").getBlueprint();

        assertEquals("OS-72-10", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.SPECIAL_EDITION);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void OS7210AddsTwoToPowerOrThreeIfTie() {
        for (String starship : new String[]{"tieTen", "devastator"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("rendili"));
            scn.MoveCardsToLocation(scn.GetDSCard("rendili"), scn.GetDSCard(starship));
            scn.BoardAsPilot(scn.GetDSCard(starship), scn.GetDSCard("pilot"));
            assertEquals(starship.equals("tieTen") ? 4 : 10, scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetDSCard(starship)), scn.epsilon);
        }
    }

    @Test
    public void OS7210AddsBattleDestinyAndImmunityOnlyWhenPilotingTieAtCloudSector() {
        //test1: Obsidian 10 at a cloud sector
        //test2: another TIE at a cloud sector
        //test3: Obsidian 10 at a system
        for (int i = 1; i <= 3; ++i) {
            var scn = GetScenario();
            var location = scn.GetDSCard(i == 3 ? "rendili" : "clouds");
            var tie = scn.GetDSCard(i == 2 ? "tieTwo" : "tieTen");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("bespin"));
            scn.MoveLocationToTable(location);
            scn.MoveCardsToLocation(location, tie, scn.GetLSCard("xwing"));
            scn.BoardAsPilot(tie, scn.GetDSCard("pilot"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(location);
            scn.PassAllResponses();
            assertEquals(i == 3 ? 0 : 1, scn.GetDSBattleDestinyCount());
            assertEquals(i == 1 ? 6 : i == 2 ? 4 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), tie), scn.epsilon);
        }
    }
}
