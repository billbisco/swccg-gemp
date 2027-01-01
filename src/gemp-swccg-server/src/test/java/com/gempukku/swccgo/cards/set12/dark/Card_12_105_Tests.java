package com.gempukku.swccgo.cards.set12.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Edcel Bar Gane */
public class Card_12_105_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lando", "13_27");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "12_105");
                    put("senate", "12_167");
                    put("tarkin", "1_179");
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
    public void EdcelBarGaneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Edcel Bar Gane", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getPolitics(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertTrue(card.getGameText().startsWith("Agenda: ambition."));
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

    /** Vader and Tarkin battle Luke and Lando (who adds one battle destiny); Edcel Bar Gane is at the Galactic Senate or elsewhere. */
    private VirtualTableScenario GetBattle(boolean atSenate) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(atSenate ? scn.GetDSCard("senate") : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetLSCard("luke"), scn.GetLSCard("lando"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        return scn;
    }

    /** Continues the battle until Light Side has drawn a battle destiny of 5; says whether Tarkin may cancel it. */
    private boolean IsCancelOffered(VirtualTableScenario scn) {
        scn.PrepareLSDestiny(5);
        scn.SkipToPowerSegment();
        scn.DSChooseNo();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("tarkin"));
            if (offeredNow)
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void EdcelBarGaneLimitsOpponentToOneBattleDestinyWhileInSenateMajority() {
        assertEquals(1, GetBattle(true).GetLSBattleDestinyLimit());
        var scn = GetBattle(false);
        assertEquals(2, scn.GetLSBattleDestinyCount());
        assertTrue(scn.GetLSBattleDestinyLimit() > 1);
    }

    @Test
    public void EdcelBarGaneKeepsYouFromCancelingOpponentsBattleDestinyWhileInSenateMajority() {
        assertFalse(IsCancelOffered(GetBattle(true)));
        assertTrue(IsCancelOffered(GetBattle(false)));
    }
}
