package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_017_Tests {
    private static final StartingSetup DSStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("isb", "7_299");
                put("coruscant", "7_275");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("barrier", "1_105");
                    put("trap", "5_55");
                    put("arcona", "2_1");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("village", "8_73");
                    put("trail", "8_75");
                }},
                new HashMap<>()
                {{
                    put("collaboration", "221_17");
                    put("yularen", "1_166");
                    put("renz", "8_103");
                    put("evax", "2_98");
                    put("ozzel", "3_82");
                    put("bekan", "106_11");
                    put("treidum", "2_95");
                    put("trooper", "1_194");
                    put("motti", "1_164");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                DSStart,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DarkCollaborationStatsAndKeywordsAreCorrect() {
        /**
         * Title: Dark Collaboration
         * Side: Dark
         * Type: Interrupt
         * Subtype: Lost Interrupt
         * Uniqueness: Unique
         * Destiny: 5
         * Lore: Imperial leaders are ruthlessly effective when working together. Tarkin, Motti and Tagge presented a deadly combination as they plotted to, “crush the Rebellion.”
         * Game Text: Cancel Rebel Barrier. OR If your non-Ozzel ISB agent leader in battle, cancel It’s A Trap! or
         *              opponent’s 'react' away from that battle. OR If three non-Ozzel ISB agent leaders are in
         *              battle together, add two battle destiny.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("collaboration").getBlueprint();

        assertEquals("Dark Collaboration", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.INTERRUPT, card.getCardCategory());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DarkCollaborationCancelsRebelBarrier() {
        var scn = GetScenario();

        var barrier = scn.GetLSCard("barrier");
        var collaboration = scn.GetDSCard("collaboration");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        scn.MoveCardsToDSHand(collaboration, trooper);
        scn.MoveCardsToLSHand(barrier);
        scn.DSActivateForceCheat(3);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(scn.GetLSCard("starting-location"));
        scn.PassForceUseResponses();
        scn.PassResponses("Deploying");
        scn.LSPlayCard(barrier);
        scn.PassForceUseResponses();
        scn.DSPlayCard(collaboration);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, barrier, collaboration);
    }

    @Test
    public void DarkCollaborationCancelsItsATrapWhileIsbLeaderInBattle() {
        var scn = GetScenario();

        var trap = scn.GetLSCard("trap");
        var rebel = scn.GetLSCard("rebel");
        var collaboration = scn.GetDSCard("collaboration");
        var yularen = scn.GetDSCard("yularen");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(collaboration);
        scn.MoveCardsToLSHand(trap);
        scn.MoveCardsToLocation(chasm, rebel, yularen);
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chasm);
        scn.LSPlayCard(trap);
        scn.PassForceUseResponses();
        scn.DSPlayCard(collaboration);
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertInZone(Zone.LOST_PILE, trap, collaboration);
    }

    @Test
    public void DarkCollaborationDoesNotCancelItsATrapWithoutNonOzzelIsbLeader() {
        var scn = GetScenario();

        var trap = scn.GetLSCard("trap");
        var rebel = scn.GetLSCard("rebel");
        var collaboration = scn.GetDSCard("collaboration");
        var ozzel = scn.GetDSCard("ozzel");
        var treidum = scn.GetDSCard("treidum");
        var motti = scn.GetDSCard("motti");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(collaboration);
        scn.MoveCardsToLSHand(trap);
        //Ozzel, an ISB agent who is not a leader, and a leader who is not an ISB agent
        scn.MoveCardsToLocation(chasm, rebel, ozzel, treidum, motti);
        assertTrue(scn.HasKeyword(ozzel, Keyword.ISB_AGENT));
        assertTrue(scn.HasKeyword(treidum, Keyword.ISB_AGENT));
        assertFalse(scn.HasKeyword(motti, Keyword.ISB_AGENT));
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chasm);
        scn.LSPlayCard(trap);
        scn.PassForceUseResponses();
        assertFalse(scn.DSCardPlayAvailable(collaboration));
    }

    @Test
    public void DarkCollaborationCancelsReactAwayFromBattle() {
        var scn = GetScenario();

        var arcona = scn.GetLSCard("arcona");
        var rebel = scn.GetLSCard("rebel");
        var village = scn.GetLSCard("village");
        var trail = scn.GetLSCard("trail");
        var collaboration = scn.GetDSCard("collaboration");
        var yularen = scn.GetDSCard("yularen");

        scn.StartGame();

        scn.MoveLocationToTable(village);
        scn.MoveLocationToTable(trail);
        scn.MoveCardsToDSHand(collaboration);
        scn.MoveCardsToLocation(village, rebel, arcona, yularen);
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(village);
        scn.LSUseCardAction(arcona);
        scn.LSChooseCard(trail);
        scn.PassForceUseResponses();
        scn.DSPlayCard(collaboration);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(arcona));
        assertInZone(Zone.LOST_PILE, collaboration);
    }

    @Test
    public void DarkCollaborationAddsTwoBattleDestinyWithThreeIsbLeaders() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var collaboration = scn.GetDSCard("collaboration");
        var yularen = scn.GetDSCard("yularen");
        var renz = scn.GetDSCard("renz");
        var evax = scn.GetDSCard("evax");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(collaboration);
        scn.MoveCardsToLocation(chasm, luke, yularen, renz, evax);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chasm);
        scn.PassBattleStartResponses();
        int destinies = scn.GetDSBattleDestinyCount();
        scn.DSPlayCardAndPassResponses(collaboration);
        assertEquals(destinies + 2, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, collaboration);
    }

    @Test
    public void DarkCollaborationDoesNotCountOzzelForBattleDestiny() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var collaboration = scn.GetDSCard("collaboration");
        var yularen = scn.GetDSCard("yularen");
        var renz = scn.GetDSCard("renz");
        var ozzel = scn.GetDSCard("ozzel");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(collaboration);
        scn.MoveCardsToLocation(chasm, luke, yularen, renz, ozzel);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chasm);
        scn.PassBattleStartResponses();
        assertFalse(scn.DSCardPlayAvailable(collaboration));
    }
}
