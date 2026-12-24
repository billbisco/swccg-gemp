package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_256_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("twerps", "7_256");
                    put("twerps2", "7_256");
                    put("jabba", "7_182");
                    put("bib", "6_98");
                    put("leader", "2_108");
                    put("jawa1", "1_182");
                    put("jawa2", "1_182");
                    put("jawa3", "1_182");
                    put("jawa4", "1_182");
                    put("aurra", "11_52");
                    put("warrior", "1_194");
                    put("plains", "3_148");
                    put("guard", "6_105");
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
    public void JabbasTwerpsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("twerps").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    private void LSBattlesAtMarketplace(VirtualTableScenario scn) {
        var twerps = scn.GetDSCard("twerps");
        var jawa1 = scn.GetDSCard("jawa1");
        var jawa2 = scn.GetDSCard("jawa2");
        var jawa3 = scn.GetDSCard("jawa3");
        var jawa4 = scn.GetDSCard("jawa4");
        var aurra = scn.GetDSCard("aurra");
        var guard = scn.GetDSCard("guard");
        scn.MoveCardsToDSHand(twerps);
        scn.MoveCardsToBottomOfDSReserveDeck(jawa1, jawa2, jawa3, jawa4, guard, aurra);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
    }

    @Test
    public void JabbasTwerpsDeploysUpToThreeNonUniqueAliensToBattleFromReserveDeck() {
        var scn = GetScenario();
        //test1: one to three; unique aliens and Imperials may not be chosen
        //test2: they join the battle
        var luke = scn.GetLSCard("luke");
        var twerps = scn.GetDSCard("twerps");
        var jabba = scn.GetDSCard("jabba");
        var jawa1 = scn.GetDSCard("jawa1");
        var jawa2 = scn.GetDSCard("jawa2");
        var jawa3 = scn.GetDSCard("jawa3");
        var jawa4 = scn.GetDSCard("jawa4");
        var guard = scn.GetDSCard("guard");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jabba, luke);
        LSBattlesAtMarketplace(scn);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(twerps));
        scn.DSPlayCard(twerps, "Deploy");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(jawa1, jawa2, jawa3, jawa4, guard)); //test1
        assertEquals(5, scn.DSGetSelectableCount());
        scn.DSChooseCard(jawa1);
        scn.PassAllResponses();
        scn.DSChooseCard(jawa2);
        scn.PassAllResponses();
        scn.DSChooseCard(jawa3);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), jawa1, jawa2, jawa3);
        assertInZone(Zone.RESERVE_DECK, jawa4);
        assertTrue(scn.IsParticipatingInBattle(jawa1, jawa2, jawa3)); //test2
        assertInZone(Zone.LOST_PILE, twerps);
    }

    @Test
    public void JabbasTwerpsCannotDeployWhenAlienLeaderIsNotPresent() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var twerps = scn.GetDSCard("twerps");
        var jabba = scn.GetDSCard("jabba");
        var aurra = scn.GetDSCard("aurra");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior, aurra, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jabba);
        LSBattlesAtMarketplace(scn);
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("BATTLE_INITIATED"));
        assertFalse(scn.DSCardPlayAvailable(twerps));
    }

    @Test
    public void JabbasTwerpsCannotDeployWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var twerps = scn.GetDSCard("twerps");
        var jabba = scn.GetDSCard("jabba");
        var jawa1 = scn.GetDSCard("jawa1");

        scn.StartGame();
        scn.MoveCardsToDSHand(twerps);
        scn.MoveCardsToBottomOfDSReserveDeck(jawa1);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jabba, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("BATTLE_INITIATED"));
        assertFalse(scn.DSCardPlayAvailable(twerps));
    }

    @Test
    public void JabbasTwerpsRetrievesOneForceForEachAlienLeaderPresentAtBattlegroundSites() {
        var scn = GetScenario();
        //test1: Jabba and Bib Fortuna count
        //test2: a leader at a non-battleground site, an alien that is no leader and an Imperial do not
        var twerps = scn.GetDSCard("twerps");
        var jabba = scn.GetDSCard("jabba");
        var bib = scn.GetDSCard("bib");
        var leader = scn.GetDSCard("leader");
        var warrior = scn.GetDSCard("warrior");
        var plains = scn.GetDSCard("plains");
        var guard = scn.GetDSCard("guard");

        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jabba, guard, warrior);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bib);
        scn.MoveCardsToLocation(plains, leader);
        scn.MoveCardsToTopOfOwnLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetDSFiller(5));
        scn.MoveCardsToDSHand(twerps);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(twerps, "Retrieve 2 Force");
        scn.PassAllResponses();
        assertEquals(5 - 2 + 1, scn.GetDSLostPileCount()); //test1, test2
    }

    @Test
    public void JabbasTwerpsRetrievesForceOncePerGame() {
        var scn = GetScenario();
        var twerps = scn.GetDSCard("twerps");
        var twerps2 = scn.GetDSCard("twerps2");
        var jabba = scn.GetDSCard("jabba");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jabba);
        scn.MoveCardsToTopOfOwnLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.MoveCardsToDSHand(twerps, twerps2);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(twerps2, "Retrieve"));
        scn.DSPlayCard(twerps, "Retrieve 1 Force");
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(twerps2));
    }

    @Test
    public void JabbasTwerpsCannotRetrieveWithoutAlienLeaderPresentAtBattlegroundSite() {
        var scn = GetScenario();
        var twerps = scn.GetDSCard("twerps");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior);
        scn.MoveCardsToTopOfOwnLostPile(scn.GetDSFiller(1));
        scn.MoveCardsToDSHand(twerps);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(twerps));
    }
}
