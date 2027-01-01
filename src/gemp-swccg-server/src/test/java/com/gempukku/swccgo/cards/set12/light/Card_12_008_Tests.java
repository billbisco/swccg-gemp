package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Horox Ryyder */
public class Card_12_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_8");
                    put("senate", "12_75");
                    put("falcon", "1_143");
                    put("han", "5_1");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("hound", "7_301");
                    put("devastator", "1_301");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HoroxRyyderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Horox Ryyder", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getPolitics(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ANX, card.getSpecies());
        assertTrue(card.getGameText().startsWith("Agendas: order, taxation, peace."));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
        }});
    }

    /** Han in the Falcon battles Vader's Star Destroyer and Bossk (who adds one battle destiny); Horox Ryyder is at the Galactic Senate or elsewhere. */
    private VirtualTableScenario GetBattle(boolean atSenate) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(atSenate ? scn.GetLSCard("senate") : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("falcon"), scn.GetDSCard("hound"), scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("yavin"));
        scn.EnsureLSForcePile(3);
        return scn;
    }

    /** Continues the battle until Dark Side has drawn a battle destiny of 5; says whether Han may cancel it. */
    private boolean IsCancelOffered(VirtualTableScenario scn) {
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        scn.LSChooseNo();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.DSChooseYes();
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(scn.GetLSCard("han"));
            if (offeredNow)
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void HoroxRyyderLimitsOpponentToOneBattleDestinyAtSystemWhileInSenateMajority() {
        assertEquals(1, GetBattle(true).GetDSBattleDestinyLimit());
        var scn = GetBattle(false);
        assertEquals(2, scn.GetDSBattleDestinyCount());
        assertTrue(scn.GetDSBattleDestinyLimit() > 1);
    }

    @Test
    public void HoroxRyyderKeepsYouFromCancelingOpponentsBattleDestinyAtSystemWhileInSenateMajority() {
        assertFalse(IsCancelOffered(GetBattle(true)));
        assertTrue(IsCancelOffered(GetBattle(false)));
    }
}
