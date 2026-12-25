package com.gempukku.swccgo.cards.set9.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_9_119_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("pistol", "5_90");
                    put("trooper", "1_28");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("guard", "9_119");
                    put("pike", "9_179");
                    put("emperor", "9_109");
                    put("throne", "9_147");
                    put("bay", "9_145");
                    put("coruscant", "12_166");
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
    public void RoyalGuardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("guard").getBlueprint();

        assertEquals("Royal Guard", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.DEATH_STAR_II);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROYAL_GUARD);
        }});
    }

    @Test
    public void RoyalGuardDeploysOnlyOnCoruscantOrToEmperorsSiteOrRelatedSite() {
        var scn = GetScenario();
        var guard = scn.GetDSCard("guard");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("coruscant"));
        scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard("emperor"));
        scn.MoveCardsToDSHand(guard);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(guard);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("throne"), scn.GetDSCard("bay"), scn.GetDSCard("coruscant")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("throne"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("throne"), guard);
    }

    @Test
    public void RoyalGuardAddsBattleDestinyOnlyWhenArmedWithForcePikeAndDefending() {
        assertEquals(1, BattleDestinyDraws(true, true));
        assertEquals(0, BattleDestinyDraws(false, true));
        assertEquals(0, BattleDestinyDraws(true, false));
    }

    /** Battle destiny draws of the guard (ability 2) alone against Luke. */
    private int BattleDestinyDraws(boolean armed, boolean defending) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("guard"), scn.GetLSCard("luke"));
        if (armed)
            scn.AttachCardsTo(scn.GetDSCard("guard"), scn.GetDSCard("pike"));
        if (defending) {
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
        } else {
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
        }
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void RoyalGuardPreventsWeaponsFromTargetingEmperorUntilHit() {
        var scn = GetScenario();
        var throne = scn.GetDSCard("throne");
        var guard = scn.GetDSCard("guard");
        var emperor = scn.GetDSCard("emperor");
        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, guard, emperor, scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("rifle"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("pistol"));
        scn.EnsureLSForcePile(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(throne);
        //test1: guard present and not hit
        //test2: after he is hit
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("pistol"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(emperor)); //test1
        scn.LSChooseCard(guard);
        scn.PassAllResponses();
        assertTrue(guard.isHit());
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("rifle"));
        assertTrue(scn.LSHasCardChoiceAvailable(emperor)); //test2
    }
}
