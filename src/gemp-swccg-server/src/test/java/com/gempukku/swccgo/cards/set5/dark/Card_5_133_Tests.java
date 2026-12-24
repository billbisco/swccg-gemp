package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_133_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("loss", "5_133");
                    put("vader", "1_168");
                    put("dengar", "4_100");
                    put("bossk", "4_92");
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
    public void BriefLossOfControlStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("loss").getBlueprint();

        assertEquals("Brief Loss Of Control", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void BattleUntilAfterWeaponsSegment(VirtualTableScenario scn, int force) {
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var loss = scn.GetDSCard("loss");
        var vader = scn.GetDSCard("vader");
        var dengar = scn.GetDSCard("dengar");
        var bossk = scn.GetDSCard("bossk");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, dengar, luke, leia);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bossk, han);
        scn.MoveCardsToDSHand(loss);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DrainDSForcePileTo(force + 1);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassWeaponsSegmentActions();
    }

    @Test
    public void BriefLossOfControlEachPlayerTargetsOwnCharacterWhichMayNotApplyAbilityTowardBattleDestiny() {
        var scn = GetScenario();
        //test1: Dark Side chooses one of its characters in the battle, Light Side one of its
        //test2: 2 Force
        //test3: until end of turn
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var loss = scn.GetDSCard("loss");
        var vader = scn.GetDSCard("vader");
        var dengar = scn.GetDSCard("dengar");
        var bossk = scn.GetDSCard("bossk");

        BattleUntilAfterWeaponsSegment(scn, 2);
        scn.DSPlayCard(loss);
        assertTrue(scn.DSHasCardChoicesAvailable(vader, dengar)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(bossk, luke, leia));
        scn.DSChooseCard(dengar);
        assertTrue(scn.LSHasCardChoicesAvailable(luke, leia));
        assertTrue(scn.LSHasCardChoicesNotAvailable(vader, dengar, han));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount()); //test2
        assertEquals(0, scn.GetBattleDestinyAbility(dengar));
        assertEquals(0, scn.GetBattleDestinyAbility(luke));
        assertEquals(6, scn.GetBattleDestinyAbility(vader));
        assertEquals(3, scn.GetBattleDestinyAbility(leia));
        assertTrue(scn.GetDSLostPile().contains(loss));
    }

    @Test
    public void BriefLossOfControlNeedsTwoForce() {
        var scn = GetScenario();
        var loss = scn.GetDSCard("loss");

        BattleUntilAfterWeaponsSegment(scn, 1);
        assertFalse(scn.DSAnyActionsAvailable() && scn.DSCardPlayAvailable(loss));
    }
}
