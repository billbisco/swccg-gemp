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

/** Liana Merian */
public class Card_12_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_11");
                    put("senate", "12_75");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("djas", "1_171");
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
    public void LianaMerianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Liana Merian", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getPolitics(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ALDERAANIAN, card.getSpecies());
        assertTrue(card.getGameText().startsWith("Agendas: peace, trade."));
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
            add(Keyword.FEMALE);
        }});
    }

    /** Luke battles Djas Puhr in this player's turn; Dark Side draws battle destiny 5. Says whether Liana Merian's action is offered then. */
    private boolean IsOffered(VirtualTableScenario scn, boolean atSenate, boolean darkSidesTurn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveCardsToLocation(atSenate ? scn.GetLSCard("senate") : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("djas"));
        scn.StartBattleAndSkipToWeaponsSegment(darkSidesTurn ? scn.DS : scn.LS, scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        if (!darkSidesTurn) {
            scn.LSChooseNo();
            scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        }
        scn.DSChooseYes();
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"));
            if (offeredNow)
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void LianaMerianOpponentMayLetBattleDestinyBecomeZero() {
        var scn = GetScenario();
        assertTrue(IsOffered(scn, true, true));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseOption("Reset");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void LianaMerianOpponentMayUseTwoForceToKeepBattleDestiny() {
        var scn = GetScenario();
        assertTrue(IsOffered(scn, true, true));
        int force = scn.GetDSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseOption("Use 2 Force");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void LianaMerianNeedsSenateMajorityAndOpponentsTurn() {
        assertFalse(IsOffered(GetScenario(), false, true));
        assertFalse(IsOffered(GetScenario(), true, false));
    }
}
