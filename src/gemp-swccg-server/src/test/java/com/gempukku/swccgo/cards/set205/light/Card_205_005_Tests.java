package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.CardType;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_205_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alderaan", "205_5"); // Leia Of Alderaan (V)
                    put("leia", "1_17"); // Leia Organa
                    put("mirax", "10_12"); // Mirax Terrik, a female of ability 2
                    put("strongFemale", "201_5"); // Princess Leia
                    put("wedge", "15_16"); // Wedge
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("dune", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("leader", "1_178"); // General Tagge, a leader of ability 3
                    put("emperor", "9_109"); // Emperor Palpatine, a leader of ability 7
                    put("fett", "15_157"); // Boba Fett
                    put("female", "1_195"); // Tonnika Sisters, female aliens
                    put("control", "4_139"); // Control, cancels a Force drain
                    put("bunker", "8_160"); // Endor: Bunker, no battleground
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LeiaOfAlderaanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("alderaan").getBlueprint();
        assertEquals("Leia Of Alderaan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void LeiaOfAlderaanDeploysOnLeiaOrYourFemaleOfAbilityLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("mirax"), scn.GetLSCard("wedge"), scn.GetDSCard("female"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alderaan"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("alderaan"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("leia"), scn.GetLSCard("mirax")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("wedge"), scn.GetDSCard("female")));
        scn.LSChooseCard(scn.GetLSCard("mirax"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("mirax"), scn.GetLSCard("alderaan")));
    }

    @Test
    public void LeiaOfAlderaanDeploysOnLeiaOfAnyAbility() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("strongFemale"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alderaan"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("alderaan"));
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("strongFemale")))
            scn.LSChooseCard(scn.GetLSCard("strongFemale"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("strongFemale"), scn.GetLSCard("alderaan")));
    }

    @Test
    public void LeiaOfAlderaanAddsTwoToPowerOnlyOnLeia() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var mirax = scn.GetLSCard("mirax");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia, mirax);
        scn.AttachCardsTo(leia, scn.GetLSCard("alderaan"));
        assertEquals(5, scn.GetPower(leia));
        assertEquals(2, scn.GetPower(mirax));
        scn.AttachCardsTo(mirax, scn.GetLSCard("alderaan"));
        assertEquals(3, scn.GetPower(leia));
        assertEquals(2, scn.GetPower(mirax));
    }

    /** Light Side Force drains at this site; may Dark Side play Control to cancel it? */
    private boolean MayCancelForceDrain(String bearer, boolean battleground) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        var site = battleground ? scn.GetDSStartingLocation() : scn.GetDSCard("bunker");
        scn.MoveCardsToLocation(site, scn.GetLSCard("wedge"));
        if (bearer != null) {
            scn.MoveCardsToLocation(site, scn.GetLSCard(bearer));
            scn.AttachCardsTo(scn.GetLSCard(bearer), scn.GetLSCard("alderaan"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("control"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        for (int i = 0; i < 6 && !scn.DSDecisionAvailable("initiated"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSExpectDecision("initiated");
        return scn.DSCardPlayAvailable(scn.GetDSCard("control"));
    }

    @Test
    public void LeiaOfAlderaanKeepsOpponentFromCancelingForceDrainsAtSameBattleground() {
        assertTrue(MayCancelForceDrain(null, true));
        assertFalse(MayCancelForceDrain("leia", true));
        assertFalse(MayCancelForceDrain("mirax", true));
        assertTrue(MayCancelForceDrain("leia", false));
    }

    @Test
    public void LeiaOfAlderaanKeepsOnlyOpponentFromReducingForceDrainsAtSameBattlegroundOnly() {
        var scn = GetScenario();
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(market, scn.GetLSCard("mirax"));
        scn.AttachCardsTo(scn.GetLSCard("mirax"), scn.GetLSCard("alderaan"));
        var query = scn.game().getModifiersQuerying();
        assertTrue(query.cantReduceForceDrainAtLocation(scn.gameState(), market, null, scn.DS, scn.LS));
        assertFalse(query.cantReduceForceDrainAtLocation(scn.gameState(), market, null, scn.LS, scn.LS));
        assertFalse(query.cantReduceForceDrainAtLocation(scn.gameState(), scn.GetLSStartingLocation(), null, scn.DS, scn.LS));
    }

    /** Light Side battles these characters with the Effect on the given character. */
    private VirtualTableScenario BattleWithEffectOn(String bearer) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetLSCard("mirax"), scn.GetLSCard("ben"), scn.GetDSCard("leader"), scn.GetDSCard("emperor"), scn.GetDSCard("fett"));
        scn.AttachCardsTo(scn.GetLSCard(bearer), scn.GetLSCard("alderaan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void LeiaOfAlderaanCancelsGameTextOfWeakOpposingLeaderOncePerBattle() {
        var scn = BattleWithEffectOn("leia");
        //test1: only an opponent's leader of ability < 4
        //test2: once per battle
        var alderaan = scn.GetLSCard("alderaan");
        var leader = scn.GetDSCard("leader");
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), leader));
        scn.LSUseCardAction(alderaan, "Cancel a leader's game text");
        if (scn.LSDecisionAvailable("Choose leader")) {
            assertTrue(scn.LSHasCardChoiceAvailable(leader)); //test1
            assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("emperor"), scn.GetDSCard("fett"), scn.GetLSCard("leia"))); //test1
            scn.LSChooseCard(leader);
        }
        scn.PassAllResponses();
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), leader));
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetDSCard("emperor"))); //test1
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(alderaan)); //test2
    }

    @Test
    public void LeiaOfAlderaanCancelsNoGameTextWhenNotOnLeia() {
        var scn = BattleWithEffectOn("mirax");
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("alderaan")));
    }
}
