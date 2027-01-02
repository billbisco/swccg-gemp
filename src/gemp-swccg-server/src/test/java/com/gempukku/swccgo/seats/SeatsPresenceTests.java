package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Jedi Presence and Dark Jedi Presence with more than two players, with and without the table option (#1908). */
public class SeatsPresenceTests extends SeatsCardScenario {
    private static final String OBI_WAN = "1_21", REBEL_TROOPER = "1_28", VADER = "1_168";
    /** Each card, its reprint and the combo card with its text. */
    private static final String[] JEDI_PRESENCE = {"1_92", "15_94", "15_138"}, DARK_JEDI_PRESENCE = {"1_240", "15_231", "15_232"};

    private PhysicalCard _presence, _jedi, _own, _ally, _enemy;

    /** p1 attacks p2, who has the Interrupt, a Jedi and mostly a trooper there. The ally is p2's teammate p4, or p3 who joins. Everybody has the same troopers. */
    private void battle(Side side, String presence, boolean teams, boolean countsAllies, boolean ownTrooper, boolean allyHelps) throws Exception {
        String jedi = side == L ? OBI_WAN : VADER, trooper = side == L ? REBEL_TROOPER : TROOPER;
        String ally = teams ? "p4" : "p3";
        Side[] sides = new Side[teams ? 4 : 3];
        Arrays.fill(sides, side);
        setUp(teams ? SeatPlan.Mode.TWO_ON_TWO : SeatPlan.Mode.FREE_FOR_ALL_3, sides,
                "p1", trooper, "p2", presence + "," + jedi + "," + trooper, ally, trooper);
        table.state().getSeatsInPlay().setPresenceCountsAllies(countsAllies);
        PhysicalCard site = table.site();
        _enemy = table.at(site, "p1", trooper);
        _jedi = table.at(site, "p2", jedi);
        _own = ownTrooper ? table.at(site, "p2", trooper) : null;
        _ally = allyHelps || !teams ? table.at(site, ally, trooper) : null;
        // A trooper alone has too little ability to battle
        table.characterAt("p1", site);
        if (_ally != null)
            table.characterAt(ally, site);
        _presence = table.inHand("p2", presence);
        table.giveForce("p2", 3);
        table.giveForce("p1", 3);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        if (asked("p1", "whom?"))
            says("p1", teams ? choices("p1").get(0) : "p2");
        if (!teams) {
            waitFor("p3", "join?");
            says("p3", allyHelps ? "Help p2" : "Stay out");
        }
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 50));
        assertEquals(allyHelps ? Arrays.asList("p2", ally) : Collections.singletonList("p2"), sides().getDefenders());
    }

    private boolean canPlay() {
        return table.playUntil(() -> mayPlayNow() || !table.state().isDuringBattle(), 200) && table.state().isDuringBattle();
    }

    private boolean mayPlayNow() {
        if (table.feedback.getAwaitingDecision("p2") == null)
            return false;
        String[] cards = table.feedback.getAwaitingDecision("p2").getDecisionParameters().get("cardId");
        return cards != null && !table.actions("p2").isEmpty() && Arrays.asList(cards).contains(String.valueOf(_presence.getCardId()));
    }

    private void play() throws Exception {
        assertTrue(table.pending(), canPlay());
        table.picksCard("p2", _presence);
        if (asked("p2", "Choose a "))
            table.answers("p2", ids(_jedi));
        assertTrue(table.pending(), table.playUntil(() -> times(_own) == 2 || times(_ally) == 2 || !table.state().isDuringBattle(), 20));
        assertTrue("played without effect", table.state().isDuringBattle());
    }

    /** How often the printed power a trooper has now: 1 or 2. */
    private float times(PhysicalCard trooper) {
        return trooper == null ? 0 : table.game.getModifiersQuerying().getPower(table.state(), trooper) / trooper.getBlueprint().getPower();
    }

    private void check(Side side, String[] presences, boolean teams) throws Exception {
        for (String presence : presences) {
            for (boolean countsAllies : new boolean[]{false, true}) {
                String what = presence + (teams ? " teammate" : " joined") + (countsAllies ? " on" : " off");
                battle(side, presence, teams, countsAllies, true, true);
                float jedi = table.game.getModifiersQuerying().getPower(table.state(), _jedi);
                play();
                assertEquals(what, 2, times(_own), 0);
                assertEquals(what, countsAllies ? 2 : 1, times(_ally), 0);
                //never: the other side's trooper of the same kind, and the Jedi chosen
                assertEquals(what, 1, times(_enemy), 0);
                assertEquals(what, jedi, table.game.getModifiersQuerying().getPower(table.state(), _jedi), 0);
            }
        }
    }

    @Test
    public void JediPresenceAndATeammate() throws Exception {
        check(L, JEDI_PRESENCE, true);
    }

    @Test
    public void JediPresenceAndAHelperWhoJoined() throws Exception {
        check(L, JEDI_PRESENCE, false);
    }

    @Test
    public void DarkJediPresenceAndATeammate() throws Exception {
        check(D, DARK_JEDI_PRESENCE, true);
    }

    @Test
    public void DarkJediPresenceAndAHelperWhoJoined() throws Exception {
        check(D, DARK_JEDI_PRESENCE, false);
    }

    @Test
    public void WithoutOwnTroopersItNeedsAnAllyWhoCounts() throws Exception {
        for (Side side : new Side[]{L, D}) {
            String presence = side == L ? "1_92" : "1_240";
            //test1: only the ally and the enemy have another Rebel or Imperial there: playable with the option, not without
            battle(side, presence, false, false, false, true);
            assertFalse(presence, canPlay());
            battle(side, presence, false, true, false, true);
            play();
            assertEquals(2, times(_ally), 0);
            assertEquals(1, times(_enemy), 0);
            //test2: somebody at the site who stayed out is no ally
            battle(side, presence, false, true, false, false);
            assertFalse(presence, canPlay());
            battle(side, presence, false, true, true, false);
            play();
            assertEquals(1, times(_ally), 0);
        }
    }
}
