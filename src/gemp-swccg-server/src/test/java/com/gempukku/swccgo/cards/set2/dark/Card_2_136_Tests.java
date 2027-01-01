package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_136_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("trooper3", "1_28");
                    put("trooper4", "1_28");
                    put("trooper5", "1_28");
                    put("speeder", "3_69");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("ngok", "2_136");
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
    public void NgokStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ngok").getBlueprint();

        assertEquals("Ng'ok", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEJARIK);
        }});
    }

    private void DeployTroopers(VirtualTableScenario scn, int count) {
        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var trooper3 = scn.GetLSCard("trooper3");
        var trooper4 = scn.GetLSCard("trooper4");
        var trooper5 = scn.GetLSCard("trooper5");
        var speeder = scn.GetLSCard("speeder");
        var ngok = scn.GetDSCard("ngok");
        var vader = scn.GetDSCard("vader");
        var troopers = new PhysicalCardImpl[] { trooper1, trooper2, trooper3, trooper4 };
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, trooper5);
        scn.MoveCardsToLSHand(trooper1, trooper2, trooper3, trooper4, speeder);
        scn.MoveCardsToDSHand(ngok);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(speeder);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.DSPass();
        for (int i = 0; i < count; i++) {
            scn.LSDeployCard(troopers[i]);
            scn.LSChooseCard(scn.GetDSStartingLocation());
            scn.PassCardAndForceUseResponses();
            if (i < 3) {
                assertFalse(scn.DSAnyActionsAvailable() && scn.DSCardPlayAvailable(ngok));
                scn.PassAllResponses();
                scn.DSPass();
            }
        }
    }

    private boolean MayBattle(VirtualTableScenario scn, PhysicalCardImpl card) {
        return Filters.canParticipateInBattleAt(scn.GetDSStartingLocation(), scn.LS).accepts(scn.game(), card);
    }

    @Test
    public void NgokPreventsFourCharactersDeployedToSameLocationFromBattlingThisTurn() {
        var scn = GetScenario();
        //test1: the four characters
        //test2: not a vehicle deployed there this turn, nor a character that was there before
        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var trooper3 = scn.GetLSCard("trooper3");
        var trooper4 = scn.GetLSCard("trooper4");
        var trooper5 = scn.GetLSCard("trooper5");
        var speeder = scn.GetLSCard("speeder");
        var ngok = scn.GetDSCard("ngok");

        DeployTroopers(scn, 4);
        scn.DSPlayCard(ngok, "Prevent characters from battling");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, ngok);
        assertFalse(MayBattle(scn, trooper1)); //test1
        assertFalse(MayBattle(scn, trooper2));
        assertFalse(MayBattle(scn, trooper3));
        assertFalse(MayBattle(scn, trooper4));
        assertTrue(MayBattle(scn, speeder)); //test2
        assertTrue(MayBattle(scn, trooper5));
    }

    @Test
    public void NgokCannotBePlayedWhenOpponentDeployedOnlyThreeCharacters() {
        var scn = GetScenario();
        var ngok = scn.GetDSCard("ngok");

        DeployTroopers(scn, 3);
        assertFalse(scn.DSAnyActionsAvailable() && scn.DSCardPlayAvailable(ngok));
    }
}
